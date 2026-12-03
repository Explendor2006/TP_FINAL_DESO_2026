"use client";

import React, { useState } from "react";
import { useRouter } from "next/navigation";
import {
  ApiError,
  loginCandidato,
  loginConsultor,
  type TipoDocumento,
} from "@/lib/api";
import { useAuth } from "@/context/AuthContext";

type TipoAcceso = "SELECCION" | "CONSULTOR" | "CANDIDATO";

const TIPOS_DOCUMENTO: TipoDocumento[] = ["DNI", "LE", "LC", "PP"];

export default function LoginPage() {
  const router = useRouter();
  const { setSession } = useAuth();

  const [tipoAcceso, setTipoAcceso] = useState<TipoAcceso>("SELECCION");
  const [usuario, setUsuario] = useState("");
  const [password, setPassword] = useState("");

  const [tipoDocumento, setTipoDocumento] = useState<TipoDocumento>("DNI");
  const [nroDocumento, setNroDocumento] = useState("");
  const [clave, setClave] = useState("");

  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const limpiarCampos = () => {
    setUsuario("");
    setPassword("");
    setNroDocumento("");
    setClave("");
  };

  const cambiarModo = (modo: TipoAcceso) => {
    setError(null);
    limpiarCampos();
    setTipoAcceso(modo);
  };

  const cerrarError = () => {
    setError(null);
    limpiarCampos();
  };

  const handleSubmitConsultor = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const session = await loginConsultor(usuario.trim().toUpperCase(), password);
      setSession(session);
      router.push("/dashboard");
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : "No se pudo conectar con el servidor de autenticación";
      setError(msg);
      limpiarCampos();
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitCandidato = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const session = await loginCandidato(tipoDocumento, nroDocumento.trim(), clave.trim());
      setSession(session);
      router.push("/cuestionario");
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : "No se pudo conectar con el servidor de autenticación";
      setError(msg);
      limpiarCampos();
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="flex min-h-screen items-center justify-center bg-gradient-to-br from-slate-900 via-slate-800 to-indigo-950 p-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-2xl">
        <div className="mb-6 text-center">
          <span className="inline-block rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold uppercase tracking-wider text-indigo-700">
            Capit@l Humano — CU 01
          </span>
          <h1 className="mt-3 text-2xl font-bold text-slate-900">
            Evaluación de Perfiles
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Seleccione el tipo de acceso para ingresar al sistema
          </p>
        </div>

        {error && (
          <div
            role="alert"
            className="mb-5 flex items-start justify-between gap-3 rounded-lg border border-red-200 bg-red-50 p-3.5 text-sm text-red-800"
          >
            <div>
              <p className="font-semibold">Error de autenticación</p>
              <p className="mt-0.5">{error}</p>
            </div>
            <button
              type="button"
              onClick={cerrarError}
              className="shrink-0 rounded px-2 py-1 text-xs font-medium text-red-700 hover:bg-red-100"
            >
              Cerrar
            </button>
          </div>
        )}

        {tipoAcceso === "SELECCION" && (
          <div className="space-y-3">
            <button
              type="button"
              onClick={() => cambiarModo("CONSULTOR")}
              className="w-full rounded-xl border border-indigo-600 bg-indigo-600 px-4 py-3 text-sm font-semibold text-white transition hover:bg-indigo-700"
            >
              Ingresar como usuario consultor
            </button>
            <button
              type="button"
              onClick={() => cambiarModo("CANDIDATO")}
              className="w-full rounded-xl border border-slate-300 bg-white px-4 py-3 text-sm font-semibold text-slate-800 transition hover:bg-slate-50"
            >
              Realizar cuestionario
            </button>
          </div>
        )}

        {tipoAcceso === "CONSULTOR" && (
          <form onSubmit={handleSubmitConsultor} className="space-y-4">
            <div>
              <label
                htmlFor="usuario"
                className="block text-sm font-medium text-slate-700"
              >
                Nombre de usuario
              </label>
              <input
                id="usuario"
                type="text"
                required
                maxLength={15}
                value={usuario}
                onChange={(e) => setUsuario(e.target.value.toUpperCase())}
                placeholder="EJ: ADMIN"
                autoComplete="username"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm uppercase tracking-wide text-slate-900 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              />
              <p className="mt-1 text-xs text-slate-500">
                Máximo 15 caracteres (se convierte automáticamente a mayúsculas).
              </p>
            </div>

            <div>
              <label
                htmlFor="password"
                className="block text-sm font-medium text-slate-700"
              >
                Contraseña
              </label>
              <input
                id="password"
                type="password"
                required
                maxLength={20}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                autoComplete="current-password"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              />
            </div>

            <div className="flex gap-3 pt-2">
              <button
                type="button"
                onClick={() => cambiarModo("SELECCION")}
                className="w-1/3 rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Volver
              </button>
              <button
                type="submit"
                disabled={loading}
                className="w-2/3 rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:opacity-60"
              >
                {loading ? "Validando..." : "Ingresar"}
              </button>
            </div>
          </form>
        )}

        {tipoAcceso === "CANDIDATO" && (
          <form onSubmit={handleSubmitCandidato} className="space-y-4">
            <div>
              <label
                htmlFor="tipoDocumento"
                className="block text-sm font-medium text-slate-700"
              >
                Tipo de documento
              </label>
              <select
                id="tipoDocumento"
                value={tipoDocumento}
                onChange={(e) => setTipoDocumento(e.target.value as TipoDocumento)}
                className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              >
                {TIPOS_DOCUMENTO.map((tipo) => (
                  <option key={tipo} value={tipo}>
                    {tipo}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label
                htmlFor="nroDocumento"
                className="block text-sm font-medium text-slate-700"
              >
                Número de documento
              </label>
              <input
                id="nroDocumento"
                type="text"
                required
                maxLength={30}
                value={nroDocumento}
                onChange={(e) => setNroDocumento(e.target.value)}
                placeholder="Ej: 35111222"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              />
            </div>

            <div>
              <label
                htmlFor="clave"
                className="block text-sm font-medium text-slate-700"
              >
                Clave de ingreso
              </label>
              <input
                id="clave"
                type="password"
                required
                maxLength={20}
                value={clave}
                onChange={(e) => setClave(e.target.value)}
                placeholder="••••••••"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
              />
            </div>

            <div className="flex gap-3 pt-2">
              <button
                type="button"
                onClick={() => cambiarModo("SELECCION")}
                className="w-1/3 rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Volver
              </button>
              <button
                type="submit"
                disabled={loading}
                className="w-2/3 rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:opacity-60"
              >
                {loading ? "Verificando..." : "Comenzar"}
              </button>
            </div>
          </form>
        )}
      </div>
    </main>
  );
}
