"use client";

import React, { useEffect, useState } from "react";
import { ConsultorShell } from "@/components/ConsultorShell";
import { ApiError } from "@/lib/api";
import {
  buscarGruposOpciones,
  crearGrupoOpcion,
  type GrupoOpcionDTO,
} from "@/lib/opcionesApi";
import { useAuth } from "@/context/AuthContext";

interface ItemFila {
  orden: string;
  descripcion: string;
}

export default function OpcionesRespuestaPage() {
  const { session, hydrated } = useAuth();

  const [filtroNombre, setFiltroNombre] = useState("");
  const [grupos, setGrupos] = useState<GrupoOpcionDTO[]>([]);
  const [cargandoLista, setCargandoLista] = useState(true);

  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [items, setItems] = useState<ItemFila[]>([
    { orden: "1", descripcion: "" },
    { orden: "2", descripcion: "" },
  ]);

  const [errores, setErrores] = useState<string[]>([]);
  const [guardando, setGuardando] = useState(false);
  const [mensajeExito, setMensajeExito] = useState<string | null>(null);

  const cargarGrupos = async (nombreFiltro?: string) => {
    setCargandoLista(true);
    try {
      const lista = await buscarGruposOpciones(nombreFiltro);
      setGrupos(lista);
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : "No se pudieron cargar los grupos de opciones de respuesta";
      setErrores([msg]);
    } finally {
      setCargandoLista(false);
    }
  };

  useEffect(() => {
    if (hydrated && session?.rol === "CONSULTOR") {
      void cargarGrupos();
    }
  }, [hydrated, session]);

  const agregarItem = () => {
    setItems((prev) => [
      ...prev,
      { orden: String(prev.length + 1), descripcion: "" },
    ]);
  };

  const quitarItem = (idx: number) => {
    setItems((prev) => {
      if (prev.length <= 1) return prev;
      const filtrados = prev.filter((_, i) => i !== idx);
      return filtrados.map((it, i) => ({ ...it, orden: String(i + 1) }));
    });
  };

  const actualizarItem = (idx: number, campo: keyof ItemFila, valor: string) => {
    setItems((prev) =>
      prev.map((it, i) => (i === idx ? { ...it, [campo]: valor } : it))
    );
  };

  const limpiarFormulario = () => {
    setNombre("");
    setDescripcion("");
    setItems([
      { orden: "1", descripcion: "" },
      { orden: "2", descripcion: "" },
    ]);
    setErrores([]);
  };

  const handleBuscar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrores([]);
    await cargarGrupos(filtroNombre);
  };

  const handleCrear = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrores([]);
    setMensajeExito(null);

    const errs: string[] = [];
    if (!nombre.trim()) errs.push("El nombre del grupo es obligatorio");
    if (!descripcion.trim()) errs.push("La descripción del grupo es obligatoria");
    if (items.length === 0) {
      errs.push("Debe agregar al menos un ítem de opción");
    } else {
      const ordenes = new Set<number>();
      const descripciones = new Set<string>();
      items.forEach((it, idx) => {
        const ord = Number(it.orden);
        if (!Number.isInteger(ord) || ord < 1) {
          errs.push(`El orden del ítem #${idx + 1} debe ser un entero mayor o igual a 1`);
        } else if (ordenes.has(ord)) {
          errs.push(`El orden ${ord} está repetido`);
        } else {
          ordenes.add(ord);
        }

        const descNorm = it.descripcion.trim().toUpperCase();
        if (!descNorm) {
          errs.push(`La descripción del ítem #${idx + 1} es obligatoria`);
        } else if (descripciones.has(descNorm)) {
          errs.push(`La descripción "${descNorm}" está repetida en el grupo`);
        } else {
          descripciones.add(descNorm);
        }
      });

      for (let esperado = 1; esperado <= items.length; esperado++) {
        if (!ordenes.has(esperado)) {
          errs.push("Los órdenes de visualización deben ser consecutivos (1, 2, 3...)");
          break;
        }
      }
    }

    if (errs.length > 0) {
      setErrores(errs);
      return;
    }

    setGuardando(true);
    try {
      const creado = await crearGrupoOpcion({
        nombre: nombre.trim(),
        descripcion: descripcion.trim(),
        items: items.map((it) => ({
          orden: Number(it.orden),
          descripcion: it.descripcion.trim(),
        })),
      });
      setMensajeExito(`Grupo "${creado.nombre}" creado correctamente.`);
      limpiarFormulario();
      await cargarGrupos(filtroNombre);
    } catch (err) {
      if (err instanceof ApiError) {
        setErrores(err.details.length > 0 ? err.details : [err.message]);
      } else {
        setErrores(["No se pudo registrar el grupo de opciones"]);
      }
    } finally {
      setGuardando(false);
    }
  };

  return (
    <ConsultorShell
      title="Opciones de respuesta"
      description="Creación y consulta de plantillas reutilizables de opciones para preguntas"
      maxWidth="6xl"
    >
      <div className="grid gap-6 lg:grid-cols-12">
        <section className="panel p-6 lg:col-span-5">
          <div className="flex items-start justify-between gap-3">
            <div>
              <h2 className="font-display text-base font-semibold text-ink">
                Nuevo grupo de opciones
              </h2>
              <p className="mt-1 text-xs text-muted">
                Definí nombre, descripción e ítems con orden consecutivo desde 1.
              </p>
            </div>
            <span className="badge-neutral shrink-0 font-mono">CU 29</span>
          </div>

          {errores.length > 0 && (
            <div className="alert-error mt-4 text-xs">
              <p className="font-semibold">Revisá los siguientes errores:</p>
              <ul className="mt-1.5 list-disc space-y-0.5 pl-4">
                {errores.map((e, i) => (
                  <li key={i}>{e}</li>
                ))}
              </ul>
            </div>
          )}

          {mensajeExito && (
            <div className="alert-success mt-4 text-xs font-medium">
              {mensajeExito}
            </div>
          )}

          <form onSubmit={handleCrear} className="mt-5 space-y-4">
            <div>
              <label htmlFor="grupo-nombre" className="label-field">
                Nombre *
              </label>
              <input
                id="grupo-nombre"
                type="text"
                maxLength={150}
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                placeholder="Ej. ESCALA LIKERT 5"
                className="input-field"
              />
            </div>

            <div>
              <label htmlFor="grupo-descripcion" className="label-field">
                Descripción *
              </label>
              <textarea
                id="grupo-descripcion"
                rows={2}
                value={descripcion}
                onChange={(e) => setDescripcion(e.target.value)}
                placeholder="Descripción de la plantilla de opciones"
                className="input-field resize-y"
              />
            </div>

            <div>
              <div className="mb-2 flex items-center justify-between gap-2">
                <label className="text-sm font-medium text-ink">
                  Ítems ordenados *
                </label>
                <button
                  type="button"
                  onClick={agregarItem}
                  className="btn-secondary px-2.5 py-1 text-xs"
                >
                  + Agregar ítem
                </button>
              </div>

              <div className="space-y-2">
                {items.map((it, idx) => (
                  <div key={idx} className="flex items-center gap-2">
                    <input
                      type="number"
                      min={1}
                      value={it.orden}
                      onChange={(e) => actualizarItem(idx, "orden", e.target.value)}
                      className="input-field w-16 px-2 py-1.5 text-center font-mono tabular-nums"
                      title="Orden de visualización"
                      aria-label={`Orden del ítem ${idx + 1}`}
                    />
                    <input
                      type="text"
                      maxLength={255}
                      value={it.descripcion}
                      onChange={(e) =>
                        actualizarItem(idx, "descripcion", e.target.value)
                      }
                      placeholder={`Descripción opción ${idx + 1}`}
                      className="input-field flex-1 py-1.5"
                      aria-label={`Descripción del ítem ${idx + 1}`}
                    />
                    <button
                      type="button"
                      onClick={() => quitarItem(idx)}
                      disabled={items.length <= 1}
                      aria-label={`Quitar ítem ${idx + 1}`}
                      className="btn-danger-outline px-2.5 py-1.5 text-xs"
                    >
                      ✕
                    </button>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex gap-2.5 border-t border-border pt-4">
              <button
                type="submit"
                disabled={guardando}
                className="btn-primary flex-1"
              >
                {guardando ? "Guardando..." : "Crear grupo"}
              </button>
              <button
                type="button"
                onClick={limpiarFormulario}
                className="btn-secondary"
              >
                Limpiar
              </button>
            </div>
          </form>
        </section>

        <section className="panel overflow-hidden lg:col-span-7">
          <div className="flex flex-col gap-3 border-b border-border px-6 py-5 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <div className="flex items-center gap-2">
                <h2 className="font-display text-base font-semibold text-ink">
                  Catálogo de opciones
                </h2>
                <span className="badge-neutral font-mono">CU 24</span>
              </div>
              <p className="mt-1 text-xs text-muted">
                Búsqueda por nombre con criterio &ldquo;contiene&rdquo;.
              </p>
            </div>

            <form onSubmit={handleBuscar} className="flex gap-2">
              <input
                type="text"
                value={filtroNombre}
                onChange={(e) => setFiltroNombre(e.target.value)}
                placeholder="Buscar por nombre..."
                aria-label="Buscar grupo por nombre"
                className="input-field py-1.5 sm:w-52"
              />
              <button type="submit" className="btn-secondary shrink-0 py-1.5">
                Buscar
              </button>
            </form>
          </div>

          {cargandoLista ? (
            <p className="px-6 py-12 text-center text-sm text-muted">
              Cargando grupos de opciones...
            </p>
          ) : grupos.length === 0 ? (
            <p className="px-6 py-12 text-center text-sm text-muted">
              No se encontraron grupos de opciones para el criterio ingresado.
            </p>
          ) : (
            <div className="divide-y divide-border">
              {grupos.map((g) => (
                <div
                  key={g.id}
                  className="px-6 py-4 transition-colors hover:bg-elevated/85"
                >
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <h3 className="text-sm font-semibold text-ink">
                        {g.nombre}
                      </h3>
                      <p className="mt-0.5 text-xs text-muted">{g.descripcion}</p>
                    </div>
                    <span className="badge-neutral shrink-0 font-mono tabular-nums">
                      {g.items.length} {g.items.length === 1 ? "ítem" : "ítems"}
                    </span>
                  </div>
                  <div className="mt-3 flex flex-wrap gap-2">
                    {g.items.map((it) => (
                      <span
                        key={it.id}
                        className="inline-flex items-center gap-1.5 rounded-md border border-border-strong bg-elevated px-2.5 py-1 text-xs text-ink"
                      >
                        <span className="font-mono text-[11px] font-semibold tabular-nums text-accent">
                          {it.orden}.
                        </span>
                        <span>{it.descripcion}</span>
                      </span>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </ConsultorShell>
  );
}
