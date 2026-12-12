import { apiFetch } from "./api";

export interface PuestoResumenOrdenMeritoDTO {
  idPerfil: number;
  codigo: string;
  nombre: string;
  nombreEmpresa: string;
  cantidadEvaluaciones: number;
  cantidadCandidatos: number;
  evaluacionesCompletas: number;
}

export interface EvaluacionResumenDTO {
  idEvaluacion: number;
  nroEvaluacion: string;
  fechaCreacion: string;
  cantidadCandidatos: number;
  evaluacionesCompletas: number;
}

export interface CandidatoOrdenMeritoDTO {
  posicion: number | null;
  idCandidato: number;
  idCuestionario: number;
  nroEvaluacion: string;
  tipoDocumento: string;
  nroDocumento: string;
  apellido: string;
  nombre: string;
  estado: string;
  puntajeObtenido: number | null;
  porcentajeLogroPromedio: number | null;
  alcanzaMinimos: boolean;
  fechaInicio: string | null;
  fechaFin: string | null;
  fechaUltimoIngreso: string | null;
  cantidadAccesos: number;
}

export interface OrdenMeritoDTO {
  idPerfil: number;
  codigoPerfil: string;
  nombrePerfil: string;
  nombreEmpresa: string;
  fechaEmision: string;
  evaluacionesIncluidas: string;
  criterioOrdenamiento: string;
  descripcionCriterio: string;
  ordenDeMerito: CandidatoOrdenMeritoDTO[];
  completosSinMinimos: CandidatoOrdenMeritoDTO[];
  otrosEstados: CandidatoOrdenMeritoDTO[];
}

export type CriterioOrdenMerito = "PUNTAJE_TOTAL" | "PORCENTAJE_LOGRO";

export function buscarPuestosOrdenMerito(filtros: {
  codigo?: string;
  nombre?: string;
  empresa?: string;
}): Promise<PuestoResumenOrdenMeritoDTO[]> {
  const params = new URLSearchParams();
  if (filtros.codigo?.trim()) params.set("codigo", filtros.codigo.trim());
  if (filtros.nombre?.trim()) params.set("nombre", filtros.nombre.trim());
  if (filtros.empresa?.trim()) params.set("empresa", filtros.empresa.trim());
  const qs = params.toString();
  return apiFetch<PuestoResumenOrdenMeritoDTO[]>(
    qs ? `/reportes/puestos?${qs}` : "/reportes/puestos"
  );
}

export function obtenerEvaluacionesPuesto(idPerfil: number): Promise<EvaluacionResumenDTO[]> {
  return apiFetch<EvaluacionResumenDTO[]>(`/reportes/puestos/${idPerfil}/evaluaciones`);
}

export function emitirOrdenMerito(
  idPerfil: number,
  idsEvaluaciones: number[],
  criterio: CriterioOrdenMerito = "PUNTAJE_TOTAL"
): Promise<OrdenMeritoDTO> {
  const params = new URLSearchParams();
  params.set("idPerfil", String(idPerfil));
  params.set("criterio", criterio);
  idsEvaluaciones.forEach((id) => params.append("idsEvaluaciones", String(id)));
  return apiFetch<OrdenMeritoDTO>(`/reportes/orden-merito?${params.toString()}`);
}
