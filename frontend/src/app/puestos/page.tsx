"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ApiError } from "@/lib/api";
import {
  crearPuesto,
  listarCompetencias,
  listarEmpresas,
  listarPuestos,
  type CompetenciaDTO,
  type EmpresaDTO,
  type PuestoDTO,
} from "@/lib/puestosApi";
import { useAuth } from "@/context/AuthContext";

interface CompetenciaFila {
  idCompetencia: string;
  puntajeMinimo: string;
}

export default function PuestosPage() {
  const router = useRouter();
  const { session, hydrated } = useAuth();

  const [empresas, setEmpresas] = useState<EmpresaDTO[]>([]);
  const [competenciasDisponibles, setCompetenciasDisponibles] = useState<CompetenciaDTO[]>([]);
  const [puestos, setPuestos] = useState<PuestoDTO[]>([]);

  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [idEmpresa, setIdEmpresa] = useState("");
  const [filas, setFilas] = useState<CompetenciaFila[]>([
    { idCompetencia: "", puntajeMinimo: "" },
  ]);

  const [errores, setErrores] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [cargandoCatalogos, setCargandoCatalogos] = useState(true);
  const [puestoCreado, setPuestoCreado] = useState<string | null>(null);

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

  const cargarDatos = async () => {
    setCargandoCatalogos(true);
    try {
      const [emps, comps, psts] = await Promise.all([
        listarEmpresas(),
        listarCompetencias(),
        listarPuestos(),
      ]);
      setEmpresas(emps);
      setCompetenciasDisponibles(comps);
      setPuestos(psts);
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : "No se pudieron cargar empresas, competencias y puestos";
      setErrores([msg]);
    } finally {
      setCargandoCatalogos(false);
    }
  };

  useEffect(() => {
    if (hydrated && session?.rol === "CONSULTOR") {
      void cargarDatos();
    }
  }, [hydrated, session]);

  const limpiarFormulario = () => {
    setCodigo("");
    setNombre("");
    setDescripcion("");
    setIdEmpresa("");
    setFilas([{ idCompetencia: "", puntajeMinimo: "" }]);
    setErrores([]);
  };

  const agregarFila = () => {
    setFilas((prev) => [...prev, { idCompetencia: "", puntajeMinimo: "" }]);
  };

  const quitarFila = (idx: number) => {
    setFilas((prev) => (prev.length > 1 ? prev.filter((_, i) => i !== idx) : prev));
  };

  const actualizarFila = (idx: number, campo: keyof CompetenciaFila, valor: string) => {
    setFilas((prev) =>
      prev.map((fila, i) => (i === idx ? { ...fila, [campo]: valor } : fila))
    );
  };

  const validarFormulario = (): string[] => {
    const lista: string[] = [];
    if (!codigo.trim()) lista.push("Falta completar el campo Código.");
    if (!nombre.trim()) lista.push("Falta completar el campo Nombre del Puesto.");
    if (!descripcion.trim()) lista.push("Falta completar el campo Descripción.");
    if (!idEmpresa) lista.push("Debe seleccionar una Empresa.");

    const usadas = new Set<string>();
    filas.forEach((f, idx) => {
      if (!f.idCompetencia) {
        lista.push(`Fila ${idx + 1}: debe seleccionar una Competencia.`);
      } else if (usadas.has(f.idCompetencia)) {
        lista.push(`Fila ${idx + 1}: cada competencia puede existir una sola vez por puesto.`);
      } else {
        usadas.add(f.idCompetencia);
      }

      if (f.puntajeMinimo === "") {
        lista.push(`Fila ${idx + 1}: falta ingresar la ponderación deseada.`);
      } else {
        const val = Number(f.puntajeMinimo);
        if (Number.isNaN(val) || val < 0 || val > 10) {
          lista.push(`Fila ${idx + 1}: la ponderación debe ser un valor entre 0 y 10.`);
        }
      }
    });
    return lista;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const erroresLocales = validarFormulario();
    if (erroresLocales.length > 0) {
      setErrores(erroresLocales);
      return;
    }

    setErrores([]);
    setLoading(true);
    try {
      const creado = await crearPuesto({
        codigo: codigo.trim().toUpperCase(),
        nombre: nombre.trim().toUpperCase(),
        descripcion: descripcion.trim().toUpperCase(),
        idEmpresa: Number(idEmpresa),
        competencias: filas.map((f) => ({
          idCompetencia: Number(f.idCompetencia),
          puntajeMinimo: Number(f.puntajeMinimo),
        })),
      });
      setPuestoCreado(creado.nombre);
      await cargarDatos();
    } catch (err) {
      if (err instanceof ApiError) {
        setErrores(err.details.length > 0 ? [err.message, ...err.details] : [err.message]);
      } else {
        setErrores(["Error inesperado al guardar el puesto"]);
      }
    } finally {
      setLoading(false);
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
            <span className="text-xs font-semibold uppercase tracking-wider text-indigo-600">
              CU 09 — Gestión de Puestos
            </span>
            <h1 className="text-lg font-bold text-slate-900">Dar de Alta Puesto o Función</h1>
          </div>
          <Link
            href="/dashboard"
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            Volver al Menú
          </Link>
        </div>
      </header>

      <main className="mx-auto grid max-w-6xl gap-8 px-6 py-8 lg:grid-cols-5">
        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm lg:col-span-3">
          <h2 className="text-base font-semibold text-slate-900">Datos del nuevo puesto</h2>
          <p className="mt-1 text-xs text-slate-500">
            Todos los campos literales se registran en mayúsculas. Ponderaciones permitidas: 0 a 10.
          </p>

          {errores.length > 0 && (
            <div
              role="alert"
              className="mt-4 rounded-lg border border-red-200 bg-red-50 p-3.5 text-sm text-red-800"
            >
              <p className="font-semibold">Revise los siguientes errores:</p>
              <ul className="mt-1 list-disc space-y-0.5 pl-5">
                {errores.map((err, i) => (
                  <li key={i}>{err}</li>
                ))}
              </ul>
            </div>
          )}

          {puestoCreado && (
            <div className="mt-4 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-900">
              <p className="font-semibold">
                El puesto {puestoCreado} se ha creado correctamente. ¿Desea cargar otro?
              </p>
              <div className="mt-3 flex gap-3">
                <button
                  type="button"
                  onClick={() => {
                    setPuestoCreado(null);
                    limpiarFormulario();
                  }}
                  className="rounded-lg bg-emerald-600 px-4 py-1.5 text-xs font-semibold text-white hover:bg-emerald-700"
                >
                  SI
                </button>
                <button
                  type="button"
                  onClick={() => router.push("/dashboard")}
                  className="rounded-lg border border-emerald-300 bg-white px-4 py-1.5 text-xs font-semibold text-emerald-800 hover:bg-emerald-100"
                >
                  NO
                </button>
              </div>
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-5 space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label htmlFor="codigo" className="block text-sm font-medium text-slate-700">
                  Código
                </label>
                <input
                  id="codigo"
                  type="text"
                  maxLength={50}
                  value={codigo}
                  onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                  placeholder="EJ: PUE-QA-SR"
                  className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm uppercase focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
                />
              </div>

              <div>
                <label htmlFor="empresa" className="block text-sm font-medium text-slate-700">
                  Empresa
                </label>
                <select
                  id="empresa"
                  value={idEmpresa}
                  onChange={(e) => setIdEmpresa(e.target.value)}
                  disabled={cargandoCatalogos}
                  className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
                >
                  <option value="">Seleccione una empresa...</option>
                  {empresas.map((emp) => (
                    <option key={emp.id} value={emp.id}>
                      {emp.nombre}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div>
              <label htmlFor="nombre" className="block text-sm font-medium text-slate-700">
                Nombre del Puesto
              </label>
              <input
                id="nombre"
                type="text"
                maxLength={150}
                value={nombre}
                onChange={(e) => setNombre(e.target.value.toUpperCase())}
                placeholder="EJ: ANALISTA QA AUTOMATION"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm uppercase focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              />
            </div>

            <div>
              <label htmlFor="descripcion" className="block text-sm font-medium text-slate-700">
                Descripción
              </label>
              <textarea
                id="descripcion"
                rows={3}
                value={descripcion}
                onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                placeholder="RESPONSABILIDADES Y REQUISITOS GENERALES DEL PUESTO"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm uppercase focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              />
            </div>

            <div>
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-slate-700">
                  Características del Puesto (Competencias y Ponderación)
                </span>
                <button
                  type="button"
                  onClick={agregarFila}
                  className="rounded-lg border border-indigo-200 bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700 hover:bg-indigo-100"
                >
                  + Agregar competencia
                </button>
              </div>

              <div className="mt-2 space-y-2">
                {filas.map((fila, idx) => (
                  <div key={idx} className="flex flex-wrap items-center gap-2 sm:flex-nowrap">
                    <select
                      aria-label={`Competencia fila ${idx + 1}`}
                      value={fila.idCompetencia}
                      onChange={(e) => actualizarFila(idx, "idCompetencia", e.target.value)}
                      className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm sm:flex-1"
                    >
                      <option value="">Seleccione competencia...</option>
                      {competenciasDisponibles.map((comp) => (
                        <option key={comp.id} value={comp.id}>
                          {comp.nombre} ({comp.tipo})
                        </option>
                      ))}
                    </select>

                    <input
                      aria-label={`Ponderación fila ${idx + 1}`}
                      type="number"
                      step="0.5"
                      min={0}
                      max={10}
                      value={fila.puntajeMinimo}
                      onChange={(e) => actualizarFila(idx, "puntajeMinimo", e.target.value)}
                      placeholder="0 a 10"
                      className="w-28 rounded-lg border border-slate-300 px-3 py-2 text-sm"
                    />

                    <button
                      type="button"
                      onClick={() => quitarFila(idx)}
                      disabled={filas.length === 1}
                      className="rounded-lg border border-slate-300 px-2.5 py-2 text-xs text-slate-600 hover:bg-slate-100 disabled:opacity-40"
                    >
                      Quitar
                    </button>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => router.push("/dashboard")}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={loading}
                className="rounded-lg bg-indigo-600 px-5 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
              >
                {loading ? "Guardando..." : "Aceptar"}
              </button>
            </div>
          </form>
        </section>

        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm lg:col-span-2">
          <h2 className="text-base font-semibold text-slate-900">
            Puestos Activos ({puestos.length})
          </h2>
          <div className="mt-4 space-y-3">
            {puestos.length === 0 ? (
              <p className="text-sm text-slate-500">No hay puestos registrados aún.</p>
            ) : (
              puestos.map((p) => (
                <div key={p.id} className="rounded-xl border border-slate-200 p-3.5 text-sm">
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-semibold text-slate-900">{p.nombre}</span>
                    <span className="rounded bg-slate-100 px-2 py-0.5 text-xs font-mono text-slate-700">
                      {p.codigo}
                    </span>
                  </div>
                  <p className="mt-0.5 text-xs text-indigo-700">{p.nombreEmpresa}</p>
                  <ul className="mt-2 space-y-1 text-xs text-slate-600">
                    {p.competencias.map((c) => (
                      <li key={c.idCompetencia} className="flex justify-between">
                        <span>{c.nombreCompetencia}</span>
                        <span className="font-semibold">Mín: {c.puntajeMinimo}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              ))
            )}
          </div>
        </section>
      </main>
    </div>
  );
}
