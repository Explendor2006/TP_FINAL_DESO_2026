import { ApiError, apiFetch } from "./api";
import type { CandidatoDTO } from "./candidatosApi";
import type { CompetenciaRequeridaDTO } from "./puestosApi";

export interface CandidatoBloqueadoDTO {
  idCandidato: number;
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  estadoCuestionario: string;
}

export interface ValidacionCandidatosDTO {
  validos: boolean;
  mensaje: string;
  candidatosConCuestionarioActivo: CandidatoBloqueadoDTO[];
}

export interface ValidacionCompetenciasDTO {
  idPerfil: number;
  codigoPerfil: string;
  nombrePerfil: string;
  nombreEmpresa: string;
  evaluable: boolean;
  mensaje: string;
  competenciasRequeridas: CompetenciaRequeridaDTO[];
  competenciasNoEvaluables: string[];
}

export interface CandidatoClaveDTO {
  idCandidato: number;
  idCuestionario: number;
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  claveIngreso: string;
  estado: string;
}

export interface EvaluacionDTO {
  idEvaluacion: number;
  nroEvaluacion: string;
  idPerfil: number;
  codigoPerfil: string;
  nombrePerfil: string;
  nombreEmpresa: string;
  fechaCreacion: string;
  nombreArchivoSugerido: string;
  candidatos: CandidatoClaveDTO[];
}

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080/api";

export function buscarCandidatosEvaluacion(filtros: {
  apellido?: string;
  nombre?: string;
  nroCandidato?: string;
}): Promise<CandidatoDTO[]> {
  const params = new URLSearchParams();
  if (filtros.apellido?.trim()) params.set("apellido", filtros.apellido.trim());
  if (filtros.nombre?.trim()) params.set("nombre", filtros.nombre.trim());
  if (filtros.nroCandidato?.trim()) params.set("nroCandidato", filtros.nroCandidato.trim());
  const qs = params.toString();
  return apiFetch<CandidatoDTO[]>(qs ? `/candidatos?${qs}` : "/candidatos");
}

export function validarCandidatos(idsCandidatos: number[]): Promise<ValidacionCandidatosDTO> {
  return apiFetch<ValidacionCandidatosDTO>("/evaluaciones/validar-candidatos", {
    method: "POST",
    body: JSON.stringify({ idsCandidatos }),
  });
}

export function validarCompetenciasPuesto(idPerfil: number): Promise<ValidacionCompetenciasDTO> {
  return apiFetch<ValidacionCompetenciasDTO>(`/evaluaciones/puestos/${idPerfil}/validar-competencias`);
}

export function iniciarEvaluacion(payload: {
  idPerfil: number;
  idConsultor: number;
  idsCandidatos: number[];
}): Promise<EvaluacionDTO> {
  return apiFetch<EvaluacionDTO>("/evaluaciones", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function descargarExcelEvaluacion(
  idEvaluacion: number,
  nombreArchivoSugerido: string
): Promise<void> {
  const response = await fetch(`${API_BASE_URL}/evaluaciones/${idEvaluacion}/exportar-excel`);
  if (!response.ok) {
    throw new ApiError("No se pudo exportar el archivo Excel de claves", response.status);
  }
  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = nombreArchivoSugerido || `evaluacion-${idEvaluacion}.xls`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
