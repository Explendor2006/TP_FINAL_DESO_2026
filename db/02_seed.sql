-- =============================================================================
-- TP Final Desarrollo de Software 2026 — Seed Inicial de Datos
-- Permite probar CU 01, 06, 09, 13, 17, 20-29 desde el día 1.
-- =============================================================================

-- 1. Configuración del sistema
INSERT INTO configuracion_sistema (parametro, valor, descripcion) VALUES
('CANT_PREGUNTAS_POR_FACTOR', '2', 'Cantidad de preguntas seleccionadas aleatoriamente por factor'),
('CANT_PREGUNTAS_POR_BLOQUE', '3', 'Cantidad de preguntas mostradas por cada paso/bloque del wizard'),
('TIEMPO_MAXIMO_MINUTOS', '60', 'Tiempo máximo permitido en minutos desde el inicio del cuestionario'),
('TIEMPO_MAXIMO_ACTIVO_HORAS', '72', 'Tiempo máximo permitido en horas mientras el cuestionario permanece ACTIVO'),
('CANTIDAD_MAXIMA_ACCESOS', '3', 'Cantidad máxima de accesos permitidos al candidato'),
('INSTRUCCIONES_CUESTIONARIO', 'Lea atentamente cada pregunta y seleccione la opción que mejor lo represente. Una vez confirmado un bloque no podrá volver atrás.', 'Texto de instrucciones iniciales del cuestionario')
ON CONFLICT (parametro) DO NOTHING;

-- 2. Usuarios (Consultores y Administrador)
-- Nota: password_hash almacena SHA-256 hex para el AdaptadorLDAP local de desarrollo.
-- ADMIN / admin123 | CONSULTOR1 / consultor123 | SUPERADMIN / super123
INSERT INTO usuario (id_usuario, nombre_usuario, password_hash, nombre, apellido, email, activo) VALUES
(1, 'ADMIN',      '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'FABRICIO', 'MANGIONI', 'fmangioni@capitalhumano.com.ar', TRUE),
(2, 'CONSULTOR1', '7e31b85bb0182bf78c7ee2f6ed34e746292d8cff61320390cf685d59f878381a', 'THIAGO',   'BEUTEL',   'tbeutel@capitalhumano.com.ar',   TRUE),
(3, 'SUPERADMIN', '4e4c56e4a15f89f05c2f4c72613da2a18c9665d4f0d6acce16415eb06f9be776', 'FRANCO',   'CHIANI',   'fchiani@capitalhumano.com.ar',   TRUE)
ON CONFLICT (nombre_usuario) DO NOTHING;

INSERT INTO consultor (id_usuario, legajo, area) VALUES
(1, 'LEG-1001', 'SELECCION IT'),
(2, 'LEG-1002', 'EVALUACION Y TALENTO')
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO administrador (id_usuario, nivel) VALUES
(3, 'GLOBAL')
ON CONFLICT (id_usuario) DO NOTHING;

SELECT setval('usuario_id_usuario_seq', (SELECT COALESCE(MAX(id_usuario), 1) FROM usuario));

-- 3. Empresas
INSERT INTO empresa (id_empresa, nombre) VALUES
(1, 'TECHCORP ARGENTINA'),
(2, 'INNOVASOFT S.A.'),
(3, 'FINTECH LITORAL')
ON CONFLICT (nombre) DO NOTHING;

SELECT setval('empresa_id_empresa_seq', (SELECT COALESCE(MAX(id_empresa), 1) FROM empresa));

-- 4. Competencias (2 Técnicas, 1 Actitudinal)
INSERT INTO competencia (id_competencia, codigo, nombre, descripcion, tipo, activo) VALUES
(1, 'COMP-GP',  'GESTION DE PROYECTOS', 'PLANIFICACION, ALCANCE Y CONTROL DE PROYECTOS TIC', 'TECNICA',     TRUE),
(2, 'COMP-ING', 'INGENIERIA DE SOFTWARE', 'ARQUITECTURA, PATRONES DE DISENO Y CALIDAD',     'TECNICA',     TRUE),
(3, 'COMP-LEA', 'LEALTAD Y COMPROMISO', 'INTEGRIDAD, CREDIBILIDAD Y COMPROMISO LABORAL',     'ACTITUDINAL', TRUE)
ON CONFLICT (codigo) DO NOTHING;

SELECT setval('competencia_id_competencia_seq', (SELECT COALESCE(MAX(id_competencia), 1) FROM competencia));

-- 5. Factores (2 por cada competencia)
INSERT INTO factor (id_factor, id_competencia, codigo, nombre, descripcion, orden, activo) VALUES
(1, 1, 'FAC-ALC', 'GESTION DEL ALCANCE',     'DEFINICION DE WBS Y LINEA BASE DE REQUERIMIENTOS', 1, TRUE),
(2, 1, 'FAC-TIE', 'GESTION DEL TIEMPO',      'CRONOGRAMAS, DEPENDENCIAS Y VALOR GANADO',          2, TRUE),
(3, 2, 'FAC-ARQ', 'ARQUITECTURA Y PATRONES', 'APLICACION DE PATRONES Y PRINCIPIOS SOLID',         1, TRUE),
(4, 2, 'FAC-TST', 'TESTING Y CALIDAD',       'PRUEBAS UNITARIAS, COBERTURA Y MOCKING',            2, TRUE),
(5, 3, 'FAC-CRE', 'CREDIBILIDAD',            'CONFIANZA E INTEGRIDAD EN EL DESEMPENO DIARIO',     1, TRUE),
(6, 3, 'FAC-COM', 'COMPROMISO',              'INVOLUCRAMIENTO CON OBJETIVOS COLECTIVOS',          2, TRUE)
ON CONFLICT (codigo) DO NOTHING;

SELECT setval('factor_id_factor_seq', (SELECT COALESCE(MAX(id_factor), 1) FROM factor));

-- 6. Grupos de Opciones de Respuesta (CU 24 / CU 29)
INSERT INTO grupo_opcion_respuesta (id_grupo_opcion, nombre, descripcion, activo) VALUES
(1, 'VERDADERO / FALSO', 'OPCIONES DICOTOMICAS VERDADERO Y FALSO', TRUE),
(2, 'ESCALA LIKERT 5',   'ESCALA DE VALORACION EN 5 NIVELES',      TRUE),
(3, 'NIVEL DE ACUERDO 4','ESCALA DE ACUERDO EN 4 NIVELES',         TRUE)
ON CONFLICT (nombre) DO NOTHING;

SELECT setval('grupo_opcion_respuesta_id_grupo_opcion_seq', (SELECT COALESCE(MAX(id_grupo_opcion), 1) FROM grupo_opcion_respuesta));

INSERT INTO item_opcion_respuesta (id_grupo_opcion, orden, descripcion) VALUES
(1, 1, 'VERDADERO'),
(1, 2, 'FALSO'),
(2, 1, 'MALO'),
(2, 2, 'REGULAR'),
(2, 3, 'BUENO'),
(2, 4, 'MUY BUENO'),
(2, 5, 'EXCELENTE'),
(3, 1, 'TOTALMENTE EN DESACUERDO'),
(3, 2, 'EN DESACUERDO'),
(3, 3, 'DE ACUERDO'),
(3, 4, 'TOTALMENTE DE ACUERDO')
ON CONFLICT DO NOTHING;

-- 7. Preguntas (2 por factor = 12 preguntas) y sus opciones con ponderación sumando 10
INSERT INTO pregunta (id_pregunta, id_factor, id_grupo_opcion, nombre, enunciado, descripcion, tipo, activa) VALUES
(1,  1, 1, 'WBS Y ALCANCE',            'LA DESCOMPOSICION DE ESTRUCTURA DE TRABAJO (WBS) FORMA PARTE DE LA DEFINICION DEL ALCANCE?', 'ALCANCE BASE', 'SINGLE_CHOICE', TRUE),
(2,  1, 1, 'LINEA BASE REQUERIMIENTOS','CUANDO SE DEFINE UN ALCANCE, DEBE DEFINIRSE UNA LINEA BASE DE LOS REQUERIMIENTOS?',          'ALCANCE BASE', 'SINGLE_CHOICE', TRUE),
(3,  2, 1, 'FIN A COMIENZO',           'EN UN CRONOGRAMA, FIN A COMIENZO SIGNIFICA QUE UNA TAREA INICIA AL TERMINAR LA PREDECESORA?',  'CRONOGRAMA',   'SINGLE_CHOICE', TRUE),
(4,  2, 1, 'VALOR GANADO',             'LA METODOLOGIA DE VALOR GANADO PERMITE PREDECIR COSTOS FUTUROS SEGUN EL AVANCE ACTUAL?',       'EVM',          'SINGLE_CHOICE', TRUE),
(5,  3, 1, 'PATRON DAO',               'EL PATRON DAO DESACOPLA LA LOGICA DE NEGOCIO DE LA MECANICA DE PERSISTENCIA?',                'PATRONES',     'SINGLE_CHOICE', TRUE),
(6,  3, 1, 'PRINCIPIO SRP',            'SEGUN SINGLE RESPONSIBILITY, UNA CLASE DEBE TENER UNA UNICA RAZON PARA CAMBIAR?',              'SOLID',        'SINGLE_CHOICE', TRUE),
(7,  4, 1, 'MOCKITO EN TESTS',         'EL USO DE MOCKS PERMITE AISLAR LA UNIDAD BAJO PRUEBA DE SUS DEPENDENCIAS EXTERNAS?',           'TESTING',      'SINGLE_CHOICE', TRUE),
(8,  4, 1, 'COBERTURA UNITARIA',       'UN ALTO PORCENTAJE DE COBERTURA GARANTIZA POR SI SOLO LA AUSENCIA TOTAL DE ERRORES?',          'TESTING',      'SINGLE_CHOICE', TRUE),
(9,  5, 2, 'INTEGRIDAD LABORAL',       'COMO EVALUA SU CUMPLIMIENTO INTEGRO DE LAS TAREAS ASIGNADAS EN EL TRABAJO?',                   'CREDIBILIDAD', 'SINGLE_CHOICE', TRUE),
(10, 5, 3, 'TRANSPARENCIA EQUIPO',     'COMUNICO OPORTUNAMENTE RIESGOS O DESVIOS AUN CUANDO COMPROMETAN MI PROPIA ESTIMACION',        'CREDIBILIDAD', 'SINGLE_CHOICE', TRUE),
(11, 6, 2, 'COMPROMISO PROYECTOS',     'COMO CALIFICA SU INVOLUCRAMIENTO CON LOS OBJETIVOS COLECTIVOS DEL EQUIPO?',                   'COMPROMISO',   'SINGLE_CHOICE', TRUE),
(12, 6, 3, 'RESGUARDO INFORMACION',    'RESGUARDO LA INFORMACION CRITICA DEL PUESTO PRIORIZANDO LOS INTERESES DE LA ORGANIZACION',     'COMPROMISO',   'SINGLE_CHOICE', TRUE)
ON CONFLICT DO NOTHING;

SELECT setval('pregunta_id_pregunta_seq', (SELECT COALESCE(MAX(id_pregunta), 1) FROM pregunta));

-- Opciones para las preguntas (cada pregunta suma exactamente 10.0)
INSERT INTO opcion_respuesta (id_pregunta, texto, puntaje, orden) VALUES
-- Pregunta 1 (Verdadero=10, Falso=0)
(1, 'VERDADERO', 10.0, 1), (1, 'FALSO', 0.0, 2),
-- Pregunta 2 (Verdadero=10, Falso=0)
(2, 'VERDADERO', 10.0, 1), (2, 'FALSO', 0.0, 2),
-- Pregunta 3 (Verdadero=10, Falso=0)
(3, 'VERDADERO', 10.0, 1), (3, 'FALSO', 0.0, 2),
-- Pregunta 4 (Verdadero=10, Falso=0)
(4, 'VERDADERO', 10.0, 1), (4, 'FALSO', 0.0, 2),
-- Pregunta 5 (Verdadero=10, Falso=0)
(5, 'VERDADERO', 10.0, 1), (5, 'FALSO', 0.0, 2),
-- Pregunta 6 (Verdadero=10, Falso=0)
(6, 'VERDADERO', 10.0, 1), (6, 'FALSO', 0.0, 2),
-- Pregunta 7 (Verdadero=10, Falso=0)
(7, 'VERDADERO', 10.0, 1), (7, 'FALSO', 0.0, 2),
-- Pregunta 8 (Verdadero=0, Falso=10)
(8, 'VERDADERO', 0.0, 1),  (8, 'FALSO', 10.0, 2),
-- Pregunta 9 (Likert 5: 0 + 1 + 2 + 3 + 4 = 10)
(9, 'MALO', 0.0, 1), (9, 'REGULAR', 1.0, 2), (9, 'BUENO', 2.0, 3), (9, 'MUY BUENO', 3.0, 4), (9, 'EXCELENTE', 4.0, 5),
-- Pregunta 10 (Acuerdo 4: 1 + 2 + 3 + 4 = 10)
(10, 'TOTALMENTE EN DESACUERDO', 1.0, 1), (10, 'EN DESACUERDO', 2.0, 2), (10, 'DE ACUERDO', 3.0, 3), (10, 'TOTALMENTE DE ACUERDO', 4.0, 4),
-- Pregunta 11 (Likert 5: 0 + 1 + 2 + 3 + 4 = 10)
(11, 'MALO', 0.0, 1), (11, 'REGULAR', 1.0, 2), (11, 'BUENO', 2.0, 3), (11, 'MUY BUENO', 3.0, 4), (11, 'EXCELENTE', 4.0, 5),
-- Pregunta 12 (Acuerdo 4: 1 + 2 + 3 + 4 = 10)
(12, 'TOTALMENTE EN DESACUERDO', 1.0, 1), (12, 'EN DESACUERDO', 2.0, 2), (12, 'DE ACUERDO', 3.0, 3), (12, 'TOTALMENTE DE ACUERDO', 4.0, 4)
ON CONFLICT (id_pregunta, orden) DO NOTHING;

-- 8. Puestos / Perfiles y Competencias Requeridas
INSERT INTO perfil (id_perfil, id_empresa, codigo, nombre, descripcion, activo) VALUES
(1, 1, 'PUE-DEV-SR', 'DESARROLLADOR BACKEND SENIOR', 'DESARROLLO DE APIS JAVA Y ARQUITECTURA DISTRIBUIDA', TRUE),
(2, 2, 'PUE-PM-SSR', 'LIDER TECNICO DE PROYECTOS',   'GESTION DE EQUIPOS AGILES Y ARQUITECTURA DE SOFTWARE', TRUE)
ON CONFLICT (codigo) DO NOTHING;

SELECT setval('perfil_id_perfil_seq', (SELECT COALESCE(MAX(id_perfil), 1) FROM perfil));

INSERT INTO competencia_requerida (id_perfil, id_competencia, puntaje_minimo) VALUES
(1, 2, 7.0),
(1, 3, 2.5),
(2, 1, 7.0),
(2, 2, 6.0),
(2, 3, 2.5)
ON CONFLICT (id_perfil, id_competencia) DO NOTHING;

-- 9. Candidatos (4 activos, 1 eliminado)
INSERT INTO candidato (id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES
(1, '1001', 'PEREZ',     'JUAN',   'DNI', '35111222', '1990-05-14', 'H', 'ARGENTINA', 'juan.perez@mail.com',     'UNIVERSITARIO', FALSE),
(2, '1002', 'GOMEZ',     'MARIA',  'DNI', '38222333', '1994-09-22', 'M', 'ARGENTINA', 'maria.gomez@mail.com',    'UNIVERSITARIO', FALSE),
(3, '1003', 'RODRIGUEZ', 'LUCAS',  'DNI', '40333444', '1997-02-10', 'H', 'ARGENTINA', 'lucas.rodriguez@mail.com','TERCIARIO',     FALSE),
(4, '1004', 'FERNANDEZ', 'SOFIA',  'DNI', '41444555', '1998-11-03', 'M', 'ARGENTINA', 'sofia.fernandez@mail.com','UNIVERSITARIO', FALSE),
(5, '1005', 'LOPEZ',     'CARLOS', 'DNI', '30999888', '1984-01-19', 'H', 'ARGENTINA', 'carlos.lopez@mail.com',   'SECUNDARIO',    TRUE)
ON CONFLICT (nro_candidato) DO NOTHING;

SELECT setval('candidato_id_candidato_seq', (SELECT COALESCE(MAX(id_candidato), 1) FROM candidato));

-- 10. Evaluación de ejemplo con 1 cuestionario ACTIVO (para probar CU 01 + CU 26)
-- y 1 cuestionario COMPLETO con resultados (para probar CU 28).
INSERT INTO evaluacion (id_evaluacion, id_perfil, id_consultor, nro_evaluacion, fecha_creacion) VALUES
(1, 1, 1, 'EVAL-2026-001', CURRENT_TIMESTAMP - INTERVAL '1 day')
ON CONFLICT (nro_evaluacion) DO NOTHING;

SELECT setval('evaluacion_id_evaluacion_seq', (SELECT COALESCE(MAX(id_evaluacion), 1) FROM evaluacion));

INSERT INTO cuestionario (
    id_cuestionario, id_evaluacion, id_candidato, id_consultor,
    fecha_creacion, fecha_inicio, fecha_fin, estado, clave_ingreso,
    cant_preguntas_por_factor, cant_preguntas_por_bloque, tiempo_maximo,
    cantidad_accesos, fecha_ultimo_acceso
) VALUES
(1, 1, 1, 1, CURRENT_TIMESTAMP - INTERVAL '2 hours', NULL, NULL, 'ACTIVO', 'AB12CD34', 2, 3, 60, 0, NULL),
(2, 1, 2, 1, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '20 hours', CURRENT_TIMESTAMP - INTERVAL '19 hours 35 minutes', 'COMPLETO', 'XY98ZW76', 2, 3, 60, 1, CURRENT_TIMESTAMP - INTERVAL '20 hours')
ON CONFLICT (id_cuestionario) DO NOTHING;

SELECT setval('cuestionario_id_cuestionario_seq', (SELECT COALESCE(MAX(id_cuestionario), 1) FROM cuestionario));

-- Resultado precargado del cuestionario 2 (Candidato MARIA GOMEZ) para probar Orden de Mérito
INSERT INTO resultado (id_resultado, id_cuestionario, fecha_calculo) VALUES
(1, 2, CURRENT_TIMESTAMP - INTERVAL '19 hours 35 minutes')
ON CONFLICT (id_cuestionario) DO NOTHING;

SELECT setval('resultado_id_resultado_seq', (SELECT COALESCE(MAX(id_resultado), 1) FROM resultado));

INSERT INTO resultado_competencia (id_res_competencia, id_resultado, id_competencia, puntaje_requerido, puntaje_obtenido) VALUES
(1, 1, 2, 7.0, 10.0),
(2, 1, 3, 2.5, 3.5)
ON CONFLICT (id_resultado, id_competencia) DO NOTHING;

SELECT setval('resultado_competencia_id_res_competencia_seq', (SELECT COALESCE(MAX(id_res_competencia), 1) FROM resultado_competencia));

INSERT INTO resultado_factor (id_res_factor, id_res_competencia, id_factor, puntaje_obtenido) VALUES
(1, 1, 3, 10.0),
(2, 1, 4, 10.0),
(3, 2, 5, 3.5),
(4, 2, 6, 3.5)
ON CONFLICT (id_res_competencia, id_factor) DO NOTHING;

SELECT setval('resultado_factor_id_res_factor_seq', (SELECT COALESCE(MAX(id_res_factor), 1) FROM resultado_factor));
