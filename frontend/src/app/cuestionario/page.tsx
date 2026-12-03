"use client";

import React, { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";

export default function CuestionarioPage() {
  const router = useRouter();
  const { session, hydrated, logout } = useAuth();

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CANDIDATO")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

  if (!hydrated || !session || session.rol !== "CANDIDATO") {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm text-slate-600">
        Verificando acceso al cuestionario...
      </div>
    );
  }

  return (
    <main className="mx-auto max-w-3xl px-6 py-10">
      <div className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="flex items-start justify-between gap-4">
          <div>
            <span className="rounded bg-emerald-50 px-2.5 py-1 text-xs font-semibold text-emerald-700">
              CU 26 — Completar Cuestionario
            </span>
            <h1 className="mt-3 text-xl font-bold text-slate-900">
              Bienvenido/a, {session.nombre} {session.apellido}
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              Documento: {session.identificador} · Cuestionario #{session.idCuestionario} · Estado:{" "}
              <strong>{session.detalle}</strong>
            </p>
          </div>
          <button
            type="button"
            onClick={() => {
              logout();
              router.push("/");
            }}
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            Salir
          </button>
        </div>

        <div className="mt-6 rounded-xl border border-slate-200 bg-slate-50 p-4 text-sm text-slate-700">
          La autenticación del candidato (CU 01) se completó correctamente. En esta vista se
          integrará el wizard por bloques de preguntas correspondiente al CU 26.
        </div>
      </div>
    </main>
  );
}
