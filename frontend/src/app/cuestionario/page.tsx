"use client";

import React, { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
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
      <div className="flex min-h-screen items-center justify-center text-sm text-slate-600">
        Verificando acceso al cuestionario...
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-6 py-4">
          <div>
            <span className="rounded bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
              CU 26 — Completar Cuestionario
            </span>
            <h1 className="mt-1 text-base font-bold text-slate-900">
              {session.nombre} {session.apellido} · {session.identificador}
            </h1>
            {estado && (
              <p className="text-xs text-slate-500">
                Puesto: {estado.nombrePuesto} ({estado.nombreEmpresa}) · Accesos:{" "}
                {estado.cantidadAccesos}/{estado.cantidadMaximaAccesos}
              </p>
            )}
          </div>
          <button
            type="button"
            onClick={handleSalir}
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            {estado?.estado === "EN_PROCESO" ? "Salir y continuar luego" : "Salir"}
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-4xl px-6 py-8">
        {cargando ? (
          <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-600 shadow-sm">
            Cargando cuestionario...
          </div>
        ) : (
          <>
            {error && (
              <div className="mb-5 rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800">
                {error}
              </div>
            )}

            {/* ESTADO ACTIVO: INSTRUCCIONES */}
            {estado && estado.estado === "ACTIVO" && (
              <section className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
                <h2 className="text-xl font-bold text-slate-900">
                  Cuestionario — Instrucciones
                </h2>
                <p className="mt-2 text-sm text-slate-600">
                  Está a punto de comenzar la evaluación para{" "}
                  <strong>{estado.nombrePuesto}</strong> ({estado.nombreEmpresa}).
                </p>

                <div className="mt-5 rounded-xl border border-indigo-100 bg-indigo-50 p-5 text-sm leading-relaxed text-indigo-950">
                  {estado.instrucciones}
                </div>

                <dl className="mt-6 grid gap-4 sm:grid-cols-2">
                  <div className="rounded-xl border border-slate-200 bg-slate-50 p-4">
                    <dt className="text-xs font-medium uppercase text-slate-500">
                      Tiempo máximo total
                    </dt>
                    <dd className="mt-1 text-lg font-bold text-slate-900">
                      {estado.tiempoMaximoMinutos} minutos
                    </dd>
                  </div>
                  <div className="rounded-xl border border-slate-200 bg-slate-50 p-4">
                    <dt className="text-xs font-medium uppercase text-slate-500">
                      Cantidad máxima de accesos
                    </dt>
                    <dd className="mt-1 text-lg font-bold text-slate-900">
                      {estado.cantidadMaximaAccesos} ingresos
                    </dd>
                  </div>
                </dl>

                <div className="mt-8 flex justify-end gap-3">
                  <button
                    type="button"
                    onClick={handleSalir}
                    className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
                  >
                    Cancelar
                  </button>
                  <button
                    type="button"
                    disabled={enviando}
                    onClick={() => void handleAceptarInstrucciones()}
                    className="rounded-lg bg-emerald-600 px-6 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
                  >
                    {enviando ? "Iniciando..." : "Aceptar y comenzar"}
                  </button>
                </div>
              </section>
            )}

            {/* ESTADO EN_PROCESO: WIZARD POR BLOQUES */}
            {estado && estado.estado === "EN_PROCESO" && estado.bloqueActual && (
              <form onSubmit={(e) => void handleEnviarBloque(e)} className="space-y-6">
                {/* Barra de progreso y tiempo restante */}
                <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div>
                      <p className="text-sm font-semibold text-slate-900">
                        Bloque {estado.numeroBloqueActual} de {estado.totalBloques}
                      </p>
                      <p className="text-xs text-slate-500">
                        Avance completado: {estado.porcentajeAvance}% · Una vez enviado el bloque no podrá volver atrás.
                      </p>
                    </div>
                    <div
                      className={`rounded-lg px-3 py-1.5 font-mono text-sm font-bold ${
                        segundosRestantes <= 300
                          ? "bg-rose-100 text-rose-800"
                          : "bg-indigo-50 text-indigo-800"
                      }`}
                    >
                      Tiempo restante: {formatearTiempo(segundosRestantes)}
                    </div>
                  </div>
                  <div className="mt-3 h-2.5 w-full overflow-hidden rounded-full bg-slate-200">
                    <div
                      className="h-full rounded-full bg-indigo-600 transition-all"
                      style={{ width: `${Math.min(100, Math.max(5, estado.porcentajeAvance))}%` }}
                    />
                  </div>
                </div>

                {/* Preguntas del bloque actual */}
                {estado.bloqueActual.preguntas.map((pregunta) => {
                  const falta = faltantesIds.has(pregunta.idPregunta);
                  const elegida = respuestas[pregunta.idPregunta];
                  return (
                    <article
                      key={pregunta.idPregunta}
                      className={`rounded-2xl border bg-white p-6 shadow-sm ${
                        falta ? "border-rose-400 ring-2 ring-rose-100" : "border-slate-200"
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <span className="text-xs font-semibold uppercase text-indigo-600">
                            Pregunta {pregunta.orden}
                          </span>
                          <h3 className="mt-1 text-base font-semibold text-slate-900">
                            {pregunta.enunciado}
                          </h3>
                          {pregunta.descripcion && (
                            <p className="mt-1 text-xs text-slate-500">{pregunta.descripcion}</p>
                          )}
                        </div>
                        {falta && (
                          <span className="shrink-0 rounded bg-rose-100 px-2 py-0.5 text-xs font-semibold text-rose-700">
                            Sin responder
                          </span>
                        )}
                      </div>

                      <div className="mt-4 space-y-2">
                        {pregunta.opciones.map((opcion) => {
                          const checked = elegida === opcion.idOpcion;
                          return (
                            <label
                              key={opcion.idOpcion}
                              className={`flex cursor-pointer items-center gap-3 rounded-xl border px-4 py-3 text-sm transition ${
                                checked
                                  ? "border-indigo-600 bg-indigo-50 font-medium text-indigo-950"
                                  : "border-slate-200 hover:bg-slate-50"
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
                                className="h-4 w-4 accent-indigo-600"
                              />
                              <span>{opcion.texto}</span>
                            </label>
                          );
                        })}
                      </div>
                    </article>
                  );
                })}

                <div className="flex justify-end">
                  <button
                    type="submit"
                    disabled={enviando}
                    className="rounded-xl bg-indigo-600 px-6 py-3 text-sm font-semibold text-white shadow-sm hover:bg-indigo-700 disabled:opacity-50"
                  >
                    {enviando
                      ? "Guardando..."
                      : estado.esUltimoBloque
                      ? "Finalizar cuestionario"
                      : "Guardar bloque y continuar →"}
                  </button>
                </div>
              </form>
            )}

            {/* ESTADOS TERMINALES: COMPLETO / INCOMPLETO / SIN_CONTESTAR */}
            {estado && !estado.puedeContinuar && (
              <section className="rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm">
                <span
                  className={`inline-block rounded-full px-3 py-1 text-xs font-bold ${
                    estado.estado === "COMPLETO"
                      ? "bg-emerald-100 text-emerald-800"
                      : "bg-amber-100 text-amber-800"
                  }`}
                >
                  {estado.estado}
                </span>
                <h2 className="mt-4 text-xl font-bold text-slate-900">
                  {estado.estado === "COMPLETO"
                    ? "El Cuestionario ha sido completado con éxito"
                    : "Cuestionario finalizado"}
                </h2>
                <p className="mx-auto mt-2 max-w-lg text-sm text-slate-600">
                  {estado.mensaje}
                </p>
                <button
                  type="button"
                  onClick={handleSalir}
                  className="mt-6 rounded-lg bg-slate-900 px-6 py-2.5 text-sm font-semibold text-white hover:bg-slate-800"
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
