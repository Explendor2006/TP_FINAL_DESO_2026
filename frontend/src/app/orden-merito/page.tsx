"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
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

export default function OrdenMeritoPage() {
  const router = useRouter();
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
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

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

  if (!hydrated || !session || session.rol !== "CONSULTOR") {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm text-slate-600">
        Verificando sesión...
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white print:hidden">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div>
            <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-semibold text-indigo-700">
              CU 28 — Emitir Orden de Mérito
            </span>
            <h1 className="mt-1 text-lg font-bold text-slate-900">
              Reporte de Orden de Mérito por Puesto
            </h1>
          </div>
          <Link
            href="/dashboard"
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            Volver al panel
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-6 px-6 py-8">
        {error && (
          <div className="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800 print:hidden">
            {error}
          </div>
        )}

        {/* Buscador de puestos */}
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm print:hidden">
          <h2 className="text-base font-semibold text-slate-900">
            1. Buscar y seleccionar puesto
          </h2>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              void handleBuscarPuestos(false);
            }}
            className="mt-4 grid gap-4 sm:grid-cols-4"
          >
            <div>
              <label className="block text-xs font-medium text-slate-700">Código</label>
              <input
                type="text"
                value={codigo}
                onChange={(e) => setCodigo(e.target.value)}
                placeholder="Ej. PUE-DEV"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-700">Nombre del puesto</label>
              <input
                type="text"
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                placeholder="Ej. DESARROLLADOR"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-700">Empresa</label>
              <input
                type="text"
                value={empresa}
                onChange={(e) => setEmpresa(e.target.value)}
                placeholder="Ej. TECHCORP"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div className="flex items-end">
              <button
                type="submit"
                disabled={buscando}
                className="w-full rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                {buscando ? "Buscando..." : "Buscar"}
              </button>
            </div>
          </form>

          <div className="mt-5 overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                  <th className="px-3 py-2">Sel.</th>
                  <th className="px-3 py-2">Código</th>
                  <th className="px-3 py-2">Nombre del Puesto</th>
                  <th className="px-3 py-2">Empresa</th>
                  <th className="px-3 py-2 text-right">Candidatos</th>
                  <th className="px-3 py-2 text-right">Ev. Completas</th>
                </tr>
              </thead>
              <tbody>
                {puestos.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="px-3 py-6 text-center text-slate-500">
                      Sin puestos para mostrar.
                    </td>
                  </tr>
                ) : (
                  puestos.map((p) => (
                    <tr
                      key={p.idPerfil}
                      onClick={() => setIdPerfilSel(p.idPerfil)}
                      className={`cursor-pointer border-b border-slate-100 hover:bg-slate-50 ${
                        idPerfilSel === p.idPerfil ? "bg-indigo-50/70" : ""
                      }`}
                    >
                      <td className="px-3 py-2">
                        <input
                          type="radio"
                          name="puestoSel"
                          checked={idPerfilSel === p.idPerfil}
                          onChange={() => setIdPerfilSel(p.idPerfil)}
                          className="h-4 w-4 accent-indigo-600"
                        />
                      </td>
                      <td className="px-3 py-2 font-mono text-xs">{p.codigo}</td>
                      <td className="px-3 py-2 font-medium text-slate-900">{p.nombre}</td>
                      <td className="px-3 py-2 text-slate-600">{p.nombreEmpresa}</td>
                      <td className="px-3 py-2 text-right font-semibold">{p.cantidadCandidatos}</td>
                      <td className="px-3 py-2 text-right font-semibold text-emerald-700">
                        {p.evaluacionesCompletas}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          <div className="mt-4 flex justify-end">
            <button
              type="button"
              disabled={cargandoEvals}
              onClick={() => void handleCargarEvaluaciones()}
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800 disabled:opacity-50"
            >
              {cargandoEvals ? "Cargando evaluaciones..." : "Emitir el orden de mérito →"}
            </button>
          </div>
        </section>

        {/* Selector de evaluaciones y criterio Strategy */}
        {evaluaciones.length > 0 && (
          <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm print:hidden">
            <h2 className="text-base font-semibold text-slate-900">
              2. Seleccionar evaluaciones y criterio de ordenamiento
            </h2>

            <div className="mt-4 flex flex-wrap items-center gap-6">
              <label className="flex cursor-pointer items-center gap-2 text-sm font-semibold text-indigo-800">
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
                  className="h-4 w-4 accent-indigo-600"
                />
                TODAS las evaluaciones ({evaluaciones.length})
              </label>

              <div className="flex items-center gap-2">
                <label className="text-xs font-semibold text-slate-700">
                  Criterio (Strategy):
                </label>
                <select
                  value={criterio}
                  onChange={(e) => setCriterio(e.target.value as CriterioOrdenMerito)}
                  className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm"
                >
                  <option value="PUNTAJE_TOTAL">Puntaje total obtenido (Estándar CU 28)</option>
                  <option value="PORCENTAJE_LOGRO">Porcentaje promedio de logro sobre mínimos</option>
                </select>
              </div>
            </div>

            <div className="mt-4 grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
              {evaluaciones.map((ev) => (
                <label
                  key={ev.idEvaluacion}
                  className={`flex cursor-pointer items-start gap-3 rounded-lg border p-3 text-sm ${
                    todasEvaluaciones || idsEvalSel.has(ev.idEvaluacion)
                      ? "border-indigo-300 bg-indigo-50/50"
                      : "border-slate-200"
                  }`}
                >
                  <input
                    type="checkbox"
                    checked={todasEvaluaciones || idsEvalSel.has(ev.idEvaluacion)}
                    onChange={() => toggleEvaluacion(ev.idEvaluacion)}
                    className="mt-1 h-4 w-4 accent-indigo-600"
                  />
                  <div>
                    <p className="font-mono text-xs font-bold text-slate-900">
                      {ev.nroEvaluacion}
                    </p>
                    <p className="text-xs text-slate-500">
                      {fmtFecha(ev.fechaCreacion)} · {ev.cantidadCandidatos} cand. ({ev.evaluacionesCompletas} comp.)
                    </p>
                  </div>
                </label>
              ))}
            </div>

            <div className="mt-5 flex justify-end">
              <button
                type="button"
                disabled={emitiendo}
                onClick={() => void handleEmitirReporte()}
                className="rounded-lg bg-emerald-600 px-5 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
              >
                {emitiendo ? "Generando reporte..." : "Generar Orden de Mérito"}
              </button>
            </div>
          </section>
        )}

        {/* Reporte emitido */}
        {reporte && (
          <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm print:border-0 print:p-0 print:shadow-none">
            <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-200 pb-4">
              <div>
                <h2 className="text-xl font-bold text-slate-900">
                  Orden de Mérito — {reporte.nombrePerfil}
                </h2>
                <p className="mt-1 text-sm text-slate-600">
                  Empresa: <strong>{reporte.nombreEmpresa}</strong> · Código:{" "}
                  <span className="font-mono">{reporte.codigoPerfil}</span>
                </p>
                <p className="mt-0.5 text-xs text-slate-500">
                  Evaluaciones incluidas: <strong>{reporte.evaluacionesIncluidas}</strong> · Fecha de emisión:{" "}
                  {fmtFecha(reporte.fechaEmision)} · Criterio: {reporte.descripcionCriterio}
                </p>
              </div>
              <button
                type="button"
                onClick={() => window.print()}
                className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800 print:hidden"
              >
                Imprimir reporte
              </button>
            </div>

            {/* Grilla 1: Orden de Mérito (Aprobados) */}
            <div className="mt-6">
              <h3 className="text-sm font-bold text-emerald-800">
                1. Orden de Mérito — Candidatos que alcanzaron todas las ponderaciones mínimas (
                {reporte.ordenDeMerito.length})
              </h3>
              <div className="mt-2 overflow-x-auto">
                <table className="w-full border-collapse text-left text-xs sm:text-sm">
                  <thead>
                    <tr className="border-b border-slate-200 bg-emerald-50 text-xs uppercase text-emerald-900">
                      <th className="px-3 py-2">#</th>
                      <th className="px-3 py-2">Documento</th>
                      <th className="px-3 py-2">Apellido y Nombre</th>
                      <th className="px-3 py-2 text-right">Puntaje</th>
                      <th className="px-3 py-2 text-right">% Logro</th>
                      <th className="px-3 py-2">Fecha Inicio</th>
                      <th className="px-3 py-2">Fecha Fin</th>
                      <th className="px-3 py-2 text-right">Accesos</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reporte.ordenDeMerito.length === 0 ? (
                      <tr>
                        <td colSpan={8} className="px-3 py-4 text-center text-slate-500">
                          Ningún candidato alcanzó todas las ponderaciones mínimas requeridas.
                        </td>
                      </tr>
                    ) : (
                      reporte.ordenDeMerito.map((c) => (
                        <tr key={c.idCuestionario} className="border-b border-slate-100">
                          <td className="px-3 py-2 font-bold text-emerald-700">{c.posicion}</td>
                          <td className="px-3 py-2 font-mono text-xs">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="px-3 py-2 font-medium text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="px-3 py-2 text-right font-bold text-slate-900">
                            {c.puntajeObtenido?.toFixed(2) ?? "—"}
                          </td>
                          <td className="px-3 py-2 text-right text-slate-700">
                            {c.porcentajeLogroPromedio != null
                              ? `${c.porcentajeLogroPromedio.toFixed(1)}%`
                              : "—"}
                          </td>
                          <td className="px-3 py-2 text-xs text-slate-600">
                            {fmtFecha(c.fechaInicio)}
                          </td>
                          <td className="px-3 py-2 text-xs text-slate-600">
                            {fmtFecha(c.fechaFin)}
                          </td>
                          <td className="px-3 py-2 text-right">{c.cantidadAccesos}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Grilla 2: Completos sin mínimos */}
            <div className="mt-8">
              <h3 className="text-sm font-bold text-amber-800">
                2. Cuestionarios completos que NO alcanzaron las ponderaciones mínimas (
                {reporte.completosSinMinimos.length})
              </h3>
              <div className="mt-2 overflow-x-auto">
                <table className="w-full border-collapse text-left text-xs sm:text-sm">
                  <thead>
                    <tr className="border-b border-slate-200 bg-amber-50 text-xs uppercase text-amber-900">
                      <th className="px-3 py-2">Documento</th>
                      <th className="px-3 py-2">Apellido y Nombre</th>
                      <th className="px-3 py-2 text-right">Puntaje</th>
                      <th className="px-3 py-2 text-right">% Logro</th>
                      <th className="px-3 py-2">Fecha Inicio</th>
                      <th className="px-3 py-2">Fecha Fin</th>
                      <th className="px-3 py-2 text-right">Accesos</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reporte.completosSinMinimos.length === 0 ? (
                      <tr>
                        <td colSpan={7} className="px-3 py-4 text-center text-slate-500">
                          Sin candidatos en esta categoría.
                        </td>
                      </tr>
                    ) : (
                      reporte.completosSinMinimos.map((c) => (
                        <tr key={c.idCuestionario} className="border-b border-slate-100">
                          <td className="px-3 py-2 font-mono text-xs">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="px-3 py-2 font-medium text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="px-3 py-2 text-right font-semibold">
                            {c.puntajeObtenido?.toFixed(2) ?? "—"}
                          </td>
                          <td className="px-3 py-2 text-right text-slate-700">
                            {c.porcentajeLogroPromedio != null
                              ? `${c.porcentajeLogroPromedio.toFixed(1)}%`
                              : "—"}
                          </td>
                          <td className="px-3 py-2 text-xs text-slate-600">
                            {fmtFecha(c.fechaInicio)}
                          </td>
                          <td className="px-3 py-2 text-xs text-slate-600">
                            {fmtFecha(c.fechaFin)}
                          </td>
                          <td className="px-3 py-2 text-right">{c.cantidadAccesos}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Grilla 3: Otros estados */}
            <div className="mt-8">
              <h3 className="text-sm font-bold text-slate-700">
                3. Resto de candidatos agrupados por estado del cuestionario (
                {reporte.otrosEstados.length})
              </h3>
              <div className="mt-2 overflow-x-auto">
                <table className="w-full border-collapse text-left text-xs sm:text-sm">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-100 text-xs uppercase text-slate-700">
                      <th className="px-3 py-2">Documento</th>
                      <th className="px-3 py-2">Apellido y Nombre</th>
                      <th className="px-3 py-2">Estado</th>
                      <th className="px-3 py-2">Fecha Inicio</th>
                      <th className="px-3 py-2">Último Ingreso</th>
                      <th className="px-3 py-2 text-right">Accesos</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reporte.otrosEstados.length === 0 ? (
                      <tr>
                        <td colSpan={6} className="px-3 py-4 text-center text-slate-500">
                          Sin candidatos pendientes o incompletos.
                        </td>
                      </tr>
                    ) : (
                      reporte.otrosEstados.map((c) => (
                        <tr key={c.idCuestionario} className="border-b border-slate-100">
                          <td className="px-3 py-2 font-mono text-xs">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="px-3 py-2 font-medium text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="px-3 py-2">
                            <span className="rounded bg-slate-200 px-2 py-0.5 text-xs font-semibold text-slate-800">
                              {c.estado}
                            </span>
                          </td>
                          <td className="px-3 py-2 text-xs text-slate-600">
                            {fmtFecha(c.fechaInicio)}
                          </td>
                          <td className="px-3 py-2 text-xs text-slate-600">
                            {fmtFecha(c.fechaUltimoIngreso)}
                          </td>
                          <td className="px-3 py-2 text-right">{c.cantidadAccesos}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </section>
        )}
      </main>
    </div>
  );
}
