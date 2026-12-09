"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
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
  const router = useRouter();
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

  useEffect(() => {
    if (hydrated && (!session || session.rol !== "CONSULTOR")) {
      router.replace("/");
    }
  }, [hydrated, session, router]);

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
              CU 24 y CU 29 — Opciones de Respuesta
            </h1>
            <p className="text-xs text-slate-500">
              Gestión y alta de plantillas reutilizables de opciones de respuesta
            </p>
          </div>
          <Link
            href="/dashboard"
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
          >
            Volver al panel
          </Link>
        </div>
      </header>

      <main className="mx-auto grid max-w-6xl gap-6 px-6 py-8 lg:grid-cols-5">
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm lg:col-span-2">
          <h2 className="text-base font-semibold text-slate-800">
            Nuevo Grupo de Opciones (CU 29)
          </h2>
          <p className="mt-1 text-xs text-slate-500">
            Defina el nombre, descripción e ítems con orden consecutivo desde 1.
          </p>

          {errores.length > 0 && (
            <div className="mt-4 rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700">
              <p className="font-semibold">Revise los siguientes errores:</p>
              <ul className="mt-1 list-disc pl-4">
                {errores.map((e, i) => (
                  <li key={i}>{e}</li>
                ))}
              </ul>
            </div>
          )}

          {mensajeExito && (
            <div className="mt-4 rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-xs font-medium text-emerald-800">
              {mensajeExito}
            </div>
          )}

          <form onSubmit={handleCrear} className="mt-4 space-y-4">
            <div>
              <label className="block text-xs font-medium text-slate-700">
                Nombre *
              </label>
              <input
                type="text"
                maxLength={150}
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                placeholder="Ej. ESCALA LIKERT 5"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-700">
                Descripción *
              </label>
              <textarea
                rows={2}
                value={descripcion}
                onChange={(e) => setDescripcion(e.target.value)}
                placeholder="Descripción de la plantilla de opciones"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>

            <div>
              <div className="flex items-center justify-between">
                <label className="block text-xs font-medium text-slate-700">
                  Ítems ordenados *
                </label>
                <button
                  type="button"
                  onClick={agregarItem}
                  className="text-xs font-semibold text-indigo-600 hover:text-indigo-800"
                >
                  + Agregar ítem
                </button>
              </div>

              <div className="mt-2 space-y-2">
                {items.map((it, idx) => (
                  <div key={idx} className="flex items-center gap-2">
                    <input
                      type="number"
                      min={1}
                      value={it.orden}
                      onChange={(e) => actualizarItem(idx, "orden", e.target.value)}
                      className="w-16 rounded-lg border border-slate-300 px-2 py-1.5 text-center text-sm"
                      title="Orden de visualización"
                    />
                    <input
                      type="text"
                      maxLength={255}
                      value={it.descripcion}
                      onChange={(e) =>
                        actualizarItem(idx, "descripcion", e.target.value)
                      }
                      placeholder={`Descripción opción ${idx + 1}`}
                      className="flex-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm"
                    />
                    <button
                      type="button"
                      onClick={() => quitarItem(idx)}
                      disabled={items.length <= 1}
                      className="rounded-lg border border-slate-200 px-2 py-1.5 text-xs text-slate-500 hover:bg-slate-100 disabled:opacity-40"
                    >
                      ✕
                    </button>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex gap-2 pt-2">
              <button
                type="submit"
                disabled={guardando}
                className="flex-1 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
              >
                {guardando ? "Guardando..." : "Crear Grupo"}
              </button>
              <button
                type="button"
                onClick={limpiarFormulario}
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
              >
                Limpiar
              </button>
            </div>
          </form>
        </section>

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm lg:col-span-3">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="text-base font-semibold text-slate-800">
                Catálogo de Opciones (CU 24)
              </h2>
              <p className="text-xs text-slate-500">
                Búsqueda por nombre con criterio &ldquo;contiene&rdquo;.
              </p>
            </div>
            <form onSubmit={handleBuscar} className="flex gap-2">
              <input
                type="text"
                value={filtroNombre}
                onChange={(e) => setFiltroNombre(e.target.value)}
                placeholder="Buscar por nombre..."
                className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm focus:border-indigo-500 focus:outline-none"
              />
              <button
                type="submit"
                className="rounded-lg bg-slate-800 px-3 py-1.5 text-sm font-medium text-white hover:bg-slate-900"
              >
                Buscar
              </button>
            </form>
          </div>

          <div className="mt-4 space-y-3">
            {cargandoLista ? (
              <p className="py-8 text-center text-sm text-slate-500">
                Cargando grupos de opciones...
              </p>
            ) : grupos.length === 0 ? (
              <p className="py-8 text-center text-sm text-slate-500">
                No se encontraron grupos de opciones para el criterio ingresado.
              </p>
            ) : (
              grupos.map((g) => (
                <div
                  key={g.id}
                  className="rounded-lg border border-slate-200 p-4 hover:border-indigo-200"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h3 className="text-sm font-semibold text-slate-900">
                        {g.nombre}
                      </h3>
                      <p className="text-xs text-slate-600">{g.descripcion}</p>
                    </div>
                    <span className="rounded bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-700">
                      {g.items.length} ítems
                    </span>
                  </div>
                  <div className="mt-3 flex flex-wrap gap-2">
                    {g.items.map((it) => (
                      <span
                        key={it.id}
                        className="rounded-md border border-slate-200 bg-slate-50 px-2.5 py-1 text-xs text-slate-700"
                      >
                        <strong className="text-indigo-700">{it.orden}.</strong>{" "}
                        {it.descripcion}
                      </span>
                    ))}
                  </div>
                </div>
              ))
            )}
          </div>
        </section>
      </main>
    </div>
  );
}
