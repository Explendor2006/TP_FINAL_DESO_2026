import { ApiError, apiFetch, type ApiErrorPayload, type TipoDocumento } from "./api";

export interface CandidatoDTO {
  id: number;
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: TipoDocumento;
  nroDocumento: string;
  fechaNacimiento: string;
  genero: string;
  nacionalidad: string;
  email: string;
  escolaridad: string;
  eliminado: boolean;
}

export interface ImportacionCandidatosDTO {
  creados: number;
  actualizados: number;
  eliminados: number;
  totalProcesados: number;
}

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080/api";

export function listarCandidatos(): Promise<CandidatoDTO[]> {
  return apiFetch<CandidatoDTO[]>("/candidatos");
}

export async function importarCandidatosCSV(
  archivo: File
): Promise<ImportacionCandidatosDTO> {
  const formData = new FormData();
  formData.append("archivo", archivo);

  const response = await fetch(`${API_BASE_URL}/candidatos/importar`, {
    method: "POST",
    body: formData,
  });

  if (!response.ok) {
    let payload: ApiErrorPayload | null = null;
    try {
      payload = (await response.json()) as ApiErrorPayload;
    } catch {
      payload = null;
    }
    throw new ApiError(
      payload?.message ?? "No se pudo importar el archivo CSV",
      response.status,
      payload?.details ?? []
    );
  }

  return (await response.json()) as ImportacionCandidatosDTO;
}
