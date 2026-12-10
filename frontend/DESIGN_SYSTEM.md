# Sistema de Diseño — Capit@l Humano (Propuesta A: Consultora Ejecutiva Moderna)

Especificación oficial de diseño, tokens, tipografía, primitivas CSS y arquitectura de navegación para el frontend de **Capit@l Humano** (plataforma argentina de evaluación técnica y conductual para perfiles TIC).

Todos los módulos del sistema deben seguir este documento de forma estricta para garantizar contraste ejecutivo, legibilidad clara en el espacio de trabajo y soporte de impresión limpio.

---

## 1. Identidad Visual y Principios

- **Concepto:** Consultora Ejecutiva Moderna (*Propuesta A*). Contraste arquitectónico de alto nivel entre una **barra lateral fija en Azul Noche Profundo (`#0F1B2D`)** y un **espacio de trabajo luminoso y nítido (`#F4F6FA` canvas / `#FFFFFF` superficies)** con acento primario en **Azul Cobalto (`#1D4ED8`)**.
- **Restricciones obligatorias (anti-clichés):**
  - Prohibido usar gradientes violetas/índigo (`indigo-*`, `violet-*`, `purple-*`) o fondos oscuros heredados en el workspace (`#0E1117`, `#161B22`, `#1F2630`, `bg-black/75`).
  - Prohibido agregar `"→"` en botones o enlaces.
  - Prohibido usar etiquetas `UPPERCASE` con tracking exagerado sobre cada título. Preferir *sentence case* o etiquetas técnicas breves en `font-mono`.
  - Prohibido abusar de tarjetas idénticas `rounded-2xl` con sombras difusas; usar `.panel` (`rounded-lg`, borde `1px solid #E2E8F0`) y divisores `divide-y divide-border`.
  - Redacción en español con voz activa y directa (*"Guardar puesto"*, *"Emitir orden de mérito"*, *"Cerrar sesión"*).

---

## 2. Paleta de Color (Tokens Tailwind y CSS)

Configurados en `frontend/tailwind.config.ts` y variables CSS en `frontend/src/app/globals.css`:

### Tokens de Barra Lateral (Azul Noche Profundo)

| Token Tailwind | Hex | Uso |
|---|---|---|
| `sidebar` | `#0F1B2D` | Barra lateral fija izquierda del consultor, topbar móvil y fondo de login |
| `sidebar-hover` | `#1B2A42` | Hover de navegación, tarjetas de perfil y controles dentro de `sidebar` |
| `sidebar-border` | `#1E3250` | Bordes y divisores internos dentro de `sidebar` |
| `sidebar-ink` | `#F8FAFC` | Texto primario y títulos sobre fondo `#0F1B2D` |
| `sidebar-muted` | `#94A3B8` | Texto secundario e íconos inactivos sobre `#0F1B2D` |

### Tokens del Espacio de Trabajo (Light-First Crisp)

| Token Tailwind | Hex | Uso |
|---|---|---|
| `canvas` | `#F4F6FA` | Fondo principal del espacio de trabajo (`body`, `<main>`) |
| `surface` | `#FFFFFF` | Contenedores principales (`.panel`, `.table-shell`, modales, top header bar) |
| `elevated` | `#F8FAFC` | Cabeceras de tabla, hover sutil de filas, chips e inputs `readOnly`/`disabled` |
| `border` | `#E2E8F0` | Bordes estructurales estándar de `1px` y divisores `divide-border` |
| `border-strong` | `#CBD5E1` | Bordes de inputs, botones secundarios y énfasis de separación |
| `ink` | `#0F172A` | Texto primario, títulos, valores numéricos |
| `muted` | `#475569` | Texto secundario, subtítulos, metadatos, placeholders |
| `accent` | `#1D4ED8` | Azul Cobalto — CTA primarios, indicador de ruta activa, focus |
| `accent-hover` | `#1E40AF` | Hover sobre acciones primarias |
| `accent-soft` | `#EFF6FF` | Fondo claro para badges, alertas informativas y filas seleccionadas |
| `accent-border` | `#BFDBFE` | Borde azul claro para badges/elementos activos |

### Tokens Semánticos (Light-Tuned)

| Estado | Texto (`DEFAULT`) | Fondo (`soft`) | Borde (`border`) | Sólido (`solid`) |
|---|---|---|---|---|
| `success` | `#047857` | `#ECFDF5` | `#A7F3D0` | `#059669` |
| `warning` | `#B45309` | `#FFFBEB` | `#FDE68A` | `#D97706` |
| `danger` | `#B91C1C` | `#FEF2F2` | `#FECACA` | `#DC2626` |

### Modales y Backdrops

- **Backdrop de modales y drawers:** `bg-[#0F1B2D]/60` (tinte azul noche translúcido, nunca negro puro).
- **Contenedor modal:** `panel w-full max-w-* bg-surface border border-border shadow-xl`.

---

## 3. Tipografía (`next/font/google`)

Cargada en `frontend/src/app/layout.tsx` (`color-scheme: light`) y expuesta en `tailwind.config.ts`:

- `font-display` (`Space_Grotesk`, pesos `500`, `600`, `700`, `--font-display`): marca `Capit@l Humano`, títulos `<h1>`, `<h2>` y encabezados de reporte.
- `font-sans` (`Inter`, pesos `400`, `500`, `600`, `700`, `--font-sans`): texto general, navegación, formularios, descripciones y celdas textuales.
- `font-mono` (`JetBrains_Mono`, pesos `400`, `500`, `--font-mono`) + `.tabular-nums`: códigos de puesto/pregunta, DNI, claves de acceso de 8 caracteres, puntajes, porcentajes, contadores de suma (`10.00`) y temporizador del cuestionario.

---

## 4. Primitivas CSS (`frontend/src/app/globals.css`)

Usar estas clases utilitarias en todas las pantallas en lugar de repetir combinaciones largas de clases:

- **`.panel`**: Contenedor `rounded-lg border border-border bg-surface shadow-[0_1px_2px_rgba(15,27,45,0.04)]` (agregar padding `p-5` o `p-6` según densidad).
- **`.label-field`**: Etiqueta de formulario `mb-1.5 block text-sm font-medium text-ink`.
- **`.input-field`**: Input / `<select>` / `<textarea>` en `bg-surface border border-border-strong rounded-md px-3 py-2 text-sm text-ink placeholder:text-muted/75` con foco en `border-accent` y ring azul cobalto (`ring-accent/20`). Soporta estados `disabled` y `read-only` en `bg-elevated text-muted`.
- **`.btn-primary`**: Botón de acción principal (`bg-accent hover:bg-accent-hover text-white font-medium text-sm px-4 py-2 rounded-md`).
- **`.btn-secondary`**: Botón secundario (`bg-surface hover:bg-elevated border border-border-strong text-ink font-medium text-sm px-4 py-2 rounded-md`).
- **`.btn-danger-outline`**: Acción destructiva o de eliminación (`bg-surface border border-danger-border text-danger hover:bg-danger-soft font-medium text-sm px-3 py-1.5 rounded-md`).
- **`.table-shell`**: Envoltorio de tabla (`overflow-hidden rounded-lg border border-border bg-surface`) con `table` interno estilizado: cabecera `bg-elevated text-muted text-xs font-semibold`, filas sobre `bg-surface` con `divide-y divide-border` y `hover:bg-elevated/85`.
- **Badges (`.badge-*`)**:
  - `.badge-neutral` (`bg-elevated border-border text-muted`)
  - `.badge-accent` (`bg-accent-soft border-accent-border text-accent`)
  - `.badge-success` (`bg-success-soft border-success-border text-success`)
  - `.badge-warning` (`bg-warning-soft border-warning-border text-warning`)
  - `.badge-danger` (`bg-danger-soft border-danger-border text-danger`)
- **Alertas (`.alert-*`)**:
  - `.alert-error` (`border-danger-border bg-danger-soft text-danger`)
  - `.alert-success` (`border-success-border bg-success-soft text-success`)
  - `.alert-warning` (`border-warning-border bg-warning-soft text-warning`)
  - `.alert-info` (`border-accent-border bg-accent-soft text-accent`)

---

## 5. Reglas de Impresión (`@media print` — CU 28)

`globals.css` define `@media print` para garantizar que el **Orden de Mérito (CU 28)** se imprima nítido en papel blanco:

- Fuerza `html, body` a `background-color: #ffffff !important; color: #0f172a !important;`.
- Elimina sombras en `.panel` y `.table-shell` (`box-shadow: none !important`) y fija bordes `#cbd5e1` y texto `#0f172a`.
- Toda navegación de `ConsultorShell` lleva `print:hidden` y remueve el offset izquierdo al imprimir (`print:pl-0`).
- En `/orden-merito`, usar `hideHeaderOnPrint` en `ConsultorShell` y `print:hidden` en filtros, buscadores y alertas transitorias.

---

## 6. Contrato de `ConsultorShell` (`frontend/src/components/ConsultorShell.tsx`)

Todas las 7 rutas del consultor (`/dashboard`, `/candidatos`, `/puestos`, `/opciones`, `/preguntas`, `/evaluaciones`, `/orden-merito`) deben envolver su contenido en `ConsultorShell` y delegar en él:
- La verificación de sesión `CONSULTOR` y redirección a `/`.
- La barra lateral fija izquierda (`w-64` en `lg:`, `#0F1B2D`) con íconos SVG inline para los 7 módulos, barra lateral activa con acento `#1D4ED8` / `#3B82F6` sobre `#1B2A42` y texto `#F8FAFC`, perfil del consultor y botón `Cerrar sesión` al pie.
- El topbar móvil en `#0F1B2D` y drawer responsive con backdrop `bg-[#0F1B2D]/60`.
- El workspace luminoso `#F4F6FA` con barra superior limpia en `#FFFFFF` (`border-b border-border bg-surface`) para `title`, `description` y `actions`.
- El ocultamiento automático de la navegación en `@media print`.

```ts
export interface ConsultorShellProps {
  title?: string;
  description?: string;
  actions?: React.ReactNode;
  maxWidth?: "5xl" | "6xl" | "7xl";
  hideHeaderOnPrint?: boolean;
  children: React.ReactNode;
}
```

### Guía rápida de uso en páginas del consultor

- `title`: título principal de la vista (ej. `"Importar Candidatos"`).
- `description`: subtítulo breve de una línea.
- `actions`: botones o enlaces en el extremo derecho del encabezado (ej. `"+ Nueva Pregunta"` o `"Volver al panel"`).
- `maxWidth`: `"6xl"` por defecto; usar `"5xl"` en vistas centradas o `"7xl"` en tablas anchas.
- `hideHeaderOnPrint`: pasar `true` en `/orden-merito` para ocultar el encabezado de pantalla al imprimir.
- Si una página necesita `session.usuarioId` (por ejemplo, para registrar bajas lógicas o crear evaluaciones), continuar leyendo `const { session } = useAuth();` manteniendo intactas las llamadas a la API.

---

## 7. Vistas Independientes (sin `ConsultorShell`)

- **`/` (CU 01 Login):** Fondo refinado en Azul Noche Profundo (`#0F1B2D`) con grilla arquitectónica sutil (`bg-exec-grid`) y tarjeta central luminosa en `#FFFFFF` de alto contraste para acceso de Consultor y Candidato. Preserva los modos `SELECCION`, `CONSULTOR` y `CANDIDATO`, los `id` de campos y todas las validaciones.
- **`/cuestionario` (CU 26 Evaluación del Candidato):** Sala de evaluación luminosa y serena (`max-w-3xl` centrada sobre `#F4F6FA`, sin sidebar), barra superior sticky en `#FFFFFF` con borde `#E2E8F0` y temporizador `JetBrains Mono tabular-nums` (estado `danger` cuando restan 5 minutos o menos), barra de progreso `#1D4ED8` de `3px`, opciones radio en paneles `.panel` con borde `#1D4ED8` y fondo `#EFF6FF` al seleccionar, sin botón de retroceso entre bloques, y estados finales claros.


---

## 7. Soporte Dual Light / Dark (`ThemeToggle`)

- Todos los tokens de color en `tailwind.config.ts` leen variables CSS RGB (`rgb(var(--ch-*-rgb) / <alpha-value>)`) definidas en `globals.css` tanto para `:root` (Modo Claro por defecto) como para `html.dark` (Modo Oscuro).
- El componente `frontend/src/components/ThemeToggle.tsx` persiste la preferencia del usuario en `localStorage` (`ch_theme`: `"light"` | `"dark"`) y alterna la clase `dark` sobre `<html>`.
- `frontend/src/app/layout.tsx` incluye un script inline en `<head>` antes del primer render para evitar parpadeos al recargar en modo oscuro.
- Ubicación del selector: footer del sidebar y barra móvil (`ConsultorShell`), esquina superior derecha del Login (`/`) y header sticky de `/cuestionario`.
- En `@media print`, las variables se fuerzan automáticamente a modo claro para imprimir Orden de Mérito siempre sobre papel blanco.
