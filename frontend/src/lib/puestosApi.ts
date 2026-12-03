import { apiFetch } from "./api";

export interface EmpresaDTO {
  id: number;
  nombre: string;
}

export interface CompetenciaDTO {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  tipo: "TECNICA" | "ACTITUDINAL";
  activo: boolean;
}

export interface CompetenciaRequeridaInput {
  idCompetencia: number;
  puntajeMinimo: number;
}

export interface CompetenciaRequeridaDTO {
  id: number;
  idCompetencia: number;
  codigoCompetencia: string;
  nombreCompetencia: string;
  puntajeMinimo: number;
}

export interface PuestoDTO {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  idEmpresa: number;
  nombreEmpresa: string;
  activo: boolean;
  competencias: CompetenciaRequeridaDTO[];
}

export interface AltaPuestoPayload {
  codigo: string;
  nombre: string;
  descripcion: string;
  idEmpresa: number;
  competencias: CompetenciaRequeridaInput[];
}

export function listarEmpresas(): Promise<EmpresaDTO[]> {
  return apiFetch<EmpresaDTO[]>("/empresas");
}

export function listarCompetencias(): Promise<CompetenciaDTO[]> {
  return apiFetch<CompetenciaDTO[]>("/competencias");
}

export function listarPuestos(): Promise<PuestoDTO[]> {
  return apiFetch<PuestoDTO[]>("/puestos");
}

export function crearPuesto(payload: AltaPuestoPayload): Promise<PuestoDTO> {
  return apiFetch<PuestoDTO>("/puestos", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
