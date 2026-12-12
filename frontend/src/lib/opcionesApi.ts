import { apiFetch } from "./api";

export interface ItemOpcionDTO {
  id: number;
  orden: number;
  descripcion: string;
}

export interface GrupoOpcionDTO {
  id: number;
  nombre: string;
  descripcion: string;
  activo: boolean;
  items: ItemOpcionDTO[];
}

export interface ItemOpcionInput {
  orden: number;
  descripcion: string;
}

export interface AltaGrupoOpcionPayload {
  nombre: string;
  descripcion: string;
  items: ItemOpcionInput[];
}

export function buscarGruposOpciones(nombre?: string): Promise<GrupoOpcionDTO[]> {
  const query = nombre && nombre.trim() ? `?nombre=${encodeURIComponent(nombre.trim())}` : "";
  return apiFetch<GrupoOpcionDTO[]>(`/opciones-respuesta${query}`);
}

export function crearGrupoOpcion(payload: AltaGrupoOpcionPayload): Promise<GrupoOpcionDTO> {
  return apiFetch<GrupoOpcionDTO>("/opciones-respuesta", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
