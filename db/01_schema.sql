-- =============================================================================
-- TP Final Desarrollo de Software 2026 — Esquema PostgreSQL
-- Basado en DER_Grupo16.pdf, DiagramaDeClases_Grupo16.pdf y especificación de CUs
-- =============================================================================

CREATE TABLE IF NOT EXISTS configuracion_sistema (
    id_configuracion BIGSERIAL PRIMARY KEY,
    parametro        VARCHAR(100) NOT NULL UNIQUE,
    valor            TEXT         NOT NULL,
    descripcion      TEXT
);

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario     BIGSERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(15)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    apellido       VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL UNIQUE,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS consultor (
    id_usuario BIGINT PRIMARY KEY REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    legajo     VARCHAR(50)  NOT NULL UNIQUE,
    area       VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS administrador (
    id_usuario BIGINT PRIMARY KEY REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    nivel      VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS auditoria (
    id_auditoria BIGSERIAL PRIMARY KEY,
    id_usuario   BIGINT       REFERENCES usuario (id_usuario),
    fecha_hora   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accion       VARCHAR(50)  NOT NULL,
    entidad      VARCHAR(100) NOT NULL,
    detalle      TEXT
);

CREATE TABLE IF NOT EXISTS empresa (
    id_empresa BIGSERIAL PRIMARY KEY,
    nombre     VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS perfil (
    id_perfil   BIGSERIAL PRIMARY KEY,
    id_empresa  BIGINT       NOT NULL REFERENCES empresa (id_empresa),
    codigo      VARCHAR(50)  NOT NULL UNIQUE,
    nombre      VARCHAR(150) NOT NULL UNIQUE,
    descripcion TEXT         NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS competencia (
    id_competencia BIGSERIAL PRIMARY KEY,
    codigo         VARCHAR(50)  NOT NULL UNIQUE,
    nombre         VARCHAR(150) NOT NULL UNIQUE,
    descripcion    TEXT         NOT NULL,
    tipo           VARCHAR(30)  NOT NULL CHECK (tipo IN ('TECNICA', 'ACTITUDINAL')),
    activo         BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS competencia_requerida (
    id_comp_requerida BIGSERIAL PRIMARY KEY,
    id_perfil         BIGINT           NOT NULL REFERENCES perfil (id_perfil) ON DELETE CASCADE,
    id_competencia    BIGINT           NOT NULL REFERENCES competencia (id_competencia),
    puntaje_minimo    DOUBLE PRECISION NOT NULL CHECK (puntaje_minimo >= 0 AND puntaje_minimo <= 10),
    CONSTRAINT uk_perfil_competencia UNIQUE (id_perfil, id_competencia)
);

CREATE TABLE IF NOT EXISTS factor (
    id_factor      BIGSERIAL PRIMARY KEY,
    id_competencia BIGINT       NOT NULL REFERENCES competencia (id_competencia),
    codigo         VARCHAR(50)  NOT NULL UNIQUE,
    nombre         VARCHAR(150) NOT NULL UNIQUE,
    descripcion    TEXT         NOT NULL,
    orden          INTEGER      NOT NULL CHECK (orden > 0),
    activo         BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_factor_competencia_orden_activo
    ON factor (id_competencia, orden)
    WHERE activo = TRUE;

-- Plantillas reutilizables de opciones de respuesta (CU 24 y CU 29-031)
CREATE TABLE IF NOT EXISTS grupo_opcion_respuesta (
    id_grupo_opcion BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL UNIQUE,
    descripcion     TEXT         NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS item_opcion_respuesta (
    id_item         BIGSERIAL PRIMARY KEY,
    id_grupo_opcion BIGINT       NOT NULL REFERENCES grupo_opcion_respuesta (id_grupo_opcion) ON DELETE CASCADE,
    orden           INTEGER      NOT NULL CHECK (orden > 0),
    descripcion     VARCHAR(255) NOT NULL,
    CONSTRAINT uk_item_grupo_orden UNIQUE (id_grupo_opcion, orden),
    CONSTRAINT uk_item_grupo_descripcion UNIQUE (id_grupo_opcion, descripcion)
);

CREATE TABLE IF NOT EXISTS pregunta (
    id_pregunta     BIGSERIAL PRIMARY KEY,
    id_factor       BIGINT       NOT NULL REFERENCES factor (id_factor),
    id_grupo_opcion BIGINT       REFERENCES grupo_opcion_respuesta (id_grupo_opcion),
    nombre          VARCHAR(150) NOT NULL,
    enunciado       TEXT         NOT NULL,
    descripcion     TEXT,
    tipo            VARCHAR(30)  NOT NULL DEFAULT 'SINGLE_CHOICE' CHECK (tipo IN ('SINGLE_CHOICE', 'MULTIPLE_CHOICE')),
    activa          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_pregunta_factor_nombre_activa
    ON pregunta (id_factor, nombre)
    WHERE activa = TRUE;

CREATE TABLE IF NOT EXISTS opcion_respuesta (
    id_opcion   BIGSERIAL PRIMARY KEY,
    id_pregunta BIGINT           NOT NULL REFERENCES pregunta (id_pregunta) ON DELETE CASCADE,
    texto       VARCHAR(255)     NOT NULL,
    puntaje     DOUBLE PRECISION NOT NULL CHECK (puntaje >= 0 AND puntaje <= 10),
    orden       INTEGER          NOT NULL CHECK (orden > 0),
    CONSTRAINT uk_opcion_pregunta_orden UNIQUE (id_pregunta, orden)
);

CREATE TABLE IF NOT EXISTS candidato (
    id_candidato     BIGSERIAL PRIMARY KEY,
    nro_candidato    VARCHAR(50)  NOT NULL UNIQUE,
    apellido         VARCHAR(100) NOT NULL,
    nombre           VARCHAR(100) NOT NULL,
    tipo_documento   VARCHAR(10)  NOT NULL CHECK (tipo_documento IN ('DNI', 'LE', 'LC', 'PP')),
    nro_documento    VARCHAR(30)  NOT NULL,
    fecha_nacimiento DATE         NOT NULL,
    genero           VARCHAR(10)  NOT NULL,
    nacionalidad     VARCHAR(80)  NOT NULL,
    email            VARCHAR(150) NOT NULL,
    escolaridad      VARCHAR(100) NOT NULL,
    eliminado        BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_candidato_documento UNIQUE (tipo_documento, nro_documento)
);

CREATE TABLE IF NOT EXISTS evaluacion (
    id_evaluacion  BIGSERIAL PRIMARY KEY,
    id_perfil      BIGINT      NOT NULL REFERENCES perfil (id_perfil),
    id_consultor   BIGINT      NOT NULL REFERENCES consultor (id_usuario),
    nro_evaluacion VARCHAR(50) NOT NULL UNIQUE,
    fecha_creacion TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cuestionario (
    id_cuestionario            BIGSERIAL PRIMARY KEY,
    id_evaluacion              BIGINT      NOT NULL REFERENCES evaluacion (id_evaluacion),
    id_candidato               BIGINT      NOT NULL REFERENCES candidato (id_candidato),
    id_consultor               BIGINT      NOT NULL REFERENCES consultor (id_usuario),
    fecha_creacion             TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_inicio               TIMESTAMP,
    fecha_fin                  TIMESTAMP,
    estado                     VARCHAR(20) NOT NULL CHECK (estado IN ('ACTIVO', 'EN_PROCESO', 'COMPLETO', 'INCOMPLETO', 'SIN_CONTESTAR')),
    clave_ingreso              VARCHAR(20) NOT NULL,
    cant_preguntas_por_factor  INTEGER     NOT NULL DEFAULT 2,
    cant_preguntas_por_bloque  INTEGER     NOT NULL DEFAULT 3,
    tiempo_maximo              INTEGER     NOT NULL DEFAULT 60,
    cantidad_accesos           INTEGER     NOT NULL DEFAULT 0,
    fecha_ultimo_acceso        TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_cuestionario_candidato_vigente
    ON cuestionario (id_candidato)
    WHERE estado IN ('ACTIVO', 'EN_PROCESO');

CREATE TABLE IF NOT EXISTS bloque_cuestionario (
    id_bloque       BIGSERIAL PRIMARY KEY,
    id_cuestionario BIGINT  NOT NULL REFERENCES cuestionario (id_cuestionario) ON DELETE CASCADE,
    numero          INTEGER NOT NULL CHECK (numero > 0),
    completado      BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_bloque_cuestionario_numero UNIQUE (id_cuestionario, numero)
);

CREATE TABLE IF NOT EXISTS respuesta_candidato (
    id_respuesta    BIGSERIAL PRIMARY KEY,
    id_bloque       BIGINT    NOT NULL REFERENCES bloque_cuestionario (id_bloque) ON DELETE CASCADE,
    id_pregunta     BIGINT    NOT NULL REFERENCES pregunta (id_pregunta),
    id_opcion       BIGINT    REFERENCES opcion_respuesta (id_opcion),
    fecha_respuesta TIMESTAMP,
    orden           INTEGER   NOT NULL CHECK (orden > 0),
    CONSTRAINT uk_respuesta_bloque_pregunta UNIQUE (id_bloque, id_pregunta)
);

CREATE TABLE IF NOT EXISTS resultado (
    id_resultado    BIGSERIAL PRIMARY KEY,
    id_cuestionario BIGINT    NOT NULL UNIQUE REFERENCES cuestionario (id_cuestionario) ON DELETE CASCADE,
    fecha_calculo   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS resultado_competencia (
    id_res_competencia BIGSERIAL PRIMARY KEY,
    id_resultado       BIGINT           NOT NULL REFERENCES resultado (id_resultado) ON DELETE CASCADE,
    id_competencia     BIGINT           NOT NULL REFERENCES competencia (id_competencia),
    puntaje_requerido  DOUBLE PRECISION NOT NULL,
    puntaje_obtenido   DOUBLE PRECISION NOT NULL,
    CONSTRAINT uk_resultado_competencia UNIQUE (id_resultado, id_competencia)
);

CREATE TABLE IF NOT EXISTS resultado_factor (
    id_res_factor      BIGSERIAL PRIMARY KEY,
    id_res_competencia BIGINT           NOT NULL REFERENCES resultado_competencia (id_res_competencia) ON DELETE CASCADE,
    id_factor          BIGINT           NOT NULL REFERENCES factor (id_factor),
    puntaje_obtenido   DOUBLE PRECISION NOT NULL,
    CONSTRAINT uk_resultado_factor UNIQUE (id_res_competencia, id_factor)
);
