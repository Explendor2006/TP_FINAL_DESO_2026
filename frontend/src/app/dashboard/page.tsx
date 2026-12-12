"use client";

import React from "react";
import Link from "next/link";
import { ConsultorShell } from "@/components/ConsultorShell";

interface ModuloItem {
  cu: string;
  titulo: string;
  descripcion: string;
  estado: "Listo" | "En desarrollo";
  href?: string;
  accion: string;
}

const MODULOS_OPERACION: ModuloItem[] = [
  {
    cu: "CU 06",
    titulo: "Importar Candidatos",
    descripcion: "Carga masiva de candidatos desde archivo CSV delimitado por punto y coma (;).",
    estado: "Listo",
    href: "/candidatos",
    accion: "Importar nómina",
  },
  {
    cu: "CU 25",
    titulo: "Evaluar Candidatos",
    descripcion: "Selección de candidatos, validación de puesto y generación de claves de acceso.",
    estado: "Listo",
    href: "/evaluaciones",
    accion: "Nueva evaluación",
  },
  {
    cu: "CU 28",
    titulo: "Emitir Orden de Mérito",
    descripcion: "Ranking por puntaje y estado de cuestionarios por puesto, listo para imprimir.",
    estado: "Listo",
    href: "/orden-merito",
    accion: "Emitir reporte",
  },
];

const MODULOS_CATALOGO: ModuloItem[] = [
  {
    cu: "CU 09",
    titulo: "Dar de Alta Puesto",
    descripcion: "Definición de puestos, empresa y ponderaciones mínimas por competencia.",
    estado: "Listo",
    href: "/puestos",
    accion: "Gestionar puestos",
  },
  {
    cu: "CU 20 / 21 / 22 / 23",
    titulo: "Gestionar Preguntas",
    descripcion: "Búsqueda, alta, modificación y baja lógica de preguntas del banco.",
    estado: "Listo",
    href: "/preguntas",
    accion: "Abrir banco",
  },
  {
    cu: "CU 24 / 29",
    titulo: "Opciones de Respuesta",
    descripcion: "Administración de plantillas ordenadas de opciones de respuesta.",
    estado: "Listo",
    href: "/opciones",
    accion: "Administrar plantillas",
  },
];

const FLUJO_ETAPAS = [
  {
    paso: "01",
    titulo: "Configurar catálogo",
    detalle: "Definir puestos, opciones de respuesta y preguntas ponderadas.",
  },
  {
    paso: "02",
    titulo: "Habilitar evaluaciones",
    detalle: "Importar nómina de candidatos y emitir claves de acceso por puesto.",
  },
  {
    paso: "03",
    titulo: "Emitir orden de mérito",
    detalle: "Consultar rankings por puntaje o porcentaje de logro y exportar a papel.",
  },
];

export default function DashboardPage() {
  return (
    <ConsultorShell
      title="Panel del Consultor"
      description="Centro de operaciones para el ciclo de evaluación y mantenimiento del catálogo técnico."
      maxWidth="6xl"
    >
      <div className="space-y-8">
        {/* Executive workflow sequence strip */}
        <section aria-label="Flujo operativo">
          <div className="panel grid divide-y divide-border md:grid-cols-3 md:divide-x md:divide-y-0">
            {FLUJO_ETAPAS.map((etapa) => (
              <div key={etapa.paso} className="flex items-start gap-3.5 px-5 py-4">
                <span className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded border border-accent-border bg-accent-soft font-mono text-xs font-medium tabular-nums text-accent">
                  {etapa.paso}
                </span>
                <div className="min-w-0">
                  <p className="font-display text-sm font-semibold text-ink">
                    {etapa.titulo}
                  </p>
                  <p className="mt-0.5 text-xs leading-relaxed text-muted">
                    {etapa.detalle}
                  </p>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Tier 1: Primary operational workflow */}
        <section aria-labelledby="sec-operacion">
          <div className="mb-3.5 flex items-baseline justify-between gap-2">
            <h2 id="sec-operacion" className="font-display text-base font-semibold text-ink">
              Ciclo de evaluación
            </h2>
            <span className="font-mono text-xs text-muted">3 módulos operativos</span>
          </div>

          <div className="grid gap-4 md:grid-cols-3">
            {MODULOS_OPERACION.map((m) => (
              <div
                key={m.cu}
                className="panel flex flex-col justify-between overflow-hidden transition-colors hover:border-border-strong"
              >
                <div className="h-[2px] w-full bg-accent/80" aria-hidden="true" />
                <div className="flex flex-1 flex-col justify-between p-5">
                  <div>
                    <div className="flex items-center justify-between gap-2">
                      <span className="badge-accent font-mono tabular-nums">{m.cu}</span>
                      <span
                        className={
                          m.estado === "Listo" ? "badge-success" : "badge-warning"
                        }
                      >
                        {m.estado}
                      </span>
                    </div>
                    <h3 className="mt-4 font-display text-base font-semibold text-ink">
                      {m.titulo}
                    </h3>
                    <p className="mt-1.5 text-sm leading-relaxed text-muted">
                      {m.descripcion}
                    </p>
                  </div>

                  {m.href ? (
                    <Link href={m.href} className="btn-primary mt-5 w-full">
                      {m.accion}
                    </Link>
                  ) : (
                    <button type="button" disabled className="btn-secondary mt-5 w-full">
                      Próximamente
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Tier 2: Catalog & psychometric bank directory */}
        <section aria-labelledby="sec-catalogo">
          <div className="mb-3.5 flex items-baseline justify-between gap-2">
            <h2 id="sec-catalogo" className="font-display text-base font-semibold text-ink">
              Catálogo y banco de ítems
            </h2>
            <span className="font-mono text-xs text-muted">3 módulos de configuración</span>
          </div>

          <div className="panel divide-y divide-border">
            {MODULOS_CATALOGO.map((m) => (
              <div
                key={m.cu}
                className="flex flex-col gap-4 p-5 transition-colors hover:bg-elevated/70 sm:flex-row sm:items-center sm:justify-between"
              >
                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2.5">
                    <span className="badge-neutral font-mono tabular-nums">{m.cu}</span>
                    <h3 className="font-display text-base font-semibold text-ink">
                      {m.titulo}
                    </h3>
                    <span
                      className={
                        m.estado === "Listo" ? "badge-success" : "badge-warning"
                      }
                    >
                      {m.estado}
                    </span>
                  </div>
                  <p className="mt-1.5 text-sm text-muted">{m.descripcion}</p>
                </div>

                <div className="shrink-0">
                  {m.href ? (
                    <Link href={m.href} className="btn-secondary w-full sm:w-auto">
                      {m.accion}
                    </Link>
                  ) : (
                    <button
                      type="button"
                      disabled
                      className="btn-secondary w-full sm:w-auto"
                    >
                      Próximamente
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </ConsultorShell>
  );
}
