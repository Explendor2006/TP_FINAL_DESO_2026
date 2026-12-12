"use client";

import React, { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import ThemeToggle from "@/components/ThemeToggle";
import { ApiError } from "@/lib/api";
import {
  iniciarCuestionario,
  obtenerEstadoCuestionario,
  responderBloque,
  type CuestionarioEstadoDTO,
} from "@/lib/cuestionarioApi";
import { useAuth } from "@/context/AuthContext";

function formatearTiempo(segundos: number): string {
  const safe = Math.max(0, Math.floor(segundos));
  const min = Math.floor(safe / 60);
  const seg = safe % 60;
  return `${String(min).padStart(2, "0")}:${String(seg).padStart(2, "0")}`;
}

export default function CuestionarioPage() {
  const router = useRouter();
  const { session, hydrated, logout } = useAuth();

  const [estado, setEstado] = useState<CuestionarioEstadoDTO | null>(null);
  const [respuestas, setRespuestas] = useState<Record<number, number>>({});
  const [faltantesIds, setFaltantesIds] = useState<Set<number>>(new Set());
  const [segundosRestantes, setSegundosRestantes] = useState<number>(0);

  const [cargando, setCargando] = useState(true);
  const [enviando, setEnviando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Evita doble incremento de cantidadAccesos en React StrictMode
  const inicializadoRef = useRef(false);

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CANDIDATO")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

  useEffect(() => {
    if (!hydrated || !session || session.rol !== "CANDIDATO" || !session.idCuestionario) {
      return;
    }
    if (inicializadoRef.current) {
      return;
    }
    inicializadoRef.current = true;

    const cargar = async () => {
      setCargando(true);
      setError(null);
      try {
        const data = await obtenerEstadoCuestionario(session.idCuestionario!, true);
        setEstado(data);
        setSegundosRestantes(data.tiempoRestanteSegundos ?? 0);
      } catch (err) {
        setError(
          err instanceof ApiError
            ? err.message
            : "No se pudo cargar el cuestionario asignado"
        );
      } finally {
        setCargando(false);
      }
    };
    void cargar();
  }, [hydrated, session]);

  // Temporizador en vivo mientras el cuestionario está EN_PROCESO
  useEffect(() => {
    if (!estado || estado.estado !== "EN_PROCESO") return;
    if (segundosRestantes <= 0) return;

    const interval = window.setInterval(() => {
      setSegundosRestantes((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => window.clearInterval(interval);
  }, [estado, segundosRestantes]);

  const handleAceptarInstrucciones = async () => {
    if (!session?.idCuestionario) return;
    setError(null);
    setEnviando(true);
    try {
      const data = await iniciarCuestionario(session.idCuestionario);
      setEstado(data);
      setSegundosRestantes(data.tiempoRestanteSegundos ?? 0);
      setRespuestas({});
      setFaltantesIds(new Set());
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudo iniciar el cuestionario"
      );
    } finally {
      setEnviando(false);
    }
  };

  const handleSeleccionarOpcion = (idPregunta: number, idOpcion: number) => {
    setRespuestas((prev) => ({ ...prev, [idPregunta]: idOpcion }));
    setFaltantesIds((prev) => {
      if (!prev.has(idPregunta)) return prev;
      const next = new Set(prev);
      next.delete(idPregunta);
      return next;
    });
  };

  const handleEnviarBloque = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!session?.idCuestionario || !estado?.bloqueActual) return;

    const preguntasBloque = estado.bloqueActual.preguntas;
    const sinResponder = preguntasBloque.filter((p) => respuestas[p.idPregunta] == null);

    if (sinResponder.length > 0) {
      setFaltantesIds(new Set(sinResponder.map((p) => p.idPregunta)));
      setError(
        `Debe responder todas las preguntas del bloque antes de continuar. Faltan: ${sinResponder
          .map((p) => `Pregunta ${p.orden}`)
          .join(", ")}.`
      );
      return;
    }

    setError(null);
    setFaltantesIds(new Set());
    setEnviando(true);
    try {
      const payload = preguntasBloque.map((p) => ({
        idPregunta: p.idPregunta,
        idOpcion: respuestas[p.idPregunta],
      }));
      const next = await responderBloque(
        session.idCuestionario,
        estado.bloqueActual.idBloque,
        payload
      );
      setEstado(next);
      setSegundosRestantes(next.tiempoRestanteSegundos ?? 0);
      setRespuestas({});
      setFaltantesIds(new Set());
      window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudieron guardar las respuestas del bloque"
      );
    } finally {
      setEnviando(false);
    }
  };

  const handleSalir = () => {
    logout();
    router.push("/");
  };

  if (!hydrated || !session || session.rol !== "CANDIDATO") {
    return (
      <div className="flex min-h-screen items-center justify-center bg-canvas px-4 text-sm text-muted">
        <div className="flex items-center gap-2.5 rounded-md border border-border bg-surface px-4 py-2.5">
          <span className="h-2 w-2 animate-pulse rounded-full bg-accent" />
          <span>Verificando acceso al cuestionario...</span>
        </div>
      </div>
    );
  }

  const enProceso = Boolean(estado && estado.estado === "EN_PROCESO" && estado.bloqueActual);
  const tiempoCritico = segundosRestantes <= 300;
  const progreso = estado
    ? Math.min(100, Math.max(3, estado.porcentajeAvance))
    : 0;
  const respondidasEnBloque = estado?.bloqueActual
    ? estado.bloqueActual.preguntas.filter((p) => respuestas[p.idPregunta] != null).length
    : 0;
  const totalEnBloque = estado?.bloqueActual?.preguntas.length ?? 0;

  return (
    <div className="min-h-screen bg-canvas text-ink">
      {/* Barra superior sticky de sala de evaluación (Azul Noche Profundo) */}
      <header className="sticky top-0 z-30 border-b border-sidebar-border bg-sidebar text-sidebar-ink shadow-sm">
        <div className="mx-auto flex max-w-3xl flex-wrap items-center justify-between gap-3 px-4 py-3.5 sm:px-6">
          <div className="min-w-0">
            <div className="flex items-center gap-2.5">
              <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-md bg-accent font-mono text-xs font-semibold text-white shadow-sm">
                CH
              </span>
              <h1 className="truncate font-display text-sm font-semibold text-sidebar-ink sm:text-base">
                {session.nombre} {session.apellido}
              </h1>
              <span className="hidden font-mono text-xs text-sidebar-muted sm:inline">
                {session.identificador}
              </span>
            </div>
            {estado && (
              <p className="mt-1 truncate text-xs text-sidebar-muted">
                {estado.nombrePuesto} ({estado.nombreEmpresa}) ·{" "}
                <span className="font-mono tabular-nums">
                  Accesos {estado.cantidadAccesos}/{estado.cantidadMaximaAccesos}
                </span>
              </p>
            )}
          </div>

          <div className="flex items-center gap-2.5">
            {enProceso && (
              <div
                aria-label="Tiempo restante"
                className={`flex items-center gap-2 rounded-md border px-3 py-1.5 font-mono text-sm font-semibold tabular-nums ${
                  tiempoCritico
                    ? "border-danger-border bg-danger-soft text-danger"
                    : "border-sidebar-border bg-sidebar-hover text-sidebar-ink"
                }`}
              >
                <span
                  className={`h-2 w-2 rounded-full ${
                    tiempoCritico ? "animate-pulse bg-danger-solid" : "bg-[#3B82F6]"
                  }`}
                />
                <span>{formatearTiempo(segundosRestantes)}</span>
              </div>
            )}

            <ThemeToggle variant="compact" />

            <button
              type="button"
              onClick={handleSalir}
              className="inline-flex items-center justify-center rounded-md border border-sidebar-border bg-sidebar-hover px-3 py-1.5 text-xs font-medium text-sidebar-ink transition-colors hover:border-sidebar-muted/60 hover:bg-[#243754] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/45 sm:text-sm"
            >
              {estado?.estado === "EN_PROCESO" ? "Salir y continuar luego" : "Salir"}
            </button>
          </div>
        </div>

        {/* Barra de progreso de 3px en Azul Cobalto */}
        {enProceso && (
          <div
            className="h-[3px] w-full bg-sidebar-border"
            role="progressbar"
            aria-valuenow={estado?.porcentajeAvance ?? 0}
            aria-valuemin={0}
            aria-valuemax={100}
          >
            <div
              className="h-full bg-accent transition-all duration-300"
              style={{ width: `${progreso}%` }}
            />
          </div>
        )}
      </header>

      <main className="mx-auto max-w-3xl px-4 py-8 sm:px-6">
        {cargando ? (
          <div className="panel flex items-center justify-center gap-3 p-10 text-sm text-muted">
            <span className="h-2.5 w-2.5 animate-pulse rounded-full bg-accent" />
            <span>Cargando cuestionario...</span>
          </div>
        ) : (
          <>
            {error && (
              <div className="alert-error mb-6" role="alert">
                {error}
              </div>
            )}

            {/* ESTADO ACTIVO: INSTRUCCIONES */}
            {estado && estado.estado === "ACTIVO" && (
              <section className="panel p-6 sm:p-8">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="badge-accent font-mono">CU 26 · Evaluación asignada</span>
                  <span className="font-mono text-xs tabular-nums text-muted">
                    Accesos {estado.cantidadAccesos}/{estado.cantidadMaximaAccesos}
                  </span>
                </div>

                <h2 className="mt-4 font-display text-xl font-semibold text-ink">
                  Cuestionario — Instrucciones
                </h2>
                <p className="mt-1.5 text-sm text-muted">
                  Está por comenzar la evaluación para{" "}
                  <strong className="font-medium text-ink">{estado.nombrePuesto}</strong>{" "}
                  ({estado.nombreEmpresa}).
                </p>

                <div className="mt-5 rounded-lg border border-accent-border bg-accent-soft p-5 text-sm leading-relaxed text-ink whitespace-pre-line">
                  {estado.instrucciones}
                </div>

                <dl className="mt-6 grid gap-4 sm:grid-cols-2">
                  <div className="rounded-lg border border-border bg-elevated p-4">
                    <dt className="text-xs font-medium text-muted">
                      Tiempo máximo total
                    </dt>
                    <dd className="mt-1 font-mono text-lg font-medium tabular-nums text-ink">
                      {estado.tiempoMaximoMinutos} minutos
                    </dd>
                  </div>
                  <div className="rounded-lg border border-border bg-elevated p-4">
                    <dt className="text-xs font-medium text-muted">
                      Cantidad máxima de accesos
                    </dt>
                    <dd className="mt-1 font-mono text-lg font-medium tabular-nums text-ink">
                      {estado.cantidadMaximaAccesos} ingresos
                    </dd>
                  </div>
                </dl>

                <div className="mt-8 flex flex-wrap justify-end gap-3 border-t border-border pt-5">
                  <button
                    type="button"
                    onClick={handleSalir}
                    className="btn-secondary"
                  >
                    Cancelar
                  </button>
                  <button
                    type="button"
                    disabled={enviando}
                    onClick={() => void handleAceptarInstrucciones()}
                    className="btn-primary px-6"
                  >
                    {enviando ? "Iniciando..." : "Aceptar y comenzar"}
                  </button>
                </div>
              </section>
            )}

            {/* ESTADO EN_PROCESO: WIZARD POR BLOQUES (SIN BOTÓN DE RETROCESO) */}
            {estado && estado.estado === "EN_PROCESO" && estado.bloqueActual && (
              <form onSubmit={(e) => void handleEnviarBloque(e)} className="space-y-5">
                <div className="panel flex flex-wrap items-center justify-between gap-3 px-5 py-4">
                  <div>
                    <p className="font-display text-sm font-semibold text-ink sm:text-base">
                      Bloque{" "}
                      <span className="font-mono tabular-nums">
                        {estado.numeroBloqueActual}
                      </span>{" "}
                      de{" "}
                      <span className="font-mono tabular-nums">
                        {estado.totalBloques}
                      </span>
                    </p>
                    <p className="mt-0.5 text-xs text-muted">
                      Avance completado:{" "}
                      <span className="font-mono tabular-nums text-ink">
                        {estado.porcentajeAvance}%
                      </span>{" "}
                      · Una vez enviado el bloque no podrá volver atrás.
                    </p>
                  </div>
                  <span className="badge-neutral font-mono tabular-nums">
                    {respondidasEnBloque}/{totalEnBloque} respondidas
                  </span>
                </div>

                {/* Preguntas del bloque actual */}
                {estado.bloqueActual.preguntas.map((pregunta) => {
                  const falta = faltantesIds.has(pregunta.idPregunta);
                  const elegida = respuestas[pregunta.idPregunta];
                  return (
                    <article
                      key={pregunta.idPregunta}
                      className={`panel p-5 sm:p-6 transition-colors ${
                        falta ? "border-danger ring-2 ring-danger/25" : "border-border"
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <span className="font-mono text-xs font-semibold tabular-nums text-accent">
                            Pregunta {pregunta.orden}
                          </span>
                          <h3 className="mt-1.5 font-display text-base font-medium leading-snug text-ink">
                            {pregunta.enunciado}
                          </h3>
                          {pregunta.descripcion && (
                            <p className="mt-1.5 text-xs leading-relaxed text-muted">
                              {pregunta.descripcion}
                            </p>
                          )}
                        </div>
                        {falta && (
                          <span className="badge-danger shrink-0">Sin responder</span>
                        )}
                      </div>

                      <div className="mt-4 space-y-2.5">
                        {pregunta.opciones.map((opcion) => {
                          const checked = elegida === opcion.idOpcion;
                          return (
                            <label
                              key={opcion.idOpcion}
                              className={`flex w-full cursor-pointer items-center gap-3.5 rounded-lg border px-4 py-3 text-sm transition-colors ${
                                checked
                                  ? "border-accent bg-accent-soft font-medium text-ink ring-1 ring-accent"
                                  : "border-border bg-surface text-ink hover:border-border-strong hover:bg-elevated"
                              }`}
                            >
                              <input
                                type="radio"
                                name={`pregunta-${pregunta.idPregunta}`}
                                value={opcion.idOpcion}
                                checked={checked}
                                onChange={() =>
                                  handleSeleccionarOpcion(pregunta.idPregunta, opcion.idOpcion)
                                }
                                className="h-4 w-4 shrink-0 accent-accent"
                              />
                              <span className="leading-snug">{opcion.texto}</span>
                            </label>
                          );
                        })}
                      </div>
                    </article>
                  );
                })}

                <div className="flex justify-end pt-2">
                  <button
                    type="submit"
                    disabled={enviando}
                    className="btn-primary px-6 py-2.5"
                  >
                    {enviando
                      ? "Guardando..."
                      : estado.esUltimoBloque
                      ? "Finalizar cuestionario"
                      : "Guardar bloque y continuar"}
                  </button>
                </div>
              </form>
            )}

            {/* ESTADOS TERMINALES: COMPLETO / INCOMPLETO / SIN_CONTESTAR */}
            {estado && !estado.puedeContinuar && (
              <section className="panel p-8 text-center sm:p-10">
                <div
                  className={`mx-auto flex h-12 w-12 items-center justify-center rounded-full border ${
                    estado.estado === "COMPLETO"
                      ? "border-success-border bg-success-soft text-success"
                      : "border-warning-border bg-warning-soft text-warning"
                  }`}
                >
                  {estado.estado === "COMPLETO" ? (
                    <svg
                      viewBox="0 0 20 20"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="1.8"
                      className="h-6 w-6"
                      aria-hidden="true"
                    >
                      <path
                        d="M5 10.5 8.5 14 15 6.5"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                      />
                    </svg>
                  ) : (
                    <svg
                      viewBox="0 0 20 20"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="1.8"
                      className="h-6 w-6"
                      aria-hidden="true"
                    >
                      <circle cx="10" cy="10" r="7" />
                      <path d="M10 6.5V10l2.5 1.5" strokeLinecap="round" />
                    </svg>
                  )}
                </div>

                <div className="mt-4">
                  <span
                    className={`${
                      estado.estado === "COMPLETO" ? "badge-success" : "badge-warning"
                    } font-mono`}
                  >
                    {estado.estado}
                  </span>
                </div>

                <h2 className="mt-4 font-display text-xl font-semibold text-ink">
                  {estado.estado === "COMPLETO"
                    ? "El cuestionario ha sido completado con éxito"
                    : estado.estado === "INCOMPLETO"
                    ? "Tiempo agotado o cuestionario finalizado"
                    : "Cuestionario finalizado"}
                </h2>
                <p className="mx-auto mt-2 max-w-lg text-sm leading-relaxed text-muted">
                  {estado.mensaje}
                </p>

                <button
                  type="button"
                  onClick={handleSalir}
                  className="btn-primary mt-6 px-6 py-2.5"
                >
                  Volver al inicio
                </button>
              </section>
            )}
          </>
        )}
      </main>
    </div>
  );
}
