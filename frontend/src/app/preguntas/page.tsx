"use client";

import React, { useEffect, useMemo, useState } from "react";
import { ConsultorShell } from "@/components/ConsultorShell";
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
  const porcentajeBarra = Math.min(100, Math.max(0, (sumaPonderaciones / 10) * 100));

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

  return (
    <ConsultorShell
      title="Banco de preguntas"
      description="Búsqueda, alta, modificación y baja lógica con registro de auditoría"
      maxWidth="6xl"
      actions={
        <button type="button" onClick={abrirAlta} className="btn-primary">
          + Nueva Pregunta
        </button>
      }
    >
      <div className="space-y-6">
        {errores.length > 0 && (
          <div className="alert-error space-y-1">
            {errores.map((e, i) => (
              <p key={i}>{e}</p>
            ))}
          </div>
        )}

        {mensajeExito && <div className="alert-success">{mensajeExito}</div>}

        <section className="panel p-5">
          <form onSubmit={handleBuscar} className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
            <input
              type="text"
              value={filtroCompetencia}
              onChange={(e) => setFiltroCompetencia(e.target.value)}
              placeholder="Competencia (contiene)..."
              aria-label="Filtrar por competencia"
              className="input-field"
            />
            <input
              type="text"
              value={filtroFactor}
              onChange={(e) => setFiltroFactor(e.target.value)}
              placeholder="Factor (contiene)..."
              aria-label="Filtrar por factor"
              className="input-field"
            />
            <input
              type="text"
              value={filtroNombre}
              onChange={(e) => setFiltroNombre(e.target.value)}
              placeholder="Nombre pregunta (contiene)..."
              aria-label="Filtrar por nombre de pregunta"
              className="input-field"
            />
            <button type="submit" className="btn-secondary w-full">
              Buscar preguntas
            </button>
          </form>
        </section>

        <section className="panel overflow-hidden">
          <div className="flex items-center justify-between border-b border-border px-5 py-3.5">
            <div className="flex items-center gap-2">
              <h2 className="font-display text-sm font-semibold text-ink">
                Preguntas activas
              </h2>
              <span className="badge-neutral font-mono">CU 20</span>
            </div>
            <span className="badge-neutral font-mono tabular-nums">
              {preguntas.length} {preguntas.length === 1 ? "pregunta" : "preguntas"}
            </span>
          </div>

          {cargando ? (
            <p className="px-6 py-12 text-center text-sm text-muted">
              Cargando banco de preguntas...
            </p>
          ) : preguntas.length === 0 ? (
            <p className="px-6 py-12 text-center text-sm text-muted">
              No se encontraron preguntas activas con los filtros aplicados.
            </p>
          ) : (
            <div className="divide-y divide-border">
              {preguntas.map((p) => (
                <div
                  key={p.id}
                  className="flex flex-col justify-between gap-4 px-5 py-4 transition-colors hover:bg-elevated/85 sm:flex-row sm:items-start"
                >
                  <div className="min-w-0 flex-1 space-y-2">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="badge-accent">
                        {p.competenciaNombre ?? "COMPETENCIA"}
                      </span>
                      <span className="badge-neutral">
                        {p.factorNombre ?? `Factor #${p.idFactor}`}
                      </span>
                      {p.grupoOpcionNombre && (
                        <span className="badge-warning">{p.grupoOpcionNombre}</span>
                      )}
                    </div>

                    <div>
                      <h3 className="text-sm font-semibold text-ink">{p.nombre}</h3>
                      <p className="mt-1 text-sm leading-relaxed text-muted">
                        {p.enunciado}
                      </p>
                    </div>

                    <div className="flex flex-wrap gap-2 pt-0.5">
                      {p.opciones.map((op) => (
                        <span
                          key={op.id ?? op.orden}
                          className="inline-flex items-center gap-1.5 rounded-md border border-border-strong bg-elevated px-2.5 py-1 text-xs text-ink"
                        >
                          <span className="font-mono text-[11px] font-medium tabular-nums text-muted">
                            {op.orden}.
                          </span>
                          <span>{op.texto}</span>
                          <span className="font-mono text-[11px] font-semibold tabular-nums text-accent">
                            ({op.puntaje} pts)
                          </span>
                        </span>
                      ))}
                    </div>
                  </div>

                  <div className="flex shrink-0 items-center gap-2">
                    <button
                      type="button"
                      onClick={() => abrirEdicion(p)}
                      className="btn-secondary px-3 py-1.5 text-xs"
                    >
                      Modificar
                    </button>
                    <button
                      type="button"
                      onClick={() => setPreguntaAEliminar(p)}
                      className="btn-danger-outline px-3 py-1.5 text-xs"
                    >
                      Eliminar
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>

      {modoModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-[#0F1B2D]/60 p-4 backdrop-blur-[1px]"
          role="dialog"
          aria-modal="true"
        >
          <div className="panel max-h-[90vh] w-full max-w-2xl overflow-y-auto bg-surface border border-border shadow-xl">
            <div className="sticky top-0 z-10 flex items-center justify-between border-b border-border bg-surface px-6 py-4">
              <div className="flex items-center gap-2.5">
                <h2 className="font-display text-base font-semibold text-ink">
                  {modoModal === "ALTA" ? "Nueva pregunta" : "Modificar pregunta"}
                </h2>
                <span className="badge-neutral font-mono">
                  {modoModal === "ALTA" ? "CU 21" : "CU 22"}
                </span>
              </div>
              <button
                type="button"
                onClick={cerrarModal}
                aria-label="Cerrar modal"
                className="rounded-md p-1 text-muted transition-colors hover:bg-elevated hover:text-ink"
              >
                ✕
              </button>
            </div>

            <form onSubmit={handleGuardarPregunta} className="space-y-4 p-6">
              {erroresModal.length > 0 && (
                <div className="alert-error text-xs">
                  <ul className="list-disc space-y-0.5 pl-4">
                    {erroresModal.map((e, i) => (
                      <li key={i}>{e}</li>
                    ))}
                  </ul>
                </div>
              )}

              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <label className="label-field">Competencia *</label>
                  {modoModal === "EDICION" ? (
                    <input
                      type="text"
                      disabled
                      readOnly
                      value={preguntaEditando?.competenciaNombre ?? ""}
                      className="input-field"
                    />
                  ) : (
                    <select
                      value={idCompetenciaSel}
                      onChange={(e) => void handleCambioCompetencia(e.target.value)}
                      className="input-field"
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
                  <label className="label-field">Factor *</label>
                  {modoModal === "EDICION" ? (
                    <input
                      type="text"
                      disabled
                      readOnly
                      value={preguntaEditando?.factorNombre ?? ""}
                      className="input-field"
                    />
                  ) : (
                    <select
                      value={idFactorSel}
                      onChange={(e) => setIdFactorSel(e.target.value)}
                      disabled={!idCompetenciaSel}
                      className="input-field"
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

              {modoModal === "EDICION" && (
                <p className="text-xs text-muted">
                  La competencia y el factor son de solo lectura una vez creada la pregunta.
                </p>
              )}

              <div>
                <label htmlFor="pregunta-nombre" className="label-field">
                  Nombre de la pregunta *
                </label>
                <input
                  id="pregunta-nombre"
                  type="text"
                  maxLength={150}
                  value={nombre}
                  onChange={(e) => setNombre(e.target.value)}
                  placeholder="Título breve identificador"
                  className="input-field"
                />
              </div>

              <div>
                <label htmlFor="pregunta-enunciado" className="label-field">
                  Enunciado *
                </label>
                <textarea
                  id="pregunta-enunciado"
                  rows={2}
                  value={enunciado}
                  onChange={(e) => setEnunciado(e.target.value)}
                  placeholder="Texto que leerá el candidato durante la evaluación"
                  className="input-field resize-y"
                />
              </div>

              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <label htmlFor="pregunta-descripcion" className="label-field">
                    Descripción (opcional)
                  </label>
                  <input
                    id="pregunta-descripcion"
                    type="text"
                    value={descripcion}
                    onChange={(e) => setDescripcion(e.target.value)}
                    placeholder="Nota interna para consultores"
                    className="input-field"
                  />
                </div>
                <div>
                  <label htmlFor="pregunta-grupo" className="label-field">
                    Grupo de opciones de respuesta *
                  </label>
                  <select
                    id="pregunta-grupo"
                    value={idGrupoSel}
                    onChange={(e) => handleCambioGrupo(e.target.value)}
                    className="input-field"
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
                <div className="rounded-lg border border-border-strong bg-canvas p-4">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="text-xs font-medium text-ink">
                      Ponderación por opción (debe sumar exactamente 10.00)
                    </span>
                    <span
                      className={`font-mono font-semibold tabular-nums ${
                        sumaEsValida ? "badge-success" : "badge-danger"
                      }`}
                    >
                      Suma: {sumaPonderaciones.toFixed(2)} / 10.00
                    </span>
                  </div>

                  <div className="mt-2.5 h-2 w-full overflow-hidden rounded-full bg-border">
                    <div
                      className={`h-full transition-all duration-150 ${
                        sumaEsValida
                          ? "bg-success-solid"
                          : sumaPonderaciones > 10
                            ? "bg-danger-solid"
                            : "bg-accent"
                      }`}
                      style={{ width: `${porcentajeBarra}%` }}
                    />
                  </div>

                  <div className="mt-3 divide-y divide-border rounded-md border border-border bg-surface">
                    {ponderaciones.map((fila, idx) => (
                      <div
                        key={fila.orden}
                        className="flex items-center justify-between gap-3 px-3 py-2 text-sm"
                      >
                        <span className="w-7 font-mono text-xs tabular-nums text-muted">
                          {fila.orden}.
                        </span>
                        <span className="flex-1 text-ink">{fila.texto}</span>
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
                          aria-label={`Puntaje opción ${fila.orden}`}
                          className="input-field w-24 py-1 text-right font-mono tabular-nums"
                        />
                      </div>
                    ))}
                  </div>
                </div>
              )}

              <div className="flex justify-end gap-2.5 border-t border-border pt-4">
                <button
                  type="button"
                  onClick={cerrarModal}
                  className="btn-secondary"
                >
                  Cancelar
                </button>
                <button
                  type="submit"
                  disabled={guardando}
                  className="btn-primary"
                >
                  {guardando
                    ? "Guardando..."
                    : modoModal === "ALTA"
                      ? "Crear pregunta"
                      : "Guardar cambios"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {preguntaAEliminar && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-[#0F1B2D]/60 p-4 backdrop-blur-[1px]"
          role="dialog"
          aria-modal="true"
        >
          <div className="panel w-full max-w-md bg-surface border border-border p-6 shadow-xl">
            <div className="flex items-center justify-between gap-2">
              <h2 className="font-display text-base font-semibold text-ink">
                Confirmar baja lógica
              </h2>
              <span className="badge-danger font-mono">CU 23</span>
            </div>
            <p className="mt-3 text-sm leading-relaxed text-muted">
              ¿Estás seguro de dar de baja la pregunta{" "}
              <strong className="font-medium text-ink">
                {preguntaAEliminar.nombre}
              </strong>
              ? Esta acción quedará registrada en auditoría.
            </p>
            <div className="mt-5 flex justify-end gap-2.5 border-t border-border pt-4">
              <button
                type="button"
                onClick={() => setPreguntaAEliminar(null)}
                className="btn-secondary"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={() => void confirmarBajaLogica()}
                disabled={guardando}
                className="inline-flex items-center justify-center rounded-md bg-danger-solid px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-danger focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-danger/50 disabled:cursor-not-allowed disabled:opacity-55"
              >
                {guardando ? "Eliminando..." : "Confirmar baja"}
              </button>
            </div>
          </div>
        </div>
      )}
    </ConsultorShell>
  );
}
