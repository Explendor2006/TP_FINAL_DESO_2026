"use client";

import React, { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ApiError } from "@/lib/api";
import { buscarGruposOpciones, type GrupoOpcionDTO } from "@/lib/opcionesApi";
import {
  buscarPreguntas,
  crearPregunta,
  eliminarPregunta,
  listarCompetenciasActivas,
  listarFactoresDeCompetencia,
  modificarPregunta,
  type FactorDTO,
  type PreguntaDTO,
  type TipoPregunta,
} from "@/lib/preguntasApi";
import type { CompetenciaDTO } from "@/lib/puestosApi";
import { useAuth } from "@/context/AuthContext";

type ModoModal = "ALTA" | "EDICION" | null;

interface PonderacionFila {
  orden: number;
  texto: string;
  puntaje: string;
}

export default function PreguntasPage() {
  const router = useRouter();
  const { session, hydrated } = useAuth();

  // Filtros de búsqueda (CU 20)
  const [filtroCompetencia, setFiltroCompetencia] = useState("");
  const [filtroFactor, setFiltroFactor] = useState("");
  const [filtroNombre, setFiltroNombre] = useState("");

  // Catálogos
  const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
  const [factoresFormulario, setFactoresFormulario] = useState<FactorDTO[]>([]);
  const [gruposOpciones, setGruposOpciones] = useState<GrupoOpcionDTO[]>([]);
  const [preguntas, setPreguntas] = useState<PreguntaDTO[]>([]);
  const [cargando, setCargando] = useState(true);

  // Modal Alta / Edición (CU 21 / CU 22)
  const [modoModal, setModoModal] = useState<ModoModal>(null);
  const [preguntaEditando, setPreguntaEditando] = useState<PreguntaDTO | null>(null);
  const [idCompetenciaSel, setIdCompetenciaSel] = useState("");
  const [idFactorSel, setIdFactorSel] = useState("");
  const [idGrupoSel, setIdGrupoSel] = useState("");
  const [nombre, setNombre] = useState("");
  const [enunciado, setEnunciado] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [tipo, setTipo] = useState<TipoPregunta>("SINGLE_CHOICE");
  const [ponderaciones, setPonderaciones] = useState<PonderacionFila[]>([]);

  // Confirmación baja lógica (CU 23)
  const [preguntaAEliminar, setPreguntaAEliminar] = useState<PreguntaDTO | null>(null);

  const [errores, setErrores] = useState<string[]>([]);
  const [erroresModal, setErroresModal] = useState<string[]>([]);
  const [guardando, setGuardando] = useState(false);
  const [mensajeExito, setMensajeExito] = useState<string | null>(null);

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

  const cargarInicial = async () => {
    setCargando(true);
    try {
      const [comps, grps, pregs] = await Promise.all([
        listarCompetenciasActivas(),
        buscarGruposOpciones(),
        buscarPreguntas(),
      ]);
      setCompetencias(comps);
      setGruposOpciones(grps);
      setPreguntas(pregs);
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : "No se pudieron cargar los datos del banco de preguntas";
      setErrores([msg]);
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => {
    if (hydrated && session?.rol === "CONSULTOR") {
      void cargarInicial();
    }
  }, [hydrated, session]);

  const sumaPonderaciones = useMemo(() => {
    return ponderaciones.reduce((acc, fila) => {
      const val = Number(fila.puntaje);
      return acc + (Number.isFinite(val) ? val : 0);
    }, 0);
  }, [ponderaciones]);

  const sumaEsValida = Math.abs(sumaPonderaciones - 10) < 1e-6;

  const handleBuscar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrores([]);
    setCargando(true);
    try {
      const lista = await buscarPreguntas({
        competencia: filtroCompetencia,
        factor: filtroFactor,
        nombre: filtroNombre,
      });
      setPreguntas(lista);
    } catch (err) {
      setErrores([
        err instanceof ApiError ? err.message : "Error al buscar preguntas",
      ]);
    } finally {
      setCargando(false);
    }
  };

  const handleCambioCompetencia = async (idCompStr: string) => {
    setIdCompetenciaSel(idCompStr);
    setIdFactorSel("");
    setFactoresFormulario([]);
    if (!idCompStr) return;
    try {
      const facs = await listarFactoresDeCompetencia(Number(idCompStr));
      setFactoresFormulario(facs);
    } catch {
      setErroresModal(["No se pudieron cargar los factores de la competencia"]);
    }
  };

  const handleCambioGrupo = (idGrupoStr: string) => {
    setIdGrupoSel(idGrupoStr);
    const grupo = gruposOpciones.find((g) => String(g.id) === idGrupoStr);
    if (!grupo) {
      setPonderaciones([]);
      return;
    }
    setPonderaciones(
      grupo.items.map((it, idx) => ({
        orden: it.orden,
        texto: it.descripcion,
        puntaje: idx === 0 ? "10" : "0",
      }))
    );
  };

  const abrirAlta = () => {
    setModoModal("ALTA");
    setPreguntaEditando(null);
    setIdCompetenciaSel("");
    setIdFactorSel("");
    setFactoresFormulario([]);
    setIdGrupoSel("");
    setNombre("");
    setEnunciado("");
    setDescripcion("");
    setTipo("SINGLE_CHOICE");
    setPonderaciones([]);
    setErroresModal([]);
  };

  const abrirEdicion = (p: PreguntaDTO) => {
    setModoModal("EDICION");
    setPreguntaEditando(p);
    setIdCompetenciaSel(p.idCompetencia ? String(p.idCompetencia) : "");
    setIdFactorSel(String(p.idFactor));
    setIdGrupoSel(p.idGrupoOpcion ? String(p.idGrupoOpcion) : "");
    setNombre(p.nombre);
    setEnunciado(p.enunciado);
    setDescripcion(p.descripcion ?? "");
    setTipo(p.tipo);
    setPonderaciones(
      p.opciones.map((op) => ({
        orden: op.orden,
        texto: op.texto,
        puntaje: String(op.puntaje),
      }))
    );
    setErroresModal([]);
  };

  const cerrarModal = () => {
    setModoModal(null);
    setPreguntaEditando(null);
    setErroresModal([]);
  };

  const handleGuardarPregunta = async (e: React.FormEvent) => {
    e.preventDefault();
    setErroresModal([]);
    setMensajeExito(null);

    const errs: string[] = [];
    if (modoModal === "ALTA" && !idCompetenciaSel) {
      errs.push("Debe seleccionar una competencia");
    }
    if (modoModal === "ALTA" && !idFactorSel) {
      errs.push("Debe seleccionar un factor");
    }
    if (!nombre.trim()) errs.push("El nombre de la pregunta es obligatorio");
    if (nombre.trim().length > 150) {
      errs.push("El nombre no puede superar los 150 caracteres");
    }
    if (!enunciado.trim()) errs.push("El enunciado de la pregunta es obligatorio");
    if (!idGrupoSel) errs.push("Debe seleccionar un grupo de opciones de respuesta");

    if (ponderaciones.length > 0) {
      const hayNegativos = ponderaciones.some((p) => {
        const val = Number(p.puntaje);
        return !Number.isFinite(val) || val < 0 || val > 10;
      });
      if (hayNegativos) {
        errs.push("Todas las ponderaciones deben ser números entre 0 y 10");
      } else if (!sumaEsValida) {
        errs.push(
          `Las ponderaciones deben sumar exactamente 10 puntos (actual: ${sumaPonderaciones.toFixed(2)})`
        );
      }
    }

    if (errs.length > 0) {
      setErroresModal(errs);
      return;
    }

    setGuardando(true);
    try {
      const ponderacionesPayload = ponderaciones.map((p) => ({
        orden: p.orden,
        puntaje: Number(p.puntaje),
      }));

      if (modoModal === "ALTA") {
        const creada = await crearPregunta({
          idFactor: Number(idFactorSel),
          idGrupoOpcion: Number(idGrupoSel),
          nombre: nombre.trim(),
          enunciado: enunciado.trim(),
          descripcion: descripcion.trim() || undefined,
          tipo,
          ponderaciones: ponderacionesPayload,
        });
        setMensajeExito(`Pregunta "${creada.nombre}" creada correctamente.`);
      } else if (modoModal === "EDICION" && preguntaEditando) {
        const actualizada = await modificarPregunta(preguntaEditando.id, {
          idGrupoOpcion: Number(idGrupoSel),
          nombre: nombre.trim(),
          enunciado: enunciado.trim(),
          descripcion: descripcion.trim() || undefined,
          tipo,
          ponderaciones: ponderacionesPayload,
        });
        setMensajeExito(`Pregunta "${actualizada.nombre}" actualizada correctamente.`);
      }

      cerrarModal();
      const lista = await buscarPreguntas({
        competencia: filtroCompetencia,
        factor: filtroFactor,
        nombre: filtroNombre,
      });
      setPreguntas(lista);
    } catch (err) {
      if (err instanceof ApiError) {
        setErroresModal(err.details.length > 0 ? err.details : [err.message]);
      } else {
        setErroresModal(["No se pudo guardar la pregunta"]);
      }
    } finally {
      setGuardando(false);
    }
  };

  const confirmarBajaLogica = async () => {
    if (!preguntaAEliminar) return;
    setGuardando(true);
    setErrores([]);
    setMensajeExito(null);
    try {
      await eliminarPregunta(preguntaAEliminar.id, session?.usuarioId);
      setMensajeExito(
        `Pregunta "${preguntaAEliminar.nombre}" dada de baja correctamente.`
      );
      setPreguntaAEliminar(null);
      const lista = await buscarPreguntas({
        competencia: filtroCompetencia,
        factor: filtroFactor,
        nombre: filtroNombre,
      });
      setPreguntas(lista);
    } catch (err) {
      setErrores([
        err instanceof ApiError ? err.message : "No se pudo dar de baja la pregunta",
      ]);
      setPreguntaAEliminar(null);
    } finally {
      setGuardando(false);
    }
  };

  if (!hydrated || !session || session.rol !== "CONSULTOR") {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm text-slate-600">
        Verificando sesión...
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div>
            <h1 className="text-lg font-bold text-slate-900">
              CU 20–23 — Gestionar Preguntas
            </h1>
            <p className="text-xs text-slate-500">
              Búsqueda, alta, modificación y baja lógica con auditoría
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={abrirAlta}
              className="rounded-lg bg-indigo-600 px-3.5 py-1.5 text-sm font-semibold text-white hover:bg-indigo-700"
            >
              + Nueva Pregunta
            </button>
            <Link
              href="/dashboard"
              className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
            >
              Volver al panel
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-6 px-6 py-8">
        {errores.length > 0 && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
            {errores.map((e, i) => (
              <p key={i}>{e}</p>
            ))}
          </div>
        )}

        {mensajeExito && (
          <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm font-medium text-emerald-800">
            {mensajeExito}
          </div>
        )}

        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
          <form onSubmit={handleBuscar} className="grid gap-3 sm:grid-cols-4">
            <input
              type="text"
              value={filtroCompetencia}
              onChange={(e) => setFiltroCompetencia(e.target.value)}
              placeholder="Competencia (contiene)..."
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              type="text"
              value={filtroFactor}
              onChange={(e) => setFiltroFactor(e.target.value)}
              placeholder="Factor (contiene)..."
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <input
              type="text"
              value={filtroNombre}
              onChange={(e) => setFiltroNombre(e.target.value)}
              placeholder="Nombre pregunta (contiene)..."
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            <button
              type="submit"
              className="rounded-lg bg-slate-800 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-900"
            >
              Buscar (CU 20)
            </button>
          </form>
        </section>

        <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
          {cargando ? (
            <p className="p-8 text-center text-sm text-slate-500">
              Cargando banco de preguntas...
            </p>
          ) : preguntas.length === 0 ? (
            <p className="p-8 text-center text-sm text-slate-500">
              No se encontraron preguntas activas con los filtros aplicados.
            </p>
          ) : (
            <div className="divide-y divide-slate-200">
              {preguntas.map((p) => (
                <div
                  key={p.id}
                  className="flex flex-col justify-between gap-4 p-5 sm:flex-row sm:items-start"
                >
                  <div className="space-y-1.5">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-semibold text-indigo-700">
                        {p.competenciaNombre ?? "COMPETENCIA"}
                      </span>
                      <span className="rounded bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-700">
                        {p.factorNombre ?? `Factor #${p.idFactor}`}
                      </span>
                      {p.grupoOpcionNombre && (
                        <span className="rounded bg-amber-50 px-2 py-0.5 text-xs font-medium text-amber-800">
                          {p.grupoOpcionNombre}
                        </span>
                      )}
                    </div>
                    <h3 className="text-sm font-bold text-slate-900">{p.nombre}</h3>
                    <p className="text-sm text-slate-700">{p.enunciado}</p>
                    <div className="flex flex-wrap gap-2 pt-1">
                      {p.opciones.map((op) => (
                        <span
                          key={op.id ?? op.orden}
                          className="rounded border border-slate-200 bg-slate-50 px-2 py-0.5 text-xs text-slate-700"
                        >
                          {op.orden}. {op.texto}{" "}
                          <strong className="text-indigo-700">
                            ({op.puntaje} pts)
                          </strong>
                        </span>
                      ))}
                    </div>
                  </div>

                  <div className="flex shrink-0 gap-2">
                    <button
                      type="button"
                      onClick={() => abrirEdicion(p)}
                      className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100"
                    >
                      Modificar
                    </button>
                    <button
                      type="button"
                      onClick={() => setPreguntaAEliminar(p)}
                      className="rounded-lg border border-red-200 bg-red-50 px-3 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100"
                    >
                      Eliminar
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </main>

      {modoModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-xl bg-white p-6 shadow-xl">
            <h2 className="text-base font-bold text-slate-900">
              {modoModal === "ALTA"
                ? "CU 21 — Nueva Pregunta"
                : "CU 22 — Modificar Pregunta"}
            </h2>

            {erroresModal.length > 0 && (
              <div className="mt-3 rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700">
                <ul className="list-disc pl-4">
                  {erroresModal.map((e, i) => (
                    <li key={i}>{e}</li>
                  ))}
                </ul>
              </div>
            )}

            <form onSubmit={handleGuardarPregunta} className="mt-4 space-y-4">
              <div className="grid gap-3 sm:grid-cols-2">
                <div>
                  <label className="block text-xs font-medium text-slate-700">
                    Competencia *
                  </label>
                  {modoModal === "EDICION" ? (
                    <input
                      type="text"
                      disabled
                      value={preguntaEditando?.competenciaNombre ?? ""}
                      className="mt-1 w-full rounded-lg border border-slate-200 bg-slate-100 px-3 py-2 text-sm text-slate-600"
                    />
                  ) : (
                    <select
                      value={idCompetenciaSel}
                      onChange={(e) => void handleCambioCompetencia(e.target.value)}
                      className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                    >
                      <option value="">Seleccione competencia...</option>
                      {competencias.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.nombre}
                        </option>
                      ))}
                    </select>
                  )}
                </div>

                <div>
                  <label className="block text-xs font-medium text-slate-700">
                    Factor *
                  </label>
                  {modoModal === "EDICION" ? (
                    <input
                      type="text"
                      disabled
                      value={preguntaEditando?.factorNombre ?? ""}
                      className="mt-1 w-full rounded-lg border border-slate-200 bg-slate-100 px-3 py-2 text-sm text-slate-600"
                    />
                  ) : (
                    <select
                      value={idFactorSel}
                      onChange={(e) => setIdFactorSel(e.target.value)}
                      disabled={!idCompetenciaSel}
                      className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
                    >
                      <option value="">Seleccione factor...</option>
                      {factoresFormulario.map((f) => (
                        <option key={f.id} value={f.id}>
                          {f.orden}. {f.nombre}
                        </option>
                      ))}
                    </select>
                  )}
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700">
                  Nombre de la pregunta *
                </label>
                <input
                  type="text"
                  maxLength={150}
                  value={nombre}
                  onChange={(e) => setNombre(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700">
                  Enunciado *
                </label>
                <textarea
                  rows={2}
                  value={enunciado}
                  onChange={(e) => setEnunciado(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                />
              </div>

              <div className="grid gap-3 sm:grid-cols-2">
                <div>
                  <label className="block text-xs font-medium text-slate-700">
                    Descripción (opcional)
                  </label>
                  <input
                    type="text"
                    value={descripcion}
                    onChange={(e) => setDescripcion(e.target.value)}
                    className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700">
                    Grupo de Opciones de Respuesta *
                  </label>
                  <select
                    value={idGrupoSel}
                    onChange={(e) => handleCambioGrupo(e.target.value)}
                    className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  >
                    <option value="">Seleccione grupo...</option>
                    {gruposOpciones.map((g) => (
                      <option key={g.id} value={g.id}>
                        {g.nombre}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              {ponderaciones.length > 0 && (
                <div className="rounded-lg border border-slate-200 p-4">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-semibold text-slate-700">
                      Ponderación por opción (debe sumar exactamente 10)
                    </span>
                    <span
                      className={`rounded px-2 py-0.5 text-xs font-bold ${
                        sumaEsValida
                          ? "bg-emerald-100 text-emerald-800"
                          : "bg-red-100 text-red-700"
                      }`}
                    >
                      Suma: {sumaPonderaciones.toFixed(2)} / 10.00
                    </span>
                  </div>

                  <div className="mt-3 space-y-2">
                    {ponderaciones.map((fila, idx) => (
                      <div
                        key={fila.orden}
                        className="flex items-center justify-between gap-3 text-sm"
                      >
                        <span className="w-8 text-center font-medium text-slate-500">
                          {fila.orden}
                        </span>
                        <span className="flex-1 text-slate-800">{fila.texto}</span>
                        <input
                          type="number"
                          step="0.5"
                          min="0"
                          max="10"
                          value={fila.puntaje}
                          onChange={(e) => {
                            const val = e.target.value;
                            setPonderaciones((prev) =>
                              prev.map((item, i) =>
                                i === idx ? { ...item, puntaje: val } : item
                              )
                            );
                          }}
                          className="w-24 rounded-lg border border-slate-300 px-2 py-1 text-right text-sm"
                        />
                      </div>
                    ))}
                  </div>
                </div>
              )}

              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={cerrarModal}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
                >
                  Cancelar
                </button>
                <button
                  type="submit"
                  disabled={guardando}
                  className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {guardando ? "Guardando..." : "Aceptar"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {preguntaAEliminar && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl">
            <h2 className="text-base font-bold text-slate-900">
              CU 23 — Confirmar Baja Lógica
            </h2>
            <p className="mt-2 text-sm text-slate-600">
              ¿Está seguro de dar de baja la pregunta{" "}
              <strong>{preguntaAEliminar.nombre}</strong>? Esta acción quedará
              registrada en auditoría.
            </p>
            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPreguntaAEliminar(null)}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={() => void confirmarBajaLogica()}
                disabled={guardando}
                className="rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-50"
              >
                {guardando ? "Eliminando..." : "Confirmar Baja"}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
