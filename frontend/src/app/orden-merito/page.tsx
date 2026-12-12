"use client";

import React, { useState, useEffect } from "react";
import Link from "next/link";
import { ConsultorShell } from "@/components/ConsultorShell";
import { ApiError } from "@/lib/api";
import {
  buscarPuestosOrdenMerito,
  emitirOrdenMerito,
  obtenerEvaluacionesPuesto,
  type CriterioOrdenMerito,
  type EvaluacionResumenDTO,
  type OrdenMeritoDTO,
  type PuestoResumenOrdenMeritoDTO,
} from "@/lib/reportesApi";
import { useAuth } from "@/context/AuthContext";

function fmtFecha(iso: string | null): string {
  if (!iso) return "—";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString("es-AR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function badgePorEstado(estado: string): string {
  switch (estado) {
    case "EN_PROCESO":
      return "badge-accent";
    case "COMPLETO":
      return "badge-success";
    case "INCOMPLETO":
    case "SIN_CONTESTAR":
      return "badge-warning";
    default:
      return "badge-neutral";
  }
}

export default function OrdenMeritoPage() {
  const { session, hydrated } = useAuth();

  // Paso 1: búsqueda de puestos
  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [empresa, setEmpresa] = useState("");
  const [puestos, setPuestos] = useState<PuestoResumenOrdenMeritoDTO[]>([]);
  const [idPerfilSel, setIdPerfilSel] = useState<number | null>(null);
  const [buscando, setBuscando] = useState(false);

  // Paso 2: selección de evaluaciones y criterio Strategy
  const [evaluaciones, setEvaluaciones] = useState<EvaluacionResumenDTO[]>([]);
  const [todasEvaluaciones, setTodasEvaluaciones] = useState(true);
  const [idsEvalSel, setIdsEvalSel] = useState<Set<number>>(new Set());
  const [criterio, setCriterio] = useState<CriterioOrdenMerito>("PUNTAJE_TOTAL");
  const [cargandoEvals, setCargandoEvals] = useState(false);

  // Paso 3: reporte generado
  const [reporte, setReporte] = useState<OrdenMeritoDTO | null>(null);
  const [emitiendo, setEmitiendo] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (hydrated && session?.rol === "CONSULTOR") {
      void handleBuscarPuestos(true);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [hydrated, session]);

  const handleBuscarPuestos = async (cargaInicial = false) => {
    setError(null);
    setReporte(null);
    setEvaluaciones([]);
    setIdPerfilSel(null);

    if (!cargaInicial && !codigo.trim() && !nombre.trim() && !empresa.trim()) {
      setError("Debe ingresar al menos un criterio de búsqueda para filtrar.");
    }

    setBuscando(true);
    try {
      const lista = await buscarPuestosOrdenMerito({ codigo, nombre, empresa });
      setPuestos(lista);
      if (lista.length === 0 && !cargaInicial) {
        setError("No se encontraron puestos que coincidan con los criterios ingresados.");
      }
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudieron consultar los puestos"
      );
    } finally {
      setBuscando(false);
    }
  };

  const handleCargarEvaluaciones = async () => {
    setError(null);
    setReporte(null);
    if (idPerfilSel == null) {
      setError("Debe seleccionar un puesto de la lista para poder emitir el Orden de Mérito.");
      return;
    }

    setCargandoEvals(true);
    try {
      const lista = await obtenerEvaluacionesPuesto(idPerfilSel);
      if (lista.length === 0) {
        setEvaluaciones([]);
        setError(
          "El puesto seleccionado no posee evaluaciones registradas. No es posible emitir el Orden de Mérito."
        );
        return;
      }
      setEvaluaciones(lista);
      setTodasEvaluaciones(true);
      setIdsEvalSel(new Set(lista.map((e) => e.idEvaluacion)));
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudieron consultar las evaluaciones del puesto"
      );
    } finally {
      setCargandoEvals(false);
    }
  };

  const toggleEvaluacion = (id: number) => {
    setTodasEvaluaciones(false);
    setIdsEvalSel((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleEmitirReporte = async () => {
    setError(null);
    if (idPerfilSel == null) {
      setError("Debe seleccionar un puesto.");
      return;
    }
    const seleccion = todasEvaluaciones ? [] : Array.from(idsEvalSel);
    if (!todasEvaluaciones && seleccion.length === 0) {
      setError("Debe seleccionar al menos una evaluación o la opción TODAS para continuar.");
      return;
    }

    setEmitiendo(true);
    try {
      const res = await emitirOrdenMerito(idPerfilSel, seleccion, criterio);
      setReporte(res);
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "No se pudo emitir el Orden de Mérito"
      );
    } finally {
      setEmitiendo(false);
    }
  };

  return (
    <ConsultorShell
      title="Reporte de Orden de Mérito por Puesto"
      description="Consulte puestos, seleccione las evaluaciones incluidas y emita el ranking por criterio."
      maxWidth="6xl"
      hideHeaderOnPrint
      actions={
        <div className="flex items-center gap-2.5">
          <span className="badge-accent font-mono tabular-nums">CU 28</span>
          <Link href="/dashboard" className="btn-secondary">
            Volver al panel
          </Link>
        </div>
      }
    >
      <div className="space-y-6">
        {error && (
          <div className="alert-error print:hidden" role="alert">
            {error}
          </div>
        )}

        {/* Buscador de puestos */}
        <section className="panel p-5 sm:p-6 print:hidden">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h2 className="font-display text-base font-semibold text-ink">
              1. Buscar y seleccionar puesto
            </h2>
            <span className="badge-neutral font-mono tabular-nums">
              {puestos.length} puestos
            </span>
          </div>

          <form
            onSubmit={(e) => {
              e.preventDefault();
              void handleBuscarPuestos(false);
            }}
            className="mt-4 grid gap-4 sm:grid-cols-4"
          >
            <div>
              <label htmlFor="om-codigo" className="label-field">
                Código
              </label>
              <input
                id="om-codigo"
                type="text"
                value={codigo}
                onChange={(e) => setCodigo(e.target.value)}
                placeholder="Ej. PUE-DEV"
                className="input-field font-mono"
              />
            </div>
            <div>
              <label htmlFor="om-nombre" className="label-field">
                Nombre del puesto
              </label>
              <input
                id="om-nombre"
                type="text"
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                placeholder="Ej. DESARROLLADOR"
                className="input-field"
              />
            </div>
            <div>
              <label htmlFor="om-empresa" className="label-field">
                Empresa
              </label>
              <input
                id="om-empresa"
                type="text"
                value={empresa}
                onChange={(e) => setEmpresa(e.target.value)}
                placeholder="Ej. TECHCORP"
                className="input-field"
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
                  <th>Código</th>
                  <th>Nombre del puesto</th>
                  <th>Empresa</th>
                  <th className="text-right">Candidatos</th>
                  <th className="text-right">Ev. completas</th>
                </tr>
              </thead>
              <tbody>
                {puestos.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-muted">
                      Sin puestos para mostrar.
                    </td>
                  </tr>
                ) : (
                  puestos.map((p) => {
                    const selected = idPerfilSel === p.idPerfil;
                    return (
                      <tr
                        key={p.idPerfil}
                        onClick={() => setIdPerfilSel(p.idPerfil)}
                        className={`cursor-pointer ${
                          selected ? "bg-accent-soft hover:bg-accent-soft" : ""
                        }`}
                      >
                        <td>
                          <input
                            type="radio"
                            name="puestoSel"
                            checked={selected}
                            onChange={() => setIdPerfilSel(p.idPerfil)}
                            aria-label={`Seleccionar puesto ${p.nombre}`}
                            className="h-4 w-4 accent-accent"
                          />
                        </td>
                        <td className="font-mono text-xs tabular-nums text-muted">
                          {p.codigo}
                        </td>
                        <td className="font-medium text-ink">{p.nombre}</td>
                        <td className="text-muted">{p.nombreEmpresa}</td>
                        <td className="text-right font-mono font-medium tabular-nums text-ink">
                          {p.cantidadCandidatos}
                        </td>
                        <td className="text-right font-mono font-medium tabular-nums text-success">
                          {p.evaluacionesCompletas}
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>

          <div className="mt-4 flex justify-end">
            <button
              type="button"
              disabled={cargandoEvals}
              onClick={() => void handleCargarEvaluaciones()}
              className="btn-primary"
            >
              {cargandoEvals ? "Cargando evaluaciones..." : "Emitir el orden de mérito"}
            </button>
          </div>
        </section>

        {/* Selector de evaluaciones y criterio Strategy */}
        {evaluaciones.length > 0 && (
          <section className="panel p-5 sm:p-6 print:hidden">
            <h2 className="font-display text-base font-semibold text-ink">
              2. Seleccionar evaluaciones y criterio de ordenamiento
            </h2>

            <div className="mt-4 flex flex-wrap items-center justify-between gap-4 border-b border-border pb-4">
              <label className="flex cursor-pointer items-center gap-2.5 text-sm font-medium text-ink">
                <input
                  type="checkbox"
                  checked={todasEvaluaciones}
                  onChange={(e) => {
                    const checked = e.target.checked;
                    setTodasEvaluaciones(checked);
                    if (checked) {
                      setIdsEvalSel(new Set(evaluaciones.map((ev) => ev.idEvaluacion)));
                    } else {
                      setIdsEvalSel(new Set());
                    }
                  }}
                  className="h-4 w-4 rounded border-border-strong bg-surface accent-accent"
                />
                <span>
                  TODAS las evaluaciones{" "}
                  <span className="font-mono text-xs tabular-nums text-muted">
                    ({evaluaciones.length})
                  </span>
                </span>
              </label>

              <div className="flex flex-wrap items-center gap-2.5">
                <label
                  htmlFor="select-criterio"
                  className="text-xs font-medium text-muted"
                >
                  Criterio (Strategy):
                </label>
                <select
                  id="select-criterio"
                  value={criterio}
                  onChange={(e) => setCriterio(e.target.value as CriterioOrdenMerito)}
                  className="input-field w-auto min-w-[280px]"
                >
                  <option value="PUNTAJE_TOTAL">
                    Puntaje total obtenido (Estándar CU 28)
                  </option>
                  <option value="PORCENTAJE_LOGRO">
                    Porcentaje promedio de logro sobre mínimos
                  </option>
                </select>
              </div>
            </div>

            <div className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
              {evaluaciones.map((ev) => {
                const checked = todasEvaluaciones || idsEvalSel.has(ev.idEvaluacion);
                return (
                  <label
                    key={ev.idEvaluacion}
                    className={`flex cursor-pointer items-start gap-3 rounded-lg border p-3.5 text-sm transition-colors ${
                      checked
                        ? "border-accent bg-accent-soft ring-1 ring-accent"
                        : "border-border bg-surface hover:border-border-strong hover:bg-elevated"
                    }`}
                  >
                    <input
                      type="checkbox"
                      checked={checked}
                      onChange={() => toggleEvaluacion(ev.idEvaluacion)}
                      className="mt-0.5 h-4 w-4 rounded border-border-strong bg-surface accent-accent"
                    />
                    <div className="min-w-0">
                      <p className="font-mono text-xs font-medium tabular-nums text-ink">
                        {ev.nroEvaluacion}
                      </p>
                      <p className="mt-1 font-mono text-xs tabular-nums text-muted">
                        {fmtFecha(ev.fechaCreacion)}
                      </p>
                      <p className="mt-0.5 text-xs text-muted tabular-nums">
                        {ev.cantidadCandidatos} cand. · {ev.evaluacionesCompletas} comp.
                      </p>
                    </div>
                  </label>
                );
              })}
            </div>

            <div className="mt-5 flex justify-end border-t border-border pt-5">
              <button
                type="button"
                disabled={emitiendo}
                onClick={() => void handleEmitirReporte()}
                className="btn-primary"
              >
                {emitiendo ? "Generando reporte..." : "Generar Orden de Mérito"}
              </button>
            </div>
          </section>
        )}

        {/* Reporte emitido */}
        {reporte && (
          <section className="panel p-5 sm:p-6 print:rounded-none print:border-0 print:bg-white print:p-0 print:text-slate-900">
            <div className="flex flex-wrap items-start justify-between gap-4 border-b border-border pb-4 print:border-slate-300">
              <div>
                <h2 className="font-display text-xl font-semibold text-ink print:text-slate-900">
                  Orden de Mérito — {reporte.nombrePerfil}
                </h2>
                <p className="mt-1 text-sm text-muted print:text-slate-700">
                  Empresa:{" "}
                  <strong className="font-medium text-ink print:text-slate-900">
                    {reporte.nombreEmpresa}
                  </strong>{" "}
                  · Código:{" "}
                  <span className="font-mono text-ink print:text-slate-900">
                    {reporte.codigoPerfil}
                  </span>
                </p>
                <p className="mt-1 text-xs text-muted print:text-slate-600">
                  Evaluaciones incluidas:{" "}
                  <strong className="font-mono font-medium text-ink print:text-slate-900">
                    {reporte.evaluacionesIncluidas}
                  </strong>{" "}
                  · Fecha de emisión:{" "}
                  <span className="font-mono tabular-nums">
                    {fmtFecha(reporte.fechaEmision)}
                  </span>{" "}
                  · Criterio: {reporte.descripcionCriterio}
                </p>
              </div>
              <button
                type="button"
                onClick={() => window.print()}
                className="btn-secondary print:hidden"
              >
                Imprimir reporte
              </button>
            </div>

            {/* Grilla 1: Orden de Mérito (Aprobados) */}
            <div className="mt-6">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="font-display text-sm font-semibold text-success print:text-slate-900">
                  1. Orden de Mérito — Candidatos que alcanzaron todas las ponderaciones mínimas
                </h3>
                <span className="badge-success font-mono tabular-nums">
                  {reporte.ordenDeMerito.length}
                </span>
              </div>
              <div className="table-shell mt-2.5 overflow-x-auto print:overflow-visible print:rounded-none print:border-slate-300 print:bg-white">
                <table>
                  <thead>
                    <tr className="print:bg-slate-100 print:text-slate-800">
                      <th className="w-12">#</th>
                      <th>Documento</th>
                      <th>Apellido y Nombre</th>
                      <th className="text-right">Puntaje</th>
                      <th className="text-right">% Logro</th>
                      <th>Fecha inicio</th>
                      <th>Fecha fin</th>
                      <th className="text-right">Accesos</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reporte.ordenDeMerito.length === 0 ? (
                      <tr>
                        <td
                          colSpan={8}
                          className="py-6 text-center text-muted print:text-slate-600"
                        >
                          Ningún candidato alcanzó todas las ponderaciones mínimas requeridas.
                        </td>
                      </tr>
                    ) : (
                      reporte.ordenDeMerito.map((c) => (
                        <tr key={c.idCuestionario} className="print:border-slate-200">
                          <td className="font-mono font-semibold tabular-nums text-success print:text-slate-900">
                            {c.posicion}
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-700">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="font-medium text-ink print:text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="text-right font-mono font-semibold tabular-nums text-ink print:text-slate-900">
                            {c.puntajeObtenido?.toFixed(2) ?? "—"}
                          </td>
                          <td className="text-right font-mono tabular-nums text-muted print:text-slate-700">
                            {c.porcentajeLogroPromedio != null
                              ? `${c.porcentajeLogroPromedio.toFixed(1)}%`
                              : "—"}
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-600">
                            {fmtFecha(c.fechaInicio)}
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-600">
                            {fmtFecha(c.fechaFin)}
                          </td>
                          <td className="text-right font-mono tabular-nums text-ink print:text-slate-900">
                            {c.cantidadAccesos}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Grilla 2: Completos sin mínimos */}
            <div className="mt-8">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="font-display text-sm font-semibold text-warning print:text-slate-900">
                  2. Cuestionarios completos que NO alcanzaron las ponderaciones mínimas
                </h3>
                <span className="badge-warning font-mono tabular-nums">
                  {reporte.completosSinMinimos.length}
                </span>
              </div>
              <div className="table-shell mt-2.5 overflow-x-auto print:overflow-visible print:rounded-none print:border-slate-300 print:bg-white">
                <table>
                  <thead>
                    <tr className="print:bg-slate-100 print:text-slate-800">
                      <th>Documento</th>
                      <th>Apellido y Nombre</th>
                      <th className="text-right">Puntaje</th>
                      <th className="text-right">% Logro</th>
                      <th>Fecha inicio</th>
                      <th>Fecha fin</th>
                      <th className="text-right">Accesos</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reporte.completosSinMinimos.length === 0 ? (
                      <tr>
                        <td
                          colSpan={7}
                          className="py-6 text-center text-muted print:text-slate-600"
                        >
                          Sin candidatos en esta categoría.
                        </td>
                      </tr>
                    ) : (
                      reporte.completosSinMinimos.map((c) => (
                        <tr key={c.idCuestionario} className="print:border-slate-200">
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-700">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="font-medium text-ink print:text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="text-right font-mono font-semibold tabular-nums text-ink print:text-slate-900">
                            {c.puntajeObtenido?.toFixed(2) ?? "—"}
                          </td>
                          <td className="text-right font-mono tabular-nums text-muted print:text-slate-700">
                            {c.porcentajeLogroPromedio != null
                              ? `${c.porcentajeLogroPromedio.toFixed(1)}%`
                              : "—"}
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-600">
                            {fmtFecha(c.fechaInicio)}
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-600">
                            {fmtFecha(c.fechaFin)}
                          </td>
                          <td className="text-right font-mono tabular-nums text-ink print:text-slate-900">
                            {c.cantidadAccesos}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Grilla 3: Otros estados */}
            <div className="mt-8">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="font-display text-sm font-semibold text-ink print:text-slate-900">
                  3. Resto de candidatos agrupados por estado del cuestionario
                </h3>
                <span className="badge-neutral font-mono tabular-nums">
                  {reporte.otrosEstados.length}
                </span>
              </div>
              <div className="table-shell mt-2.5 overflow-x-auto print:overflow-visible print:rounded-none print:border-slate-300 print:bg-white">
                <table>
                  <thead>
                    <tr className="print:bg-slate-100 print:text-slate-800">
                      <th>Documento</th>
                      <th>Apellido y Nombre</th>
                      <th>Estado</th>
                      <th>Fecha inicio</th>
                      <th>Último ingreso</th>
                      <th className="text-right">Accesos</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reporte.otrosEstados.length === 0 ? (
                      <tr>
                        <td
                          colSpan={6}
                          className="py-6 text-center text-muted print:text-slate-600"
                        >
                          Sin candidatos pendientes o incompletos.
                        </td>
                      </tr>
                    ) : (
                      reporte.otrosEstados.map((c) => (
                        <tr key={c.idCuestionario} className="print:border-slate-200">
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-700">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="font-medium text-ink print:text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td>
                            <span className={`${badgePorEstado(c.estado)} font-mono`}>
                              {c.estado}
                            </span>
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-600">
                            {fmtFecha(c.fechaInicio)}
                          </td>
                          <td className="font-mono text-xs tabular-nums text-muted print:text-slate-600">
                            {fmtFecha(c.fechaUltimoIngreso)}
                          </td>
                          <td className="text-right font-mono tabular-nums text-ink print:text-slate-900">
                            {c.cantidadAccesos}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </section>
        )}
      </div>
    </ConsultorShell>
  );
}
