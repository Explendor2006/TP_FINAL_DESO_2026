export interface ApiErrorPayload {
  timestamp?: string;
  status: number;
  error: string;
  message: string;
  details?: string[];
}

export class ApiError extends Error {
  status: number;
  details: string[];

  constructor(message: string, status: number, details: string[] = []) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.details = details;
  }
}

export interface AuthSession {
  rol: "CONSULTOR" | "CANDIDATO";
  usuarioId: number;
  identificador: string;
  nombre: string;
  apellido: string;
  detalle: string;
  idCuestionario: number | null;
}

export type TipoDocumento = "DNI" | "LE" | "LC" | "PP";

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080/api";

export async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {}),
    },
  });

  if (!response.ok) {
    let payload: ApiErrorPayload | null = null;
    try {
      payload = (await response.json()) as ApiErrorPayload;
    } catch {
      payload = null;
    }
    throw new ApiError(
      payload?.message ?? "Error al comunicarse con el servidor",
      response.status,
      payload?.details ?? []
    );
  }

  return (await response.json()) as T;
}

export function loginConsultor(usuario: string, password: string): Promise<AuthSession> {
  return apiFetch<AuthSession>("/auth/consultor", {
    method: "POST",
    body: JSON.stringify({ usuario, password }),
  });
}

export function loginCandidato(
  tipoDocumento: TipoDocumento,
  nroDocumento: string,
  clave: string
): Promise<AuthSession> {
  return apiFetch<AuthSession>("/auth/candidato", {
    method: "POST",
    body: JSON.stringify({ tipoDocumento, nroDocumento, clave }),
  });
}
