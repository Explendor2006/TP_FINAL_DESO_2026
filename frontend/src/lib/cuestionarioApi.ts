import { apiFetch } from "./api";

export interface OpcionBloqueDTO {
  idOpcion: number;
  orden: number;
  texto: string;
}

export interface PreguntaBloqueDTO {
  idPregunta: number;
  orden: number;
  nombre: string;
  enunciado: string;
  descripcion: string;
  opciones: OpcionBloqueDTO[];
}

export interface BloqueDTO {
  idBloque: number;
  numero: number;
  preguntas: PreguntaBloqueDTO[];
}

export interface CuestionarioEstadoDTO {
  idCuestionario: number;
  estado: "ACTIVO" | "EN_PROCESO" | "COMPLETO" | "INCOMPLETO" | "SIN_CONTESTAR";
  puedeContinuar: boolean;
  mensaje: string;
  instrucciones: string | null;
  nombrePuesto: string;
  nombreEmpresa: string;
  tiempoMaximoMinutos: number;
  tiempoRestanteSegundos: number;
  cantidadAccesos: number;
  cantidadMaximaAccesos: number;
  fechaInicio: string | null;
  fechaFin: string | null;
  numeroBloqueActual: number | null;
  totalBloques: number;
  porcentajeAvance: number;
  esUltimoBloque: boolean;
  bloqueActual: BloqueDTO | null;
}

export interface RespuestaItemPayload {
  idPregunta: number;
  idOpcion: number;
}

export function obtenerEstadoCuestionario(
  idCuestionario: number,
  registrarAcceso = true
): Promise<CuestionarioEstadoDTO> {
  return apiFetch<CuestionarioEstadoDTO>(
    `/cuestionarios/${idCuestionario}?registrarAcceso=${registrarAcceso}`
  );
}

export function iniciarCuestionario(idCuestionario: number): Promise<CuestionarioEstadoDTO> {
  return apiFetch<CuestionarioEstadoDTO>(`/cuestionarios/${idCuestionario}/iniciar`, {
    method: "POST",
  });
}

export function responderBloque(
  idCuestionario: number,
  idBloque: number,
  respuestas: RespuestaItemPayload[]
): Promise<CuestionarioEstadoDTO> {
  return apiFetch<CuestionarioEstadoDTO>(
    `/cuestionarios/${idCuestionario}/bloques/${idBloque}/responder`,
    {
      method: "POST",
      body: JSON.stringify({ respuestas }),
    }
  );
}
