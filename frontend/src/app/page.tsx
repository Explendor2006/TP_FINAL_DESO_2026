"use client";

import React, { useState } from "react";
import { useRouter } from "next/navigation";
import ThemeToggle from "@/components/ThemeToggle";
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
    <main className="bg-exec-grid relative flex min-h-screen flex-col items-center justify-center bg-sidebar px-4 py-10 sm:px-6">
      <div className="absolute right-4 top-4 sm:right-6 sm:top-6">
        <ThemeToggle variant="compact" />
      </div>
      <div className="w-full max-w-[440px]">
        {/* Executive brand header on Deep Night Blue */}
        <div className="mb-7 flex items-center justify-center gap-3">
          <span className="flex h-10 w-10 items-center justify-center rounded-md bg-accent font-mono text-sm font-semibold text-white shadow-md">
            CH
          </span>
          <div>
            <p className="font-display text-xl font-semibold leading-none text-sidebar-ink">
              Capit@l Humano
            </p>
            <p className="mt-1 text-xs text-sidebar-muted">
              Evaluación técnica y conductual para perfiles TIC
            </p>
          </div>
        </div>

        {/* Luminous white executive card */}
        <section className="overflow-hidden rounded-lg border border-border bg-surface text-ink shadow-[0_24px_60px_-15px_rgba(3,9,20,0.65)]">
          <div className="h-[3px] w-full bg-accent" aria-hidden="true" />

          <div className="p-6 sm:p-8">
            <div className="mb-6 border-b border-border pb-5">
              <div className="flex items-center justify-between gap-2">
                <h1 className="font-display text-xl font-semibold text-ink">
                  Evaluación de Perfiles
                </h1>
                <span className="badge-neutral font-mono">CU 01</span>
              </div>
              <p className="mt-1.5 text-sm text-muted">
                {tipoAcceso === "SELECCION" &&
                  "Seleccione el tipo de acceso para ingresar al sistema."}
                {tipoAcceso === "CONSULTOR" &&
                  "Ingrese sus credenciales de usuario consultor."}
                {tipoAcceso === "CANDIDATO" &&
                  "Ingrese su documento y la clave de acceso asignada."}
              </p>
            </div>

            {error && (
              <div
                role="alert"
                className="alert-error mb-5 flex items-start justify-between gap-3"
              >
                <div>
                  <p className="font-medium text-danger">Error de autenticación</p>
                  <p className="mt-0.5 text-xs leading-relaxed text-danger">
                    {error}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={cerrarError}
                  className="shrink-0 rounded border border-danger-border bg-surface px-2.5 py-1 text-xs font-medium text-danger transition-colors hover:bg-danger-soft"
                >
                  Cerrar
                </button>
              </div>
            )}

            {tipoAcceso === "SELECCION" && (
              <div>
                <div className="space-y-3">
                  <button
                    type="button"
                    onClick={() => cambiarModo("CONSULTOR")}
                    className="btn-primary w-full justify-between px-4 py-3"
                  >
                    <span>Ingresar como usuario consultor</span>
                    <svg
                      viewBox="0 0 20 20"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="1.7"
                      className="h-4 w-4 opacity-90"
                      aria-hidden="true"
                    >
                      <path
                        d="M10 3.5a3.5 3.5 0 1 1 0 7 3.5 3.5 0 0 1 0-7ZM4 16.5c0-2.5 2.7-4 6-4s6 1.5 6 4"
                        strokeLinecap="round"
                      />
                    </svg>
                  </button>
                  <button
                    type="button"
                    onClick={() => cambiarModo("CANDIDATO")}
                    className="btn-secondary w-full justify-between px-4 py-3"
                  >
                    <span>Realizar cuestionario</span>
                    <svg
                      viewBox="0 0 20 20"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="1.7"
                      className="h-4 w-4 text-muted"
                      aria-hidden="true"
                    >
                      <rect x="4" y="3" width="12" height="14" rx="1.5" />
                      <path d="M7.5 8h5M7.5 11.5h5" strokeLinecap="round" />
                    </svg>
                  </button>
                </div>

                <div className="mt-6 divide-y divide-border rounded-md border border-border bg-elevated">
                  <div className="px-3.5 py-3">
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-xs font-semibold text-ink">Consola de consultoría</p>
                      <span className="badge-accent font-mono">CONSULTOR</span>
                    </div>
                    <p className="mt-1 text-xs leading-relaxed text-muted">
                      Gestión de candidatos, puestos, banco de ítems, claves y órdenes de mérito.
                    </p>
                  </div>
                  <div className="px-3.5 py-3">
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-xs font-semibold text-ink">Sala de evaluación</p>
                      <span className="badge-neutral font-mono">CANDIDATO</span>
                    </div>
                    <p className="mt-1 text-xs leading-relaxed text-muted">
                      Acceso con documento y clave de ingreso asignada por el consultor.
                    </p>
                  </div>
                </div>
              </div>
            )}

            {tipoAcceso === "CONSULTOR" && (
              <form onSubmit={handleSubmitConsultor} className="space-y-4">
                <div>
                  <label htmlFor="usuario" className="label-field">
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
                    className="input-field font-mono uppercase tracking-wider"
                  />
                  <p className="mt-1.5 text-xs text-muted">
                    Máximo 15 caracteres (se convierte automáticamente a mayúsculas).
                  </p>
                </div>

                <div>
                  <label htmlFor="password" className="label-field">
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
                    className="input-field"
                  />
                </div>

                <div className="flex gap-3 pt-2">
                  <button
                    type="button"
                    onClick={() => cambiarModo("SELECCION")}
                    className="btn-secondary w-1/3"
                  >
                    Volver
                  </button>
                  <button
                    type="submit"
                    disabled={loading}
                    className="btn-primary w-2/3"
                  >
                    {loading ? "Validando..." : "Ingresar"}
                  </button>
                </div>
              </form>
            )}

            {tipoAcceso === "CANDIDATO" && (
              <form onSubmit={handleSubmitCandidato} className="space-y-4">
                <div>
                  <label htmlFor="tipoDocumento" className="label-field">
                    Tipo de documento
                  </label>
                  <select
                    id="tipoDocumento"
                    value={tipoDocumento}
                    onChange={(e) => setTipoDocumento(e.target.value as TipoDocumento)}
                    className="input-field"
                  >
                    {TIPOS_DOCUMENTO.map((tipo) => (
                      <option key={tipo} value={tipo}>
                        {tipo}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label htmlFor="nroDocumento" className="label-field">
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
                    className="input-field font-mono tabular-nums"
                  />
                </div>

                <div>
                  <label htmlFor="clave" className="label-field">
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
                    className="input-field font-mono"
                  />
                </div>

                <div className="flex gap-3 pt-2">
                  <button
                    type="button"
                    onClick={() => cambiarModo("SELECCION")}
                    className="btn-secondary w-1/3"
                  >
                    Volver
                  </button>
                  <button
                    type="submit"
                    disabled={loading}
                    className="btn-primary w-2/3"
                  >
                    {loading ? "Verificando..." : "Comenzar"}
                  </button>
                </div>
              </form>
            )}
          </div>
        </section>

        <p className="mt-6 text-center text-xs text-sidebar-muted">
          Plataforma de gestión de talento y evaluación de competencias
        </p>
      </div>
    </main>
  );
}
