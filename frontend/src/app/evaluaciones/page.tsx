"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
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

export default function EvaluacionesPage() {
  const router = useRouter();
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
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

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
            <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-semibold text-indigo-700">
              CU 25 — Evaluar Candidatos
            </span>
            <h1 className="mt-1 text-lg font-bold text-slate-900">
              Evaluación de Candidatos y Generación de Claves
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

      <main className="mx-auto max-w-6xl px-6 py-8">
        {/* Indicador de pasos */}
        <ol className="mb-6 grid gap-3 sm:grid-cols-3">
          {[
            { num: 1, label: "1. Seleccionar Candidatos" },
            { num: 2, label: "2. Elegir Puesto y Validar" },
            { num: 3, label: "3. Claves y Exportación Excel" },
          ].map((item) => {
            const activo = paso === item.num;
            const completado = paso > item.num || (item.num === 3 && evaluacionCreada !== null);
            return (
              <li
                key={item.num}
                className={`rounded-xl border px-4 py-3 text-sm font-semibold ${
                  activo
                    ? "border-indigo-600 bg-indigo-50 text-indigo-800"
                    : completado
                    ? "border-emerald-300 bg-emerald-50 text-emerald-800"
                    : "border-slate-200 bg-white text-slate-500"
                }`}
              >
                {item.label}
              </li>
            );
          })}
        </ol>

        {error && (
          <div className="mb-5 rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800">
            <p className="font-semibold">Atención</p>
            <p className="mt-1">{error}</p>
            {bloqueados.length > 0 && (
              <ul className="mt-2 list-disc pl-5 text-xs">
                {bloqueados.map((b) => (
                  <li key={b.idCandidato}>
                    {b.apellido}, {b.nombre} ({b.tipoDocumento} {b.nroDocumento}) — Estado actual:{" "}
                    <strong>{b.estadoCuestionario}</strong>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}

        {info && (
          <div className="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-800">
            {info}
          </div>
        )}

        {/* PASO 1 */}
        {paso === 1 && (
          <div className="space-y-6">
            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
              <h2 className="text-base font-semibold text-slate-900">
                Búsqueda de candidatos activos
              </h2>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  void handleBuscarCandidatos(false);
                }}
                className="mt-4 grid gap-4 sm:grid-cols-4"
              >
                <div>
                  <label className="block text-xs font-medium text-slate-700">Apellido</label>
                  <input
                    type="text"
                    value={filtroApellido}
                    onChange={(e) => setFiltroApellido(e.target.value)}
                    placeholder="Ej. PEREZ"
                    className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700">Nombre</label>
                  <input
                    type="text"
                    value={filtroNombre}
                    onChange={(e) => setFiltroNombre(e.target.value)}
                    placeholder="Ej. LUCAS"
                    className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700">Nro. Candidato</label>
                  <input
                    type="text"
                    value={filtroNro}
                    onChange={(e) => setFiltroNro(e.target.value)}
                    placeholder="Ej. 1003"
                    className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
                  />
                </div>
                <div className="flex items-end gap-2">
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
                      <th className="px-3 py-2">Nro.</th>
                      <th className="px-3 py-2">Apellido y Nombre</th>
                      <th className="px-3 py-2">Documento</th>
                      <th className="px-3 py-2">Email</th>
                    </tr>
                  </thead>
                  <tbody>
                    {resultadosBusqueda.length === 0 ? (
                      <tr>
                        <td colSpan={5} className="px-3 py-6 text-center text-slate-500">
                          No hay candidatos para mostrar.
                        </td>
                      </tr>
                    ) : (
                      resultadosBusqueda.map((c) => {
                        const yaAgregado = candidatosAEvaluar.some((a) => a.id === c.id);
                        return (
                          <tr
                            key={c.id}
                            className="border-b border-slate-100 hover:bg-slate-50"
                          >
                            <td className="px-3 py-2">
                              <input
                                type="checkbox"
                                disabled={yaAgregado}
                                checked={marcadosBusqueda.has(c.id)}
                                onChange={() => toggleMarcaBusqueda(c.id)}
                                className="h-4 w-4 accent-indigo-600"
                              />
                            </td>
                            <td className="px-3 py-2 font-mono text-xs">{c.nroCandidato}</td>
                            <td className="px-3 py-2 font-medium text-slate-900">
                              {c.apellido}, {c.nombre}
                              {yaAgregado && (
                                <span className="ml-2 rounded bg-emerald-50 px-1.5 py-0.5 text-xs text-emerald-700">
                                  Agregado
                                </span>
                              )}
                            </td>
                            <td className="px-3 py-2 text-slate-600">
                              {c.tipoDocumento} {c.nroDocumento}
                            </td>
                            <td className="px-3 py-2 text-slate-600">{c.email}</td>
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
                  onClick={handleAgregarSeleccionados}
                  className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800"
                >
                  Agregar seleccionados ↓
                </button>
              </div>
            </section>

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
              <div className="flex items-center justify-between">
                <h2 className="text-base font-semibold text-slate-900">
                  Candidatos a evaluar ({candidatosAEvaluar.length})
                </h2>
                <button
                  type="button"
                  onClick={handleQuitarSeleccionados}
                  disabled={candidatosAEvaluar.length === 0}
                  className="rounded-lg border border-rose-300 px-3 py-1.5 text-xs font-semibold text-rose-700 hover:bg-rose-50 disabled:opacity-40"
                >
                  Quitar seleccionados
                </button>
              </div>

              <div className="mt-4 overflow-x-auto">
                <table className="w-full border-collapse text-left text-sm">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                      <th className="px-3 py-2">Sel.</th>
                      <th className="px-3 py-2">Nro.</th>
                      <th className="px-3 py-2">Apellido y Nombre</th>
                      <th className="px-3 py-2">Documento</th>
                    </tr>
                  </thead>
                  <tbody>
                    {candidatosAEvaluar.length === 0 ? (
                      <tr>
                        <td colSpan={4} className="px-3 py-6 text-center text-slate-500">
                          Agregue uno o más candidatos desde la búsqueda superior.
                        </td>
                      </tr>
                    ) : (
                      candidatosAEvaluar.map((c) => (
                        <tr key={c.id} className="border-b border-slate-100">
                          <td className="px-3 py-2">
                            <input
                              type="checkbox"
                              checked={marcadosAEvaluar.has(c.id)}
                              onChange={() => toggleMarcaAEvaluar(c.id)}
                              className="h-4 w-4 accent-rose-600"
                            />
                          </td>
                          <td className="px-3 py-2 font-mono text-xs">{c.nroCandidato}</td>
                          <td className="px-3 py-2 font-medium text-slate-900">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="px-3 py-2 text-slate-600">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>

              <div className="mt-5 flex justify-end gap-3">
                <Link
                  href="/dashboard"
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
                >
                  Cancelar
                </Link>
                <button
                  type="button"
                  disabled={procesando}
                  onClick={() => void handleAvanzarPaso2()}
                  className="rounded-lg bg-indigo-600 px-5 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
                >
                  {procesando ? "Validando candidatos..." : "Siguiente →"}
                </button>
              </div>
            </section>
          </div>
        )}

        {/* PASO 2 */}
        {paso === 2 && (
          <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
            <h2 className="text-base font-semibold text-slate-900">
              Selección de función o puesto
            </h2>
            <p className="mt-1 text-sm text-slate-600">
              El sistema verificará que cada competencia requerida posea al menos un factor activo con 2 o más preguntas activas.
            </p>

            <div className="mt-4 max-w-xl">
              <label className="block text-xs font-medium text-slate-700">
                Puesto / Función activa *
              </label>
              <select
                value={idPerfilSeleccionado}
                disabled={cargandoPuestos || validandoComp}
                onChange={(e) => void handleSeleccionarPuesto(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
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
              <p className="mt-4 text-sm text-slate-500">Validando competencias del puesto...</p>
            )}

            {validacionComp && (
              <div className="mt-6">
                <div
                  className={`rounded-lg border p-3 text-sm ${
                    validacionComp.evaluable
                      ? "border-emerald-200 bg-emerald-50 text-emerald-800"
                      : "border-rose-200 bg-rose-50 text-rose-800"
                  }`}
                >
                  {validacionComp.mensaje}
                </div>

                <h3 className="mt-5 text-sm font-semibold text-slate-800">
                  Competencias requeridas del puesto ({validacionComp.nombreEmpresa})
                </h3>
                <div className="mt-2 overflow-x-auto">
                  <table className="w-full border-collapse text-left text-sm">
                    <thead>
                      <tr className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                        <th className="px-3 py-2">Código</th>
                        <th className="px-3 py-2">Competencia</th>
                        <th className="px-3 py-2">Ponderación mínima</th>
                        <th className="px-3 py-2">Estado</th>
                      </tr>
                    </thead>
                    <tbody>
                      {validacionComp.competenciasRequeridas.map((comp) => {
                        const noEval = validacionComp.competenciasNoEvaluables.includes(
                          comp.nombreCompetencia
                        );
                        return (
                          <tr key={comp.id} className="border-b border-slate-100">
                            <td className="px-3 py-2 font-mono text-xs">{comp.codigoCompetencia}</td>
                            <td className="px-3 py-2 font-medium text-slate-900">
                              {comp.nombreCompetencia}
                            </td>
                            <td className="px-3 py-2 font-semibold">{comp.puntajeMinimo}</td>
                            <td className="px-3 py-2">
                              {noEval ? (
                                <span className="rounded bg-rose-100 px-2 py-0.5 text-xs font-semibold text-rose-800">
                                  No evaluable
                                </span>
                              ) : (
                                <span className="rounded bg-emerald-100 px-2 py-0.5 text-xs font-semibold text-emerald-800">
                                  Evaluable
                                </span>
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

            <div className="mt-6 flex justify-between">
              <button
                type="button"
                onClick={() => {
                  setError(null);
                  setPaso(1);
                }}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
              >
                ← Volver a candidatos
              </button>
              <button
                type="button"
                disabled={!validacionComp || !validacionComp.evaluable}
                onClick={handleAvanzarPaso3}
                className="rounded-lg bg-indigo-600 px-5 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                Siguiente →
              </button>
            </div>
          </section>
        )}

        {/* PASO 3 */}
        {paso === 3 && (
          <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
            {!evaluacionCreada ? (
              <>
                <h2 className="text-base font-semibold text-slate-900">
                  Confirmar generación de evaluación y claves
                </h2>
                <p className="mt-1 text-sm text-slate-600">
                  Puesto: <strong>{validacionComp?.nombrePerfil}</strong> ({validacionComp?.nombreEmpresa}) ·{" "}
                  {candidatosAEvaluar.length} candidato(s) seleccionado(s).
                </p>

                <div className="mt-4 overflow-x-auto">
                  <table className="w-full border-collapse text-left text-sm">
                    <thead>
                      <tr className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                        <th className="px-3 py-2">Apellido</th>
                        <th className="px-3 py-2">Nombre</th>
                        <th className="px-3 py-2">Tipo Doc.</th>
                        <th className="px-3 py-2">Nro. Documento</th>
                      </tr>
                    </thead>
                    <tbody>
                      {candidatosAEvaluar.map((c) => (
                        <tr key={c.id} className="border-b border-slate-100">
                          <td className="px-3 py-2 font-medium">{c.apellido}</td>
                          <td className="px-3 py-2">{c.nombre}</td>
                          <td className="px-3 py-2">{c.tipoDocumento}</td>
                          <td className="px-3 py-2 font-mono text-xs">{c.nroDocumento}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <div className="mt-6 flex justify-between">
                  <button
                    type="button"
                    onClick={() => setPaso(2)}
                    className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
                  >
                    ← Volver
                  </button>
                  <div className="flex gap-3">
                    <Link
                      href="/dashboard"
                      className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
                    >
                      Cancelar
                    </Link>
                    <button
                      type="button"
                      disabled={procesando}
                      onClick={() => void handleFinalizarEvaluacion()}
                      className="rounded-lg bg-emerald-600 px-5 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
                    >
                      {procesando ? "Generando claves..." : "Finalizar y generar claves"}
                    </button>
                  </div>
                </div>
              </>
            ) : (
              <>
                <div className="flex flex-wrap items-start justify-between gap-4">
                  <div>
                    <span className="rounded bg-emerald-100 px-2.5 py-1 text-xs font-semibold text-emerald-800">
                      Evaluación creada: {evaluacionCreada.nroEvaluacion}
                    </span>
                    <h2 className="mt-2 text-lg font-bold text-slate-900">
                      Listado de Candidatos y Claves de Ingreso
                    </h2>
                    <p className="text-sm text-slate-600">
                      {evaluacionCreada.nombrePerfil} — {evaluacionCreada.nombreEmpresa}
                    </p>
                  </div>
                  <button
                    type="button"
                    disabled={exportando}
                    onClick={() => void handleExportarExcel()}
                    className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
                  >
                    {exportando ? "Exportando..." : "Exportar a Excel (.xls)"}
                  </button>
                </div>

                <p className="mt-2 text-xs text-slate-500">
                  Archivo sugerido: <span className="font-mono">{evaluacionCreada.nombreArchivoSugerido}</span>
                </p>

                <div className="mt-4 overflow-x-auto">
                  <table className="w-full border-collapse text-left text-sm">
                    <thead>
                      <tr className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                        <th className="px-3 py-2">Apellido</th>
                        <th className="px-3 py-2">Nombre</th>
                        <th className="px-3 py-2">Tipo Doc.</th>
                        <th className="px-3 py-2">Nro. Documento</th>
                        <th className="px-3 py-2">Clave de Ingreso</th>
                        <th className="px-3 py-2">Estado</th>
                      </tr>
                    </thead>
                    <tbody>
                      {evaluacionCreada.candidatos.map((c) => (
                        <tr key={c.idCuestionario} className="border-b border-slate-100">
                          <td className="px-3 py-2 font-medium text-slate-900">{c.apellido}</td>
                          <td className="px-3 py-2">{c.nombre}</td>
                          <td className="px-3 py-2">{c.tipoDocumento}</td>
                          <td className="px-3 py-2 font-mono text-xs">{c.nroDocumento}</td>
                          <td className="px-3 py-2">
                            <span className="rounded bg-indigo-50 px-2.5 py-1 font-mono text-sm font-bold tracking-wider text-indigo-800">
                              {c.claveIngreso}
                            </span>
                          </td>
                          <td className="px-3 py-2">
                            <span className="rounded bg-emerald-50 px-2 py-0.5 text-xs font-semibold text-emerald-700">
                              {c.estado}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <div className="mt-6 flex justify-end gap-3">
                  <button
                    type="button"
                    onClick={handleNuevaEvaluacion}
                    className="rounded-lg border border-indigo-300 px-4 py-2 text-sm font-semibold text-indigo-700 hover:bg-indigo-50"
                  >
                    Nueva evaluación
                  </button>
                  <Link
                    href="/dashboard"
                    className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800"
                  >
                    Volver al panel
                  </Link>
                </div>
              </>
            )}
          </section>
        )}
      </main>
    </div>
  );
}
