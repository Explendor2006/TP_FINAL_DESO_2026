import type { Config } from "tailwindcss";

const withAlpha = (varName: string) => `rgb(var(${varName}) / <alpha-value>)`;

const config: Config = {
  darkMode: "class",
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        sidebar: {
          DEFAULT: withAlpha("--ch-sidebar-rgb"),
          hover: withAlpha("--ch-sidebar-hover-rgb"),
          border: withAlpha("--ch-sidebar-border-rgb"),
          ink: withAlpha("--ch-sidebar-ink-rgb"),
          muted: withAlpha("--ch-sidebar-muted-rgb"),
        },
        canvas: withAlpha("--ch-canvas-rgb"),
        surface: withAlpha("--ch-surface-rgb"),
        elevated: withAlpha("--ch-elevated-rgb"),
        border: withAlpha("--ch-border-rgb"),
        "border-strong": withAlpha("--ch-border-strong-rgb"),
        ink: withAlpha("--ch-ink-rgb"),
        muted: withAlpha("--ch-muted-rgb"),
        accent: {
          DEFAULT: withAlpha("--ch-accent-rgb"),
          hover: withAlpha("--ch-accent-hover-rgb"),
          soft: withAlpha("--ch-accent-soft-rgb"),
          border: withAlpha("--ch-accent-border-rgb"),
        },
        success: {
          DEFAULT: withAlpha("--ch-success-rgb"),
          soft: withAlpha("--ch-success-soft-rgb"),
          border: withAlpha("--ch-success-border-rgb"),
          solid: withAlpha("--ch-success-solid-rgb"),
        },
        warning: {
          DEFAULT: withAlpha("--ch-warning-rgb"),
          soft: withAlpha("--ch-warning-soft-rgb"),
          border: withAlpha("--ch-warning-border-rgb"),
          solid: withAlpha("--ch-warning-solid-rgb"),
        },
        danger: {
          DEFAULT: withAlpha("--ch-danger-rgb"),
          soft: withAlpha("--ch-danger-soft-rgb"),
          border: withAlpha("--ch-danger-border-rgb"),
          solid: withAlpha("--ch-danger-solid-rgb"),
        },
      },
      fontFamily: {
        display: ["var(--font-display)", "system-ui", "sans-serif"],
        sans: ["var(--font-sans)", "system-ui", "sans-serif"],
        mono: ["var(--font-mono)", "ui-monospace", "monospace"],
      },
    },
  },
  plugins: [],
};

export default config;
