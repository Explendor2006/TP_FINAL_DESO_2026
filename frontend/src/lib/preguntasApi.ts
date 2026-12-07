import { ApiError, apiFetch, type ApiErrorPayload } from "./api";
import type { CompetenciaDTO } from "./puestosApi";

export type TipoPregunta = "SINGLE_CHOICE" | "MULTIPLE_CHOICE";

export interface FactorDTO {
  id: number;
  idCompetencia: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  orden: number;
  activo: boolean;
}

export interface OpcionPreguntaDTO {
  id: number;
  orden: number;
  texto: string;
  puntaje: number;
}

export interface PreguntaDTO {
  id: number;
  idFactor: number;
  factorNombre: string | null;
  idCompetencia: number | null;
  competenciaNombre: string | null;
  idGrupoOpcion: number | null;
  grupoOpcionNombre: string | null;
  nombre: string;
  enunciado: string;
  descripcion: string | null;
  tipo: TipoPregunta;
  activa: boolean;
  opciones: OpcionPreguntaDTO[];
}

export interface PonderacionInput {
  orden: number;
  puntaje: number;
}

export interface AltaPreguntaPayload {
  idFactor: number;
  idGrupoOpcion: number;
  nombre: string;
  enunciado: string;
  descripcion?: string;
  tipo: TipoPregunta;
  ponderaciones: PonderacionInput[];
}

export interface ModificarPreguntaPayload {
  idGrupoOpcion: number;
  nombre: string;
  enunciado: string;
  descripcion?: string;
  tipo: TipoPregunta;
  ponderaciones: PonderacionInput[];
}

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080/api";

export function listarCompetenciasActivas(): Promise<CompetenciaDTO[]> {
  return apiFetch<CompetenciaDTO[]>("/competencias");
}

export function listarFactoresDeCompetencia(idCompetencia: number): Promise<FactorDTO[]> {
  return apiFetch<FactorDTO[]>(`/competencias/${idCompetencia}/factores`);
}

export function buscarPreguntas(filtros?: {
  competencia?: string;
  factor?: string;
  nombre?: string;
}): Promise<PreguntaDTO[]> {
  const params = new URLSearchParams();
  if (filtros?.competencia?.trim()) params.set("competencia", filtros.competencia.trim());
  if (filtros?.factor?.trim()) params.set("factor", filtros.factor.trim());
  if (filtros?.nombre?.trim()) params.set("nombre", filtros.nombre.trim());
  const qs = params.toString();
  return apiFetch<PreguntaDTO[]>(`/preguntas${qs ? `?${qs}` : ""}`);
}

export function crearPregunta(payload: AltaPreguntaPayload): Promise<PreguntaDTO> {
  return apiFetch<PreguntaDTO>("/preguntas", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export function modificarPregunta(
  id: number,
  payload: ModificarPreguntaPayload
): Promise<PreguntaDTO> {
  return apiFetch<PreguntaDTO>(`/preguntas/${id}`, {
    method: "PUT",
    body: JSON.stringify(payload),
  });
}

export async function eliminarPregunta(id: number, idUsuario?: number): Promise<void> {
  const query = idUsuario ? `?idUsuario=${idUsuario}` : "";
  const response = await fetch(`${API_BASE_URL}/preguntas/${id}${query}`, {
    method: "DELETE",
  });

  if (!response.ok) {
    let payload: ApiErrorPayload | null = null;
    try {
      payload = (await response.json()) as ApiErrorPayload;
    } catch {
      payload = null;
    }
    throw new ApiError(
      payload?.message ?? "No se pudo dar de baja la pregunta",
      response.status,
      payload?.details ?? []
    );
  }
}
