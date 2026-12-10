"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ConsultorShell } from "@/components/ConsultorShell";
import { ApiError } from "@/lib/api";
import {
  importarCandidatosCSV,
  listarCandidatos,
  type CandidatoDTO,
  type ImportacionCandidatosDTO,
} from "@/lib/candidatosApi";
import { useAuth } from "@/context/AuthContext";

function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  const kb = bytes / 1024;
  return kb < 1024 ? `${kb.toFixed(1)} KB` : `${(kb / 1024).toFixed(2)} MB`;
}

export default function CandidatosPage() {
  const router = useRouter();
  const { session, hydrated } = useAuth();

  const [archivo, setArchivo] = useState<File | null>(null);
  const [candidatos, setCandidatos] = useState<CandidatoDTO[]>([]);
  const [cargandoLista, setCargandoLista] = useState(true);
  const [resultado, setResultado] = useState<ImportacionCandidatosDTO | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [importando, setImportando] = useState(false);

  const cargarCandidatos = async () => {
    setCargandoLista(true);
    try {
      setCandidatos(await listarCandidatos());
    } catch {
      // Se mantiene lista actual si falla la carga inicial
    } finally {
      setCargandoLista(false);
    }
  };

  useEffect(() => {
    if (hydrated && session?.rol === "CONSULTOR") {
      void cargarCandidatos();
    }
  }, [hydrated, session]);

  const handleImportar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!archivo) {
      setError("Debe seleccionar un archivo CSV separado por punto y coma (;).");
      return;
    }

    setError(null);
    setResultado(null);
    setImportando(true);
    try {
      const stats = await importarCandidatosCSV(archivo);
      setResultado(stats);
      await cargarCandidatos();
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : "Error inesperado durante la importación de candidatos."
      );
    } finally {
      setImportando(false);
    }
  };

  return (
    <ConsultorShell
      title="Importar Candidatos"
      description="Carga masiva de nómina y CV desde archivo CSV delimitado por punto y coma (;)."
      maxWidth="6xl"
      actions={
        <Link href="/dashboard" className="btn-secondary">
          Volver al panel
        </Link>
      }
    >
      <div className="space-y-6">
        <section className="panel p-5 sm:p-6" aria-labelledby="sec-importar-csv">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <h2 id="sec-importar-csv" className="font-display text-base font-semibold text-ink">
                Seleccionar archivo CSV de Candidatos y CV
              </h2>
              <p className="mt-1 text-sm text-muted">
                Formato requerido: primera fila con encabezados y{" "}
                <span className="font-mono tabular-nums text-ink">11</span> columnas separadas por
                punto y coma (
                <code className="rounded border border-border bg-elevated px-1.5 py-0.5 font-mono text-xs text-ink">
                  ;
                </code>
                ). Clave única:{" "}
                <code className="rounded border border-border bg-elevated px-1.5 py-0.5 font-mono text-xs text-ink">
                  Nro candidato
                </code>
                .
              </p>
            </div>
            <span className="badge-accent font-mono tabular-nums">CU 06</span>
          </div>

          {error && (
            <div role="alert" className="alert-error mt-4">
              {error}
            </div>
          )}

          {importando && (
            <div className="alert-info mt-4" role="status" aria-live="polite">
              <div className="flex items-center justify-between gap-2">
                <p className="font-medium">Procesando importación de candidatos...</p>
                <span className="font-mono text-xs font-medium text-accent">CSV</span>
              </div>
              <div className="mt-2.5 h-1.5 w-full overflow-hidden rounded-full bg-accent-border">
                <div className="h-full w-2/3 animate-pulse rounded-full bg-accent" />
              </div>
            </div>
          )}

          {resultado && (
            <div className="alert-success mt-4" role="status">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="font-medium text-ink">
                  Importación de candidatos realizada con éxito
                </p>
                <span className="badge-success font-mono tabular-nums">
                  Total procesado: {resultado.creados + resultado.actualizados + resultado.eliminados}
                </span>
              </div>

              <div className="mt-3 grid gap-3 sm:grid-cols-3">
                <div className="rounded-md border border-success-border/80 bg-surface p-3.5">
                  <p className="text-xs text-muted">Candidatos creados</p>
                  <p className="mt-1 font-mono text-2xl font-semibold tabular-nums text-success">
                    {resultado.creados}
                  </p>
                </div>
                <div className="rounded-md border border-success-border/80 bg-surface p-3.5">
                  <p className="text-xs text-muted">Candidatos actualizados</p>
                  <p className="mt-1 font-mono text-2xl font-semibold tabular-nums text-accent">
                    {resultado.actualizados}
                  </p>
                </div>
                <div className="rounded-md border border-success-border/80 bg-surface p-3.5">
                  <p className="text-xs text-muted">Candidatos eliminados</p>
                  <p className="mt-1 font-mono text-2xl font-semibold tabular-nums text-warning">
                    {resultado.eliminados}
                  </p>
                </div>
              </div>

              <div className="mt-4 flex justify-end">
                <button
                  type="button"
                  onClick={() => router.push("/dashboard")}
                  className="btn-primary"
                >
                  Aceptar
                </button>
              </div>
            </div>
          )}

          <form onSubmit={handleImportar} className="mt-5">
            <label htmlFor="archivo-csv" className="label-field">
              Archivo CSV
            </label>
            <div className="flex flex-col gap-3 sm:flex-row sm:items-center">
              <input
                id="archivo-csv"
                type="file"
                accept=".csv,text/csv"
                onChange={(e) => {
                  setArchivo(e.target.files?.[0] ?? null);
                  if (error) setError(null);
                }}
                className="input-field flex-1 py-1.5 file:mr-3 file:cursor-pointer file:rounded file:border file:border-border-strong file:bg-elevated file:px-3 file:py-1 file:text-xs file:font-medium file:text-ink file:transition-colors hover:file:border-accent-border hover:file:bg-accent-soft hover:file:text-accent"
              />
              <button
                type="submit"
                disabled={importando}
                className="btn-primary shrink-0 sm:px-5"
              >
                {importando ? "Importando..." : "Importar"}
              </button>
            </div>
            {archivo && (
              <p className="mt-2 font-mono text-xs tabular-nums text-muted">
                Archivo seleccionado: <span className="text-ink">{archivo.name}</span> (
                {formatBytes(archivo.size)})
              </p>
            )}
          </form>
        </section>

        <section aria-labelledby="sec-candidatos-activos">
          <div className="mb-3 flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <h2
                id="sec-candidatos-activos"
                className="font-display text-base font-semibold text-ink"
              >
                Candidatos activos
              </h2>
              <span className="badge-neutral font-mono tabular-nums">{candidatos.length}</span>
            </div>
            <span className="font-mono text-xs text-muted">Nómina vigente</span>
          </div>

          <div className="table-shell">
            {cargandoLista && candidatos.length === 0 ? (
              <div className="p-6 text-sm text-muted">Cargando nómina de candidatos...</div>
            ) : candidatos.length === 0 ? (
              <div className="p-6 text-sm text-muted">
                No hay candidatos activos registrados. Seleccioná un archivo CSV para importar la
                nómina.
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table>
                  <thead>
                    <tr>
                      <th scope="col">Nro</th>
                      <th scope="col">Apellido y Nombre</th>
                      <th scope="col">Documento</th>
                      <th scope="col">Email</th>
                      <th scope="col">Escolaridad</th>
                    </tr>
                  </thead>
                  <tbody>
                    {candidatos.map((c) => (
                      <tr key={c.id}>
                        <td className="whitespace-nowrap font-mono text-xs font-medium tabular-nums text-accent">
                          {c.nroCandidato}
                        </td>
                        <td className="font-medium text-ink">
                          {c.apellido}, {c.nombre}
                        </td>
                        <td className="whitespace-nowrap font-mono text-xs tabular-nums text-ink">
                          {c.tipoDocumento} {c.nroDocumento}
                        </td>
                        <td className="text-muted">{c.email}</td>
                        <td>
                          <span className="badge-neutral">{c.escolaridad}</span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </section>
      </div>
    </ConsultorShell>
  );
}
