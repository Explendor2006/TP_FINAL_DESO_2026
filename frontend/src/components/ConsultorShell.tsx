"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import ThemeToggle from "@/components/ThemeToggle";
import { useAuth } from "@/context/AuthContext";

export interface ConsultorShellProps {
  title?: string;
  description?: string;
  actions?: React.ReactNode;
  maxWidth?: "5xl" | "6xl" | "7xl";
  hideHeaderOnPrint?: boolean;
  children: React.ReactNode;
}

interface NavItem {
  href: string;
  label: string;
  cu?: string;
  icon: React.ReactNode;
}

const NAV_ITEMS: NavItem[] = [
  {
    href: "/dashboard",
    label: "Panel general",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <rect x="3" y="3" width="6" height="6" rx="1.2" />
        <rect x="11" y="3" width="6" height="6" rx="1.2" />
        <rect x="3" y="11" width="6" height="6" rx="1.2" />
        <rect x="11" y="11" width="6" height="6" rx="1.2" />
      </svg>
    ),
  },
  {
    href: "/candidatos",
    label: "Candidatos",
    cu: "CU 06",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <circle cx="8" cy="6.5" r="2.75" />
        <path d="M3 16c0-2.5 2.2-4 5-4s5 1.5 5 4" strokeLinecap="round" />
        <path d="M14.5 7.5v4M12.5 9.5h4" strokeLinecap="round" />
      </svg>
    ),
  },
  {
    href: "/puestos",
    label: "Puestos",
    cu: "CU 09",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <rect x="3" y="6" width="14" height="10.5" rx="1.5" />
        <path d="M7.5 6V4.5A1.5 1.5 0 0 1 9 3h2a1.5 1.5 0 0 1 1.5 1.5V6" />
        <path d="M3 10.5h14" />
      </svg>
    ),
  },
  {
    href: "/opciones",
    label: "Opciones",
    cu: "CU 24",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <circle cx="5" cy="5.5" r="1.5" />
        <path d="M9 5.5h8" strokeLinecap="round" />
        <circle cx="5" cy="10" r="1.5" />
        <path d="M9 10h8" strokeLinecap="round" />
        <circle cx="5" cy="14.5" r="1.5" />
        <path d="M9 14.5h8" strokeLinecap="round" />
      </svg>
    ),
  },
  {
    href: "/preguntas",
    label: "Preguntas",
    cu: "CU 20",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <rect x="3.5" y="3" width="13" height="14" rx="1.5" />
        <path d="M6.5 7.5h7M6.5 10.5h7M6.5 13.5h4.5" strokeLinecap="round" />
      </svg>
    ),
  },
  {
    href: "/evaluaciones",
    label: "Evaluaciones",
    cu: "CU 25",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <path
          d="M5.5 3.5h9a1.5 1.5 0 0 1 1.5 1.5v10a1.5 1.5 0 0 1-1.5 1.5h-9A1.5 1.5 0 0 1 4 15V5a1.5 1.5 0 0 1 1.5-1.5Z"
        />
        <path d="M7.5 10.2 9.2 12l3.5-4" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    ),
  },
  {
    href: "/orden-merito",
    label: "Orden de mérito",
    cu: "CU 28",
    icon: (
      <svg
        viewBox="0 0 20 20"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
        className="h-4 w-4 shrink-0"
        aria-hidden="true"
      >
        <path d="M4 16V10.5M10 16V4.5M16 16V7.5" strokeLinecap="round" />
        <path d="M2.5 16h15" strokeLinecap="round" />
      </svg>
    ),
  },
];

const MAX_WIDTH_CLASS: Record<NonNullable<ConsultorShellProps["maxWidth"]>, string> = {
  "5xl": "max-w-5xl",
  "6xl": "max-w-6xl",
  "7xl": "max-w-7xl",
};

export function ConsultorShell({
  title,
  description,
  actions,
  maxWidth = "6xl",
  hideHeaderOnPrint = false,
  children,
}: ConsultorShellProps) {
  const pathname = usePathname();
  const router = useRouter();
  const { session, hydrated, logout } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

  useEffect(() => {
    setMobileOpen(false);
  }, [pathname]);

  if (!hydrated || !session || session.rol !== "CONSULTOR") {
    return (
      <div className="flex min-h-screen items-center justify-center bg-canvas px-4 text-sm text-muted">
        <div className="flex items-center gap-2.5 rounded-lg border border-border bg-surface px-4 py-2.5 shadow-sm">
          <span className="h-2 w-2 animate-pulse rounded-full bg-accent" />
          <span>Verificando sesión...</span>
        </div>
      </div>
    );
  }

  const handleLogout = () => {
    logout();
    router.push("/");
  };

  const isRouteActive = (href: string) =>
    pathname === href || (href !== "/dashboard" && pathname.startsWith(`${href}/`));

  const sidebarContent = (
    <div className="flex h-full flex-col justify-between bg-sidebar text-sidebar-ink">
      <div>
        <div className="flex h-16 items-center justify-between border-b border-sidebar-border px-5">
          <Link href="/dashboard" className="flex items-center gap-2.5">
            <span className="flex h-8 w-8 items-center justify-center rounded-md bg-accent font-mono text-xs font-semibold text-white shadow-sm">
              CH
            </span>
            <div>
              <p className="font-display text-sm font-semibold leading-none text-sidebar-ink">
                Capit@l Humano
              </p>
              <p className="mt-1 font-mono text-[11px] leading-none text-sidebar-muted">
                Consultoría TIC
              </p>
            </div>
          </Link>
          <button
            type="button"
            onClick={() => setMobileOpen(false)}
            className="rounded p-1 text-sidebar-muted transition-colors hover:bg-sidebar-hover hover:text-sidebar-ink lg:hidden"
            aria-label="Cerrar menú"
          >
            <svg
              viewBox="0 0 20 20"
              fill="none"
              stroke="currentColor"
              strokeWidth="1.7"
              className="h-5 w-5"
            >
              <path d="M5 5l10 10M15 5 5 15" strokeLinecap="round" />
            </svg>
          </button>
        </div>

        <nav className="px-3 py-4" aria-label="Navegación principal">
          <ul className="space-y-1">
            {NAV_ITEMS.map((item) => {
              const active = isRouteActive(item.href);
              return (
                <li key={item.href}>
                  <Link
                    href={item.href}
                    className={`group relative flex items-center justify-between rounded-md px-3 py-2 text-sm font-medium transition-colors ${
                      active
                        ? "bg-sidebar-hover text-sidebar-ink"
                        : "text-sidebar-muted hover:bg-sidebar-hover/70 hover:text-sidebar-ink"
                    }`}
                  >
                    {active && (
                      <span
                        className="absolute inset-y-1.5 left-0 w-[3px] rounded-r bg-[#3B82F6]"
                        aria-hidden="true"
                      />
                    )}
                    <span className="flex items-center gap-2.5">
                      <span
                        className={
                          active
                            ? "text-[#60A5FA]"
                            : "text-sidebar-muted transition-colors group-hover:text-sidebar-ink"
                        }
                      >
                        {item.icon}
                      </span>
                      <span>{item.label}</span>
                    </span>
                    {item.cu && (
                      <span
                        className={`font-mono text-[11px] tabular-nums ${
                          active ? "text-[#93C5FD]" : "text-sidebar-muted/75"
                        }`}
                      >
                        {item.cu}
                      </span>
                    )}
                  </Link>
                </li>
              );
            })}
          </ul>
        </nav>
      </div>

      <div className="border-t border-sidebar-border p-4">
        <div className="rounded-md border border-sidebar-border bg-sidebar-hover/80 px-3 py-2.5">
          <p className="truncate text-sm font-medium text-sidebar-ink">
            {session.apellido}, {session.nombre}
          </p>
          <p className="mt-0.5 truncate font-mono text-xs text-sidebar-muted">
            {session.identificador}
          </p>
          {session.detalle && (
            <p className="mt-1 truncate text-xs text-sidebar-muted">{session.detalle}</p>
          )}
        </div>
        <div className="mt-3 space-y-2">
          <ThemeToggle variant="sidebar" />
          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center justify-center rounded-md border border-sidebar-border bg-sidebar-hover px-3 py-2 text-xs font-medium text-sidebar-ink transition-colors hover:border-[#3B82F6]/50 hover:bg-[#233554] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#3B82F6]/50"
          >
            Cerrar sesión
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen bg-canvas text-ink">
      {/* Desktop fixed Deep Night Blue sidebar */}
      <aside className="hidden lg:fixed lg:inset-y-0 lg:left-0 lg:z-30 lg:flex lg:w-64 lg:flex-col lg:border-r lg:border-sidebar-border print:hidden">
        {sidebarContent}
      </aside>

      {/* Mobile top bar */}
      <header className="sticky top-0 z-30 flex h-14 items-center justify-between border-b border-sidebar-border bg-sidebar px-4 text-sidebar-ink lg:hidden print:hidden">
        <Link href="/dashboard" className="flex items-center gap-2">
          <span className="flex h-6 w-6 items-center justify-center rounded bg-accent font-mono text-[11px] font-semibold text-white">
            CH
          </span>
          <span className="font-display text-sm font-semibold text-sidebar-ink">
            Capit@l Humano
          </span>
        </Link>
        <div className="flex items-center gap-2">
          <ThemeToggle variant="compact" />
          <button
            type="button"
            onClick={() => setMobileOpen(true)}
            className="inline-flex items-center gap-1.5 rounded-md border border-sidebar-border bg-sidebar-hover px-2.5 py-1.5 text-xs font-medium text-sidebar-ink transition-colors hover:border-[#3B82F6]/50"
            aria-label="Abrir menú de navegación"
          >
            <svg
              viewBox="0 0 20 20"
              fill="none"
              stroke="currentColor"
              strokeWidth="1.7"
              className="h-4 w-4"
              aria-hidden="true"
            >
              <path d="M3.5 5.5h13M3.5 10h13M3.5 14.5h13" strokeLinecap="round" />
            </svg>
            <span>Menú</span>
          </button>
        </div>
      </header>

      {/* Mobile drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 lg:hidden print:hidden" role="dialog" aria-modal="true">
          <div
            className="fixed inset-0 bg-[#0F1B2D]/60 backdrop-blur-[1px]"
            onClick={() => setMobileOpen(false)}
          />
          <div className="fixed inset-y-0 left-0 w-72 max-w-[85vw] border-r border-sidebar-border bg-sidebar shadow-xl">
            {sidebarContent}
          </div>
        </div>
      )}

      {/* Bright light workspace */}
      <div className="lg:pl-64 print:pl-0">
        {(title || description || actions) && (
          <header
            className={`border-b border-border bg-surface ${
              hideHeaderOnPrint ? "print:hidden" : ""
            }`}
          >
            <div
              className={`mx-auto flex w-full flex-col gap-4 px-4 py-5 sm:flex-row sm:items-center sm:justify-between sm:px-6 lg:px-8 ${MAX_WIDTH_CLASS[maxWidth]}`}
            >
              <div className="min-w-0">
                {title && (
                  <h1 className="font-display text-2xl font-semibold tracking-tight text-ink">
                    {title}
                  </h1>
                )}
                {description && (
                  <p className="mt-1 text-sm text-muted">{description}</p>
                )}
              </div>
              {actions && (
                <div className="flex shrink-0 flex-wrap items-center gap-2.5">
                  {actions}
                </div>
              )}
            </div>
          </header>
        )}

        <main
          className={`mx-auto w-full px-4 py-6 sm:px-6 lg:px-8 lg:py-8 ${MAX_WIDTH_CLASS[maxWidth]}`}
        >
          {children}
        </main>
      </div>
    </div>
  );
}
