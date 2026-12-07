"use client";

import React, { useEffect } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";

interface ModuloCard {
  cu: string;
  titulo: string;
  descripcion: string;
  estado: "Listo" | "En desarrollo";
  href?: string;
}

const MODULOS: ModuloCard[] = [
  {
    cu: "CU 06",
    titulo: "Importar Candidatos",
    descripcion: "Carga masiva de candidatos desde archivo CSV (;).",
    estado: "Listo",
    href: "/candidatos",
  },
  {
    cu: "CU 09",
    titulo: "Dar de Alta Puesto",
    descripcion: "Definición de puestos, empresa y ponderaciones mínimas.",
    estado: "Listo",
    href: "/puestos",
  },
  {
    cu: "CU 20 / 21 / 22 / 23",
    titulo: "Gestionar Preguntas",
    descripcion: "Búsqueda, alta, modificación y baja lógica de preguntas.",
    estado: "Listo",
    href: "/preguntas",
  },
  {
    cu: "CU 24 / 29",
    titulo: "Opciones de Respuesta",
    descripcion: "Administración de plantillas de opciones de respuesta.",
    estado: "Listo",
    href: "/opciones",
  },
  {
    cu: "CU 25",
    titulo: "Evaluar Candidatos",
    descripcion: "Selección de candidatos, puesto y generación de claves.",
    estado: "Listo",
    href: "/evaluaciones",
  },
  {
    cu: "CU 28",
    titulo: "Emitir Orden de Mérito",
    descripcion: "Ranking por puntaje y estado de cuestionarios por puesto.",
    estado: "Listo",
    href: "/orden-merito",
  },
];

export default function DashboardPage() {
  const router = useRouter();
  const { session, hydrated, logout } = useAuth();

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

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
            <h1 className="text-lg font-bold text-slate-900">
              Capit@l Humano — Panel del Consultor
            </h1>
            <p className="text-xs text-slate-500">
              {session.apellido}, {session.nombre} ({session.identificador}) — {session.detalle}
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
      </header>

      <main className="mx-auto max-w-6xl px-6 py-8">
        <h2 className="text-base font-semibold text-slate-800">
          Módulos del Sistema
        </h2>
        <p className="mt-1 text-sm text-slate-600">
          Seleccione un módulo para operar o conectar las pantallas de cada Caso de Uso.
        </p>

        <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {MODULOS.map((m) => (
            <div
              key={m.cu}
              className="flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
            >
              <div>
                <div className="flex items-center justify-between">
                  <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-semibold text-indigo-700">
                    {m.cu}
                  </span>
                  <span
                    className={`text-xs font-medium ${m.estado === "Listo" ? "text-emerald-700" : "text-amber-700"
                      }`}
                  >
                    {m.estado}
                  </span>
                </div>
                <h3 className="mt-3 font-semibold text-slate-900">{m.titulo}</h3>
                <p className="mt-1 text-sm text-slate-600">{m.descripcion}</p>
              </div>
              {m.href ? (
                <Link
                  href={m.href}
                  className="mt-4 block w-full rounded-lg bg-indigo-600 px-3 py-2 text-center text-xs font-semibold text-white transition hover:bg-indigo-700"
                >
                  Abrir módulo
                </Link>
              ) : (
                <button
                  type="button"
                  disabled
                  className="mt-4 w-full rounded-lg border border-slate-200 bg-slate-100 px-3 py-2 text-xs font-medium text-slate-500"
                >
                  Próximamente
                </button>
              )}
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
