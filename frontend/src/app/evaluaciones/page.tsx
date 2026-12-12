"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { ConsultorShell } from "@/components/ConsultorShell";
import { ApiError } from "@/lib/api";
import type { CandidatoDTO } from "@/lib/candidatosApi";
import { listarPuestos, type PuestoDTO } from "@/lib/puestosApi";
import {
  buscarCandidatosEvaluacion,
  descargarExcelEvaluacion,
  iniciarEvaluacion,
  validarCandidatos,
  validarCompetenciasPuesto,
  type CandidatoBloqueadoDTO,
  type EvaluacionDTO,
  type ValidacionCompetenciasDTO,
} from "@/lib/evaluacionesApi";
import { useAuth } from "@/context/AuthContext";

type PasoWizard = 1 | 2 | 3;

const PASOS: { num: PasoWizard; label: string }[] = [
  { num: 1, label: "Seleccionar candidatos" },
  { num: 2, label: "Elegir puesto y validar" },
  { num: 3, label: "Claves y exportación" },
];

export default function EvaluacionesPage() {
  const { session, hydrated } = useAuth();

  const [paso, setPaso] = useState<PasoWizard>(1);

  // Paso 1: búsqueda y selección de candidatos
  const [filtroApellido, setFiltroApellido] = useState("");
  const [filtroNombre, setFiltroNombre] = useState("");
  const [filtroNro, setFiltroNro] = useState("");
  const [resultadosBusqueda, setResultadosBusqueda] = useState<CandidatoDTO[]>([]);
  const [marcadosBusqueda, setMarcadosBusqueda] = useState<Set<number>>(new Set());
  const [candidatosAEvaluar, setCandidatosAEvaluar] = useState<CandidatoDTO[]>([]);
  const [marcadosAEvaluar, setMarcadosAEvaluar] = useState<Set<number>>(new Set());
  const [bloqueados, setBloqueados] = useState<CandidatoBloqueadoDTO[]>([]);
  const [buscando, setBuscando] = useState(false);

  // Paso 2: selección de puesto/función y validación de competencias
  const [puestos, setPuestos] = useState<PuestoDTO[]>([]);
  const [idPerfilSeleccionado, setIdPerfilSeleccionado] = useState<string>("");
  const [validacionComp, setValidacionComp] = useState<ValidacionCompetenciasDTO | null>(null);
  const [cargandoPuestos, setCargandoPuestos] = useState(false);
  const [validandoComp, setValidandoComp] = useState(false);

  // Paso 3: confirmación, claves generadas y exportación Excel
  const [evaluacionCreada, setEvaluacionCreada] = useState<EvaluacionDTO | null>(null);
  const [exportando, setExportando] = useState(false);

  const [procesando, setProcesando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [info, setInfo] = useState<string | null>(null);

  useEffect(() => {
    if (hydrated && session?.rol === "CONSULTOR") {
      void handleBuscarCandidatos(true);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [hydrated, session]);

  const handleBuscarCandidatos = async (cargaInicial = false) => {
    setError(null);
    setInfo(null);
    if (
      !cargaInicial &&
      !filtroApellido.trim() &&
      !filtroNombre.trim() &&
      !filtroNro.trim()
    ) {
      setError("Debe ingresar al menos un criterio de búsqueda o ver todos los candidatos.");
    }
    setBuscando(true);
    try {
      const lista = await buscarCandidatosEvaluacion({
        apellido: filtroApellido,
        nombre: filtroNombre,
        nroCandidato: filtroNro,
      });
      setResultadosBusqueda(lista);
      setMarcadosBusqueda(new Set());
      if (lista.length === 0 && !cargaInicial) {
        setInfo("No se encontraron candidatos que coincidan con los criterios ingresados.");
      }
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudo consultar el listado de candidatos"
      );
    } finally {
      setBuscando(false);
    }
  };

  const toggleMarcaBusqueda = (id: number) => {
    setMarcadosBusqueda((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const toggleMarcaAEvaluar = (id: number) => {
    setMarcadosAEvaluar((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleAgregarSeleccionados = () => {
    setError(null);
    setInfo(null);
    if (marcadosBusqueda.size === 0) {
      setError("Debe seleccionar uno o más candidatos de la grilla de búsqueda para agregar.");
      return;
    }
    const yaAgregados = new Set(candidatosAEvaluar.map((c) => c.id));
    const nuevos = resultadosBusqueda.filter(
      (c) => marcadosBusqueda.has(c.id) && !yaAgregados.has(c.id)
    );
    setCandidatosAEvaluar((prev) => [...prev, ...nuevos]);
    setMarcadosBusqueda(new Set());
    setBloqueados([]);
  };

  const handleQuitarSeleccionados = () => {
    setError(null);
    if (marcadosAEvaluar.size === 0) {
      setError("Seleccione al menos un candidato de la grilla 'Candidatos a evaluar' para quitar.");
      return;
    }
    setCandidatosAEvaluar((prev) => prev.filter((c) => !marcadosAEvaluar.has(c.id)));
    setMarcadosAEvaluar(new Set());
    setBloqueados([]);
  };

  const handleAvanzarPaso2 = async () => {
    setError(null);
    setInfo(null);
    setBloqueados([]);
    if (candidatosAEvaluar.length === 0) {
      setError("Debe seleccionar uno o más candidatos para continuar.");
      return;
    }
    setProcesando(true);
    try {
      const res = await validarCandidatos(candidatosAEvaluar.map((c) => c.id));
      if (!res.validos) {
        setBloqueados(res.candidatosConCuestionarioActivo);
        setError(res.mensaje);
        return;
      }
      setCargandoPuestos(true);
      const listaPuestos = await listarPuestos();
      setPuestos(listaPuestos);
      setPaso(2);
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudo validar la elegibilidad de los candidatos"
      );
    } finally {
      setProcesando(false);
      setCargandoPuestos(false);
    }
  };

  const handleSeleccionarPuesto = async (idStr: string) => {
    setIdPerfilSeleccionado(idStr);
    setValidacionComp(null);
    setError(null);
    if (!idStr) return;

    setValidandoComp(true);
    try {
      const res = await validarCompetenciasPuesto(Number(idStr));
      setValidacionComp(res);
      if (!res.evaluable) {
        setError(res.mensaje);
      }
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudieron validar las competencias del puesto"
      );
    } finally {
      setValidandoComp(false);
    }
  };

  const handleAvanzarPaso3 = () => {
    setError(null);
    if (!idPerfilSeleccionado) {
      setError("Debe seleccionar una función o puesto para continuar.");
      return;
    }
    if (!validacionComp || !validacionComp.evaluable) {
      setError(
        validacionComp?.mensaje ??
          "El puesto seleccionado no posee competencias evaluables."
      );
      return;
    }
    setPaso(3);
  };

  const handleFinalizarEvaluacion = async () => {
    if (!session || !idPerfilSeleccionado) return;
    setError(null);
    setProcesando(true);
    try {
      const creada = await iniciarEvaluacion({
        idPerfil: Number(idPerfilSeleccionado),
        idConsultor: session.usuarioId,
        idsCandidatos: candidatosAEvaluar.map((c) => c.id),
      });
      setEvaluacionCreada(creada);
      setInfo(
        `Evaluación ${creada.nroEvaluacion} generada correctamente. Puede exportar el listado con las claves a Excel.`
      );
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudo generar la evaluación"
      );
    } finally {
      setProcesando(false);
    }
  };

  const handleExportarExcel = async () => {
    if (!evaluacionCreada) return;
    setError(null);
    setExportando(true);
    try {
      await descargarExcelEvaluacion(
        evaluacionCreada.idEvaluacion,
        evaluacionCreada.nombreArchivoSugerido
      );
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "Ocurrió un error al descargar el archivo Excel"
      );
    } finally {
      setExportando(false);
    }
  };

  const handleNuevaEvaluacion = () => {
    setPaso(1);
    setCandidatosAEvaluar([]);
    setMarcadosAEvaluar(new Set());
    setBloqueados([]);
    setIdPerfilSeleccionado("");
    setValidacionComp(null);
    setEvaluacionCreada(null);
    setError(null);
    setInfo(null);
    void handleBuscarCandidatos(true);
  };

  return (
    <ConsultorShell
      title="Evaluación de Candidatos y Generación de Claves"
      description="Seleccione candidatos activos, valide las competencias del puesto y genere las claves de acceso."
      maxWidth="6xl"
      actions={
        <div className="flex items-center gap-2.5">
          <span className="badge-accent font-mono tabular-nums">CU 25</span>
          <Link href="/dashboard" className="btn-secondary">
            Volver al panel
          </Link>
        </div>
      }
    >
      <div className="space-y-6">
        {/* Indicador de pasos del wizard */}
        <ol className="grid gap-3 sm:grid-cols-3" aria-label="Pasos de la evaluación">
          {PASOS.map((item) => {
            const activo = paso === item.num && !(item.num === 3 && evaluacionCreada !== null);
            const completado = paso > item.num || (item.num === 3 && evaluacionCreada !== null);
            return (
              <li
                key={item.num}
                aria-current={activo ? "step" : undefined}
                className={`flex items-center justify-between gap-3 rounded-lg border px-4 py-3 text-sm transition-colors ${
                  activo
                    ? "border-accent bg-accent-soft text-ink ring-1 ring-accent"
                    : completado
                    ? "border-success-border bg-success-soft text-ink"
                    : "border-border bg-surface text-muted"
                }`}
              >
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className={`flex h-6 w-6 shrink-0 items-center justify-center rounded border font-mono text-xs font-medium tabular-nums ${
                      activo
                        ? "border-accent bg-accent text-white"
                        : completado
                        ? "border-success-border bg-surface text-success"
                        : "border-border bg-elevated text-muted"
                    }`}
                  >
                    {item.num}
                  </span>
                  <span className={`truncate ${activo ? "font-semibold" : "font-medium"}`}>
                    {item.label}
                  </span>
                </div>
                {completado && (
                  <span className="badge-success shrink-0">Listo</span>
                )}
              </li>
            );
          })}
        </ol>

        {error && (
          <div className="alert-error" role="alert">
            <p className="font-semibold text-danger">Atención</p>
            <p className="mt-1">{error}</p>
            {bloqueados.length > 0 && (
              <ul className="mt-2.5 space-y-1 border-t border-danger-border pt-2.5 text-xs">
                {bloqueados.map((b) => (
                  <li key={b.idCandidato} className="flex flex-wrap items-center gap-2">
                    <span className="font-medium text-ink">
                      {b.apellido}, {b.nombre}
                    </span>
                    <span className="font-mono tabular-nums text-muted">
                      ({b.tipoDocumento} {b.nroDocumento})
                    </span>
                    <span className="badge-danger font-mono">{b.estadoCuestionario}</span>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}

        {info && (
          <div className="alert-success" role="status">
            {info}
          </div>
        )}

        {/* PASO 1 */}
        {paso === 1 && (
          <div className="space-y-6">
            <section className="panel p-5 sm:p-6">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <h2 className="font-display text-base font-semibold text-ink">
                    Búsqueda de candidatos activos
                  </h2>
                  <p className="mt-0.5 text-xs text-muted">
                    Filtre por apellido, nombre o número y marque los candidatos a incorporar.
                  </p>
                </div>
                <span className="badge-neutral font-mono tabular-nums">
                  {resultadosBusqueda.length} resultados
                </span>
              </div>

              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  void handleBuscarCandidatos(false);
                }}
                className="mt-4 grid gap-4 sm:grid-cols-4"
              >
                <div>
                  <label htmlFor="filtro-apellido" className="label-field">
                    Apellido
                  </label>
                  <input
                    id="filtro-apellido"
                    type="text"
                    value={filtroApellido}
                    onChange={(e) => setFiltroApellido(e.target.value)}
                    placeholder="Ej. PEREZ"
                    className="input-field"
                  />
                </div>
                <div>
                  <label htmlFor="filtro-nombre" className="label-field">
                    Nombre
                  </label>
                  <input
                    id="filtro-nombre"
                    type="text"
                    value={filtroNombre}
                    onChange={(e) => setFiltroNombre(e.target.value)}
                    placeholder="Ej. LUCAS"
                    className="input-field"
                  />
                </div>
                <div>
                  <label htmlFor="filtro-nro" className="label-field">
                    Nro. candidato
                  </label>
                  <input
                    id="filtro-nro"
                    type="text"
                    value={filtroNro}
                    onChange={(e) => setFiltroNro(e.target.value)}
                    placeholder="Ej. 1003"
                    className="input-field font-mono tabular-nums"
                  />
                </div>
                <div className="flex items-end">
                  <button
                    type="submit"
                    disabled={buscando}
                    className="btn-primary w-full"
                  >
                    {buscando ? "Buscando..." : "Buscar"}
                  </button>
                </div>
              </form>

              <div className="table-shell mt-5 overflow-x-auto">
                <table>
                  <thead>
                    <tr>
                      <th className="w-12">Sel.</th>
                      <th>Nro.</th>
                      <th>Apellido y Nombre</th>
                      <th>Documento</th>
                      <th>Email</th>
                    </tr>
                  </thead>
                  <tbody>
                    {resultadosBusqueda.length === 0 ? (
                      <tr>
                        <td colSpan={5} className="py-8 text-center text-muted">
                          No hay candidatos para mostrar.
                        </td>
                      </tr>
                    ) : (
                      resultadosBusqueda.map((c) => {
                        const yaAgregado = candidatosAEvaluar.some((a) => a.id === c.id);
                        const marcado = marcadosBusqueda.has(c.id);
                        return (
                          <tr
                            key={c.id}
                            className={marcado ? "bg-accent-soft hover:bg-accent-soft" : undefined}
                          >
                            <td>
                              <input
                                type="checkbox"
                                disabled={yaAgregado}
                                checked={marcado}
                                onChange={() => toggleMarcaBusqueda(c.id)}
                                aria-label={`Seleccionar a ${c.apellido}, ${c.nombre}`}
                                className="h-4 w-4 rounded border-border-strong bg-surface accent-accent disabled:opacity-40"
                              />
                            </td>
                            <td className="font-mono text-xs tabular-nums text-muted">
                              {c.nroCandidato}
                            </td>
                            <td className="font-medium text-ink">
                              <span>
                                {c.apellido}, {c.nombre}
                              </span>
                              {yaAgregado && (
                                <span className="badge-success ml-2">Agregado</span>
                              )}
                            </td>
                            <td className="font-mono text-xs tabular-nums text-muted">
                              {c.tipoDocumento} {c.nroDocumento}
                            </td>
                            <td className="text-muted">{c.email}</td>
                          </tr>
                        );
                      })
                    )}
                  </tbody>
                </table>
              </div>

              <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
                <span className="font-mono text-xs tabular-nums text-muted">
                  {marcadosBusqueda.size} seleccionado(s) en búsqueda
                </span>
                <button
                  type="button"
                  onClick={handleAgregarSeleccionados}
                  className="btn-secondary"
                >
                  Agregar seleccionados
                </button>
              </div>
            </section>

            <section className="panel p-5 sm:p-6">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-2.5">
                  <h2 className="font-display text-base font-semibold text-ink">
                    Candidatos a evaluar
                  </h2>
                  <span className="badge-accent font-mono tabular-nums">
                    {candidatosAEvaluar.length}
                  </span>
                </div>
                <button
                  type="button"
                  onClick={handleQuitarSeleccionados}
                  disabled={candidatosAEvaluar.length === 0}
                  className="btn-danger-outline text-xs"
                >
                  Quitar seleccionados
                </button>
              </div>

              <div className="table-shell mt-4 overflow-x-auto">
                <table>
                  <thead>
                    <tr>
                      <th className="w-12">Sel.</th>
                      <th>Nro.</th>
                      <th>Apellido y Nombre</th>
                      <th>Documento</th>
                    </tr>
                  </thead>
                  <tbody>
                    {candidatosAEvaluar.length === 0 ? (
                      <tr>
                        <td colSpan={4} className="py-8 text-center text-muted">
                          Agregue uno o más candidatos desde la búsqueda superior.
                        </td>
                      </tr>
                    ) : (
                      candidatosAEvaluar.map((c) => {
                        const marcado = marcadosAEvaluar.has(c.id);
                        return (
                          <tr
                            key={c.id}
                            className={marcado ? "bg-danger-soft hover:bg-danger-soft" : undefined}
                          >
                            <td>
                              <input
                                type="checkbox"
                                checked={marcado}
                                onChange={() => toggleMarcaAEvaluar(c.id)}
                                aria-label={`Marcar para quitar a ${c.apellido}, ${c.nombre}`}
                                className="h-4 w-4 rounded border-border-strong bg-surface accent-danger"
                              />
                            </td>
                            <td className="font-mono text-xs tabular-nums text-muted">
                              {c.nroCandidato}
                            </td>
                            <td className="font-medium text-ink">
                              {c.apellido}, {c.nombre}
                            </td>
                            <td className="font-mono text-xs tabular-nums text-muted">
                              {c.tipoDocumento} {c.nroDocumento}
                            </td>
                          </tr>
                        );
                      })
                    )}
                  </tbody>
                </table>
              </div>

              <div className="mt-5 flex flex-wrap justify-end gap-3 border-t border-border pt-5">
                <Link href="/dashboard" className="btn-secondary">
                  Cancelar
                </Link>
                <button
                  type="button"
                  disabled={procesando}
                  onClick={() => void handleAvanzarPaso2()}
                  className="btn-primary"
                >
                  {procesando ? "Validando candidatos..." : "Siguiente"}
                </button>
              </div>
            </section>
          </div>
        )}

        {/* PASO 2 */}
        {paso === 2 && (
          <section className="panel p-5 sm:p-6">
            <h2 className="font-display text-base font-semibold text-ink">
              Selección de función o puesto
            </h2>
            <p className="mt-1 text-sm text-muted">
              El sistema verificará que cada competencia requerida posea al menos un factor activo con 2 o más preguntas activas.
            </p>

            <div className="mt-5 max-w-xl">
              <label htmlFor="select-puesto" className="label-field">
                Puesto / Función activa *
              </label>
              <select
                id="select-puesto"
                value={idPerfilSeleccionado}
                disabled={cargandoPuestos || validandoComp}
                onChange={(e) => void handleSeleccionarPuesto(e.target.value)}
                className="input-field"
              >
                <option value="">-- Seleccione un puesto --</option>
                {puestos.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.codigo} — {p.nombre} ({p.nombreEmpresa})
                  </option>
                ))}
              </select>
            </div>

            {validandoComp && (
              <div className="mt-5 flex items-center gap-2.5 text-sm text-muted">
                <span className="h-2 w-2 animate-pulse rounded-full bg-accent" />
                <span>Validando competencias del puesto...</span>
              </div>
            )}

            {validacionComp && (
              <div className="mt-6 space-y-4">
                <div
                  className={
                    validacionComp.evaluable ? "alert-success" : "alert-error"
                  }
                >
                  {validacionComp.mensaje}
                </div>

                <div className="flex flex-wrap items-baseline justify-between gap-2">
                  <h3 className="font-display text-sm font-semibold text-ink">
                    Competencias requeridas del puesto ({validacionComp.nombreEmpresa})
                  </h3>
                  <span className="font-mono text-xs tabular-nums text-muted">
                    {validacionComp.competenciasRequeridas.length} competencia(s)
                  </span>
                </div>

                <div className="table-shell overflow-x-auto">
                  <table>
                    <thead>
                      <tr>
                        <th>Código</th>
                        <th>Competencia</th>
                        <th className="text-right">Ponderación mínima</th>
                        <th>Estado</th>
                      </tr>
                    </thead>
                    <tbody>
                      {validacionComp.competenciasRequeridas.map((comp) => {
                        const noEval = validacionComp.competenciasNoEvaluables.includes(
                          comp.nombreCompetencia
                        );
                        return (
                          <tr key={comp.id}>
                            <td className="font-mono text-xs tabular-nums text-muted">
                              {comp.codigoCompetencia}
                            </td>
                            <td className="font-medium text-ink">
                              {comp.nombreCompetencia}
                            </td>
                            <td className="text-right font-mono font-medium tabular-nums text-ink">
                              {comp.puntajeMinimo}
                            </td>
                            <td>
                              {noEval ? (
                                <span className="badge-danger">No evaluable</span>
                              ) : (
                                <span className="badge-success">Evaluable</span>
                              )}
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            <div className="mt-6 flex flex-wrap justify-between gap-3 border-t border-border pt-5">
              <button
                type="button"
                onClick={() => {
                  setError(null);
                  setPaso(1);
                }}
                className="btn-secondary"
              >
                Volver a candidatos
              </button>
              <button
                type="button"
                disabled={!validacionComp || !validacionComp.evaluable}
                onClick={handleAvanzarPaso3}
                className="btn-primary"
              >
                Siguiente
              </button>
            </div>
          </section>
        )}

        {/* PASO 3 */}
        {paso === 3 && (
          <section className="panel p-5 sm:p-6">
            {!evaluacionCreada ? (
              <>
                <h2 className="font-display text-base font-semibold text-ink">
                  Confirmar generación de evaluación y claves
                </h2>
                <p className="mt-1 text-sm text-muted">
                  Puesto:{" "}
                  <strong className="font-medium text-ink">
                    {validacionComp?.nombrePerfil}
                  </strong>{" "}
                  ({validacionComp?.nombreEmpresa}) ·{" "}
                  <span className="font-mono tabular-nums text-ink">
                    {candidatosAEvaluar.length}
                  </span>{" "}
                  candidato(s) seleccionado(s).
                </p>

                <div className="table-shell mt-5 overflow-x-auto">
                  <table>
                    <thead>
                      <tr>
                        <th>Apellido</th>
                        <th>Nombre</th>
                        <th>Tipo Doc.</th>
                        <th>Nro. Documento</th>
                      </tr>
                    </thead>
                    <tbody>
                      {candidatosAEvaluar.map((c) => (
                        <tr key={c.id}>
                          <td className="font-medium text-ink">{c.apellido}</td>
                          <td className="text-ink">{c.nombre}</td>
                          <td className="text-muted">{c.tipoDocumento}</td>
                          <td className="font-mono text-xs tabular-nums text-muted">
                            {c.nroDocumento}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <div className="mt-6 flex flex-wrap justify-between gap-3 border-t border-border pt-5">
                  <button
                    type="button"
                    onClick={() => setPaso(2)}
                    className="btn-secondary"
                  >
                    Volver
                  </button>
                  <div className="flex flex-wrap gap-3">
                    <Link href="/dashboard" className="btn-secondary">
                      Cancelar
                    </Link>
                    <button
                      type="button"
                      disabled={procesando}
                      onClick={() => void handleFinalizarEvaluacion()}
                      className="btn-primary"
                    >
                      {procesando ? "Generando claves..." : "Finalizar y generar claves"}
                    </button>
                  </div>
                </div>
              </>
            ) : (
              <>
                <div className="flex flex-wrap items-start justify-between gap-4 border-b border-border pb-5">
                  <div>
                    <span className="badge-success font-mono tabular-nums">
                      Evaluación {evaluacionCreada.nroEvaluacion}
                    </span>
                    <h2 className="mt-2.5 font-display text-lg font-semibold text-ink">
                      Listado de Candidatos y Claves de Ingreso
                    </h2>
                    <p className="mt-0.5 text-sm text-muted">
                      {evaluacionCreada.nombrePerfil} — {evaluacionCreada.nombreEmpresa}
                    </p>
                    <p className="mt-2 text-xs text-muted">
                      Archivo sugerido:{" "}
                      <span className="font-mono text-ink">
                        {evaluacionCreada.nombreArchivoSugerido}
                      </span>
                    </p>
                  </div>
                  <button
                    type="button"
                    disabled={exportando}
                    onClick={() => void handleExportarExcel()}
                    className="btn-primary"
                  >
                    {exportando ? "Exportando..." : "Exportar a Excel (.xls)"}
                  </button>
                </div>

                <div className="table-shell mt-5 overflow-x-auto">
                  <table>
                    <thead>
                      <tr>
                        <th>Apellido</th>
                        <th>Nombre</th>
                        <th>Tipo Doc.</th>
                        <th>Nro. Documento</th>
                        <th>Clave de Ingreso</th>
                        <th>Estado</th>
                      </tr>
                    </thead>
                    <tbody>
                      {evaluacionCreada.candidatos.map((c) => (
                        <tr key={c.idCuestionario}>
                          <td className="font-medium text-ink">{c.apellido}</td>
                          <td className="text-ink">{c.nombre}</td>
                          <td className="text-muted">{c.tipoDocumento}</td>
                          <td className="font-mono text-xs tabular-nums text-muted">
                            {c.nroDocumento}
                          </td>
                          <td>
                            <span className="inline-flex items-center rounded border border-accent-border bg-accent-soft px-2.5 py-1 font-mono text-sm font-semibold tracking-[0.14em] tabular-nums text-accent">
                              {c.claveIngreso}
                            </span>
                          </td>
                          <td>
                            <span className="badge-success">{c.estado}</span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <div className="mt-6 flex flex-wrap justify-end gap-3 border-t border-border pt-5">
                  <button
                    type="button"
                    onClick={handleNuevaEvaluacion}
                    className="btn-secondary"
                  >
                    Nueva evaluación
                  </button>
                  <Link href="/dashboard" className="btn-primary">
                    Volver al panel
                  </Link>
                </div>
              </>
            )}
          </section>
        )}
      </div>
    </ConsultorShell>
  );
}
