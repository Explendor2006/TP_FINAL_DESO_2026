"use client";

import React, { useEffect, useState } from "react";

type Theme = "light" | "dark";

interface ThemeToggleProps {
  variant?: "sidebar" | "compact";
}

const STORAGE_KEY = "ch_theme";

function applyTheme(theme: Theme) {
  const root = document.documentElement;
  root.classList.toggle("dark", theme === "dark");
}

function SunIcon() {
  return (
    <svg
      viewBox="0 0 20 20"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.6"
      className="h-4 w-4 shrink-0"
      aria-hidden="true"
    >
      <circle cx="10" cy="10" r="3.5" />
      <path
        d="M10 2.5v1.75M10 15.75v1.75M2.5 10h1.75M15.75 10h1.75M4.7 4.7l1.25 1.25M14.05 14.05l1.25 1.25M15.3 4.7l-1.25 1.25M5.95 14.05 4.7 15.3"
        strokeLinecap="round"
      />
    </svg>
  );
}

function MoonIcon() {
  return (
    <svg
      viewBox="0 0 20 20"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.6"
      className="h-4 w-4 shrink-0"
      aria-hidden="true"
    >
      <path
        d="M16.2 12.6A6.8 6.8 0 0 1 7.4 3.8a6.8 6.8 0 1 0 8.8 8.8Z"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

export default function ThemeToggle({ variant = "compact" }: ThemeToggleProps) {
  const [theme, setTheme] = useState<Theme>("light");
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    const isDark = document.documentElement.classList.contains("dark");
    setTheme(isDark ? "dark" : "light");
    setMounted(true);
  }, []);

  const toggle = () => {
    const next: Theme = theme === "dark" ? "light" : "dark";
    setTheme(next);
    applyTheme(next);
    try {
      localStorage.setItem(STORAGE_KEY, next);
    } catch {
      // Ignore storage errors in restricted environments
    }
  };

  const isDark = mounted && theme === "dark";
  const label = isDark ? "Modo claro" : "Modo oscuro";

  if (variant === "sidebar") {
    return (
      <button
        type="button"
        onClick={toggle}
        aria-label={label}
        className="flex w-full items-center justify-between rounded-md border border-sidebar-border bg-sidebar-hover/80 px-3 py-2 text-xs font-medium text-sidebar-ink transition-colors hover:border-[#3B82F6]/50 hover:bg-sidebar-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#3B82F6]/50"
      >
        <span className="flex items-center gap-2">
          <span className="text-sidebar-muted">
            {isDark ? <SunIcon /> : <MoonIcon />}
          </span>
          <span>{mounted ? label : "Tema visual"}</span>
        </span>
        <span className="rounded border border-sidebar-border bg-sidebar px-1.5 py-0.5 font-mono text-[10px] text-sidebar-muted">
          {mounted ? (isDark ? "OSC" : "CLA") : "..."}
        </span>
      </button>
    );
  }

  return (
    <button
      type="button"
      onClick={toggle}
      aria-label={label}
      title={label}
      className="inline-flex items-center gap-1.5 rounded-md border border-sidebar-border bg-sidebar-hover px-2.5 py-1.5 text-xs font-medium text-sidebar-ink transition-colors hover:border-[#3B82F6]/50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#3B82F6]/50"
    >
      <span className="text-sidebar-muted">
        {isDark ? <SunIcon /> : <MoonIcon />}
      </span>
      <span className="hidden sm:inline">{mounted ? label : "Tema"}</span>
    </button>
  );
}
