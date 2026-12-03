"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ApiError } from "@/lib/api";
import {
  importarCandidatosCSV,
  listarCandidatos,
  type CandidatoDTO,
  type ImportacionCandidatosDTO,
} from "@/lib/candidatosApi";
import { useAuth } from "@/context/AuthContext";

export default function CandidatosPage() {
  const router = useRouter();
  const { session, hydrated } = useAuth();

  const [archivo, setArchivo] = useState<File | null>(null);
  const [candidatos, setCandidatos] = useState<CandidatoDTO[]>([]);
  const [resultado, setResultado] = useState<ImportacionCandidatosDTO | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [importando, setImportando] = useState(false);

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

  const cargarCandidatos = async () => {
    try {
      setCandidatos(await listarCandidatos());
    } catch {
      // Se mantiene lista actual si falla la carga inicial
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
              CU 06 — Candidatos
            </span>
            <h1 className="text-lg font-bold text-slate-900">Importar Candidatos (CSV)</h1>
          </div>
          <Link
            href="/dashboard"
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            Cancelar / Volver
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-6 px-6 py-8">
        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">
            Seleccionar archivo CSV de Candidatos y CV
          </h2>
          <p className="mt-1 text-xs text-slate-600">
            Formato requerido: primera fila con encabezados y 11 columnas separadas por punto y
            coma (<code>;</code>). Clave única: <code>Nro candidato</code>.
          </p>

          {error && (
            <div
              role="alert"
              className="mt-4 rounded-lg border border-red-200 bg-red-50 p-3.5 text-sm text-red-800"
            >
              {error}
            </div>
          )}

          {importando && (
            <div className="mt-4 rounded-lg border border-indigo-200 bg-indigo-50 p-4">
              <p className="text-sm font-medium text-indigo-900">
                Procesando importación de candidatos...
              </p>
              <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-indigo-200">
                <div className="h-full w-2/3 animate-pulse rounded-full bg-indigo-600" />
              </div>
            </div>
          )}

          {resultado && (
            <div className="mt-4 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-900">
              <p className="font-semibold">Importación de candidatos realizada con éxito</p>
              <div className="mt-3 grid gap-3 sm:grid-cols-3">
                <div className="rounded-lg bg-white p-3 shadow-sm">
                  <p className="text-xs text-slate-500">Candidatos creados</p>
                  <p className="text-xl font-bold text-emerald-700">{resultado.creados}</p>
                </div>
                <div className="rounded-lg bg-white p-3 shadow-sm">
                  <p className="text-xs text-slate-500">Candidatos actualizados</p>
                  <p className="text-xl font-bold text-indigo-700">{resultado.actualizados}</p>
                </div>
                <div className="rounded-lg bg-white p-3 shadow-sm">
                  <p className="text-xs text-slate-500">Candidatos eliminados</p>
                  <p className="text-xl font-bold text-amber-700">{resultado.eliminados}</p>
                </div>
              </div>
              <div className="mt-4 flex justify-end">
                <button
                  type="button"
                  onClick={() => router.push("/dashboard")}
                  className="rounded-lg bg-emerald-600 px-4 py-2 text-xs font-semibold text-white hover:bg-emerald-700"
                >
                  Aceptar
                </button>
              </div>
            </div>
          )}

          <form onSubmit={handleImportar} className="mt-5 flex flex-wrap items-center gap-4">
            <input
              type="file"
              accept=".csv,text/csv"
              onChange={(e) => setArchivo(e.target.files?.[0] ?? null)}
              className="block flex-1 rounded-lg border border-slate-300 bg-slate-50 px-3 py-2 text-sm text-slate-700"
            />
            <button
              type="submit"
              disabled={importando}
              className="rounded-lg bg-indigo-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
            >
              {importando ? "Importando..." : "Importar"}
            </button>
          </form>
        </section>

        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">
            Candidatos Activos ({candidatos.length})
          </h2>
          <div className="mt-4 overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-slate-200 text-xs uppercase text-slate-500">
                  <th className="py-2 pr-4">Nro</th>
                  <th className="py-2 pr-4">Apellido y Nombre</th>
                  <th className="py-2 pr-4">Documento</th>
                  <th className="py-2 pr-4">Email</th>
                  <th className="py-2">Escolaridad</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {candidatos.map((c) => (
                  <tr key={c.id}>
                    <td className="py-2 pr-4 font-mono text-xs">{c.nroCandidato}</td>
                    <td className="py-2 pr-4 font-medium text-slate-900">
                      {c.apellido}, {c.nombre}
                    </td>
                    <td className="py-2 pr-4 text-slate-700">
                      {c.tipoDocumento} {c.nroDocumento}
                    </td>
                    <td className="py-2 pr-4 text-slate-600">{c.email}</td>
                    <td className="py-2 text-slate-600">{c.escolaridad}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </main>
    </div>
  );
}
