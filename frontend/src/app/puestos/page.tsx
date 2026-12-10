"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ConsultorShell } from "@/components/ConsultorShell";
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

  return (
    <ConsultorShell
      title="Gestionar Puestos"
      description="Alta de puestos o funciones, empresa asociada y ponderaciones mínimas por competencia."
      maxWidth="6xl"
      actions={
        <Link href="/dashboard" className="btn-secondary">
          Volver al panel
        </Link>
      }
    >
      <div className="grid gap-6 lg:grid-cols-12">
        <section
          className="panel p-5 sm:p-6 lg:col-span-7"
          aria-labelledby="sec-nuevo-puesto"
        >
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <h2 id="sec-nuevo-puesto" className="font-display text-base font-semibold text-ink">
                Dar de alta puesto o función
              </h2>
              <p className="mt-1 text-sm text-muted">
                Todos los campos literales se registran en mayúsculas. Ponderaciones permitidas:{" "}
                <span className="font-mono tabular-nums text-ink">0</span> a{" "}
                <span className="font-mono tabular-nums text-ink">10</span>.
              </p>
            </div>
            <span className="badge-accent font-mono tabular-nums">CU 09</span>
          </div>

          {errores.length > 0 && (
            <div role="alert" className="alert-error mt-4">
              <p className="font-medium text-ink">Revise los siguientes errores:</p>
              <ul className="mt-1.5 list-disc space-y-0.5 pl-5">
                {errores.map((err, i) => (
                  <li key={i}>{err}</li>
                ))}
              </ul>
            </div>
          )}

          {puestoCreado && (
            <div className="alert-success mt-4" role="status">
              <p className="font-medium text-ink">
                El puesto <span className="font-mono">{puestoCreado}</span> se ha creado
                correctamente. ¿Desea cargar otro?
              </p>
              <div className="mt-3 flex flex-wrap gap-2.5">
                <button
                  type="button"
                  onClick={() => {
                    setPuestoCreado(null);
                    limpiarFormulario();
                  }}
                  className="btn-primary px-4 py-1.5 text-xs"
                >
                  SI
                </button>
                <button
                  type="button"
                  onClick={() => router.push("/dashboard")}
                  className="btn-secondary px-4 py-1.5 text-xs"
                >
                  NO
                </button>
              </div>
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-5 space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label htmlFor="codigo" className="label-field">
                  Código
                </label>
                <input
                  id="codigo"
                  type="text"
                  maxLength={50}
                  value={codigo}
                  onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                  placeholder="EJ: PUE-QA-SR"
                  className="input-field font-mono uppercase tabular-nums"
                />
              </div>

              <div>
                <label htmlFor="empresa" className="label-field">
                  Empresa
                </label>
                <select
                  id="empresa"
                  value={idEmpresa}
                  onChange={(e) => setIdEmpresa(e.target.value)}
                  disabled={cargandoCatalogos}
                  className="input-field"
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
              <label htmlFor="nombre" className="label-field">
                Nombre del Puesto
              </label>
              <input
                id="nombre"
                type="text"
                maxLength={150}
                value={nombre}
                onChange={(e) => setNombre(e.target.value.toUpperCase())}
                placeholder="EJ: ANALISTA QA AUTOMATION"
                className="input-field uppercase"
              />
            </div>

            <div>
              <label htmlFor="descripcion" className="label-field">
                Descripción
              </label>
              <textarea
                id="descripcion"
                rows={3}
                value={descripcion}
                onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                placeholder="RESPONSABILIDADES Y REQUISITOS GENERALES DEL PUESTO"
                className="input-field uppercase"
              />
            </div>

            <div className="pt-1">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="text-sm font-medium text-ink">
                  Características del Puesto (Competencias y Ponderación)
                </span>
                <button
                  type="button"
                  onClick={agregarFila}
                  className="btn-secondary px-3 py-1.5 text-xs"
                >
                  + Agregar competencia
                </button>
              </div>

              <div className="mt-2.5 space-y-2 rounded-md border border-border bg-elevated p-3">
                {filas.map((fila, idx) => (
                  <div key={idx} className="flex flex-wrap items-center gap-2 sm:flex-nowrap">
                    <span className="hidden w-5 shrink-0 text-right font-mono text-xs tabular-nums text-muted sm:inline-block">
                      {idx + 1}.
                    </span>
                    <select
                      aria-label={`Competencia fila ${idx + 1}`}
                      value={fila.idCompetencia}
                      onChange={(e) => actualizarFila(idx, "idCompetencia", e.target.value)}
                      className="input-field w-full sm:flex-1"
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
                      className="input-field w-28 font-mono tabular-nums"
                    />

                    <button
                      type="button"
                      onClick={() => quitarFila(idx)}
                      disabled={filas.length === 1}
                      className="btn-danger-outline shrink-0 px-2.5 py-2 text-xs"
                    >
                      Quitar
                    </button>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex justify-end gap-3 border-t border-border pt-4">
              <button
                type="button"
                onClick={() => router.push("/dashboard")}
                className="btn-secondary"
              >
                Cancelar
              </button>
              <button type="submit" disabled={loading} className="btn-primary px-5">
                {loading ? "Guardando..." : "Guardar puesto"}
              </button>
            </div>
          </form>
        </section>

        <section className="lg:col-span-5" aria-labelledby="sec-puestos-activos">
          <div className="mb-3 flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <h2
                id="sec-puestos-activos"
                className="font-display text-base font-semibold text-ink"
              >
                Puestos activos
              </h2>
              <span className="badge-neutral font-mono tabular-nums">{puestos.length}</span>
            </div>
            <span className="font-mono text-xs text-muted">Catálogo</span>
          </div>

          <div className="panel divide-y divide-border">
            {cargandoCatalogos && puestos.length === 0 ? (
              <div className="p-5 text-sm text-muted">Cargando catálogo de puestos...</div>
            ) : puestos.length === 0 ? (
              <div className="p-5 text-sm text-muted">
                No hay puestos registrados aún. Completá el formulario para dar de alta el primero.
              </div>
            ) : (
              puestos.map((p) => (
                <div
                  key={p.id}
                  className="p-4 transition-colors hover:bg-elevated/85 sm:px-5"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div className="min-w-0">
                      <h3 className="font-display text-sm font-semibold text-ink">{p.nombre}</h3>
                      <p className="mt-0.5 text-xs font-medium text-accent">{p.nombreEmpresa}</p>
                    </div>
                    <span className="badge-neutral shrink-0 font-mono tabular-nums">
                      {p.codigo}
                    </span>
                  </div>

                  {p.competencias.length > 0 && (
                    <ul className="mt-3 divide-y divide-border rounded-md border border-border bg-elevated px-3 py-1">
                      {p.competencias.map((c) => (
                        <li
                          key={c.idCompetencia}
                          className="flex items-center justify-between gap-2 py-1.5 text-xs"
                        >
                          <span className="truncate text-muted">{c.nombreCompetencia}</span>
                          <span className="shrink-0 font-mono tabular-nums text-ink">
                            Mín: {c.puntajeMinimo}
                          </span>
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
              ))
            )}
          </div>
        </section>
      </div>
    </ConsultorShell>
  );
}
