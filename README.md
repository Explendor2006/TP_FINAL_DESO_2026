# Gestión de Evaluaciones de Perfiles

Trabajo Práctico Final — **Desarrollo de Software (2026)**  
UTN Facultad Regional Santa Fe — Ingeniería en Sistemas de Información

## Integrantes — Grupo 26 (DESO 2026)

- Fabricio Mangioni
- Thiago Beutel
- Franco Chiani

> Los diagramas incluidos en `docs/diagramas/` corresponden al diseño elaborado previamente en la cátedra de Diseño de Sistemas (`Grupo 16`).

## Estructura del Repositorio

```text
TP_FINAL_DESO_2026/
├── api/                 # Backend — Spring Boot 3.4.5 (Java 21 + API REST + DAO + Mockito/JUnit)
├── frontend/            # Frontend — Next.js 15 + TypeScript + Tailwind CSS
├── db/                  # Scripts SQL de creación de tablas (01_schema.sql) y seed (02_seed.sql)
├── docs/
│   └── diagramas/       # Diagramas de Diseño de Sistemas (Grupo 16: Clases, DER, Despliegue y Secuencia)
├── docker-compose.yml   # Contenedor PostgreSQL 16 listo para desarrollo local
├── .gitignore
└── README.md
```

## Casos de Uso en Alcance

| Código | Caso de Uso | Backend | Frontend |
| :--- | :--- | :---: | :---: |
| CU 01 | Autenticar usuario | Implementado | Implementado |
| CU 06 | Importar candidatos | Implementado | Implementado |
| CU 09 | Dar de alta puesto | Implementado | Implementado |
| CU 13 | Dar de alta competencia | Implementado | — |
| CU 17 | Dar de alta factor | Implementado | — |
| CU 20 | Gestionar preguntas | Implementado | Implementado |
| CU 21 | Dar de alta pregunta | Implementado | Implementado |
| CU 22 | Modificar pregunta | Implementado | Implementado |
| CU 23 | Dar de baja pregunta | Implementado | Implementado |
| CU 24 | Gestionar opciones de respuestas | Implementado | Implementado |
| CU 29 | Dar de alta opción de respuesta | Implementado | Implementado |
| CU 25 | Evaluar candidatos | Implementado | Implementado |
| CU 26 | Completar cuestionario | Implementado | Implementado |
| CU 28 | Emitir orden de mérito | Implementado | Implementado |
| CU 33 | Generar pregunta con IA *(opcional)* | Opcional | Opcional |

## Patrones de Diseño Implementados

- **DAO (Data Access Object)** — Contratos `I*DAO` e implementaciones relacionales (`*DAORelacional` con `JdbcTemplate`) desacoplando los servicios de la persistencia en PostgreSQL.
- **Adapter (Estructural)** — `IAutenticacionLDAP` / `AdaptadorLDAP` (CU 01), `IImportadorCandidatos` / `AdaptadorCSV` (CU 06) y `IExportadorResultados` / `AdaptadorExcel` (CU 25).
- **State (Comportamiento)** — Ciclo de vida de `Cuestionario` (`ACTIVO`, `EN_PROCESO`, `COMPLETO`, `INCOMPLETO`, `SIN_CONTESTAR`) mediante `EstadoCuestionarioState` (CU 26).
- **Strategy (Comportamiento)** — Criterios intercambiables de ordenamiento y clasificación en Orden de Mérito (`EstrategiaOrdenMerito`: `OrdenMeritoPorPuntajeTotalStrategy` y `OrdenMeritoPorPorcentajeLogroStrategy`) (CU 28).
- **Observer (Comportamiento)** — Desacoplamiento de auditoría mediante eventos de Spring (`EntidadAuditadaEvent` / `AuditoriaEventListener`) al dar de baja preguntas (CU 23).

## Ejecución Local

### 1. Base de Datos y Seed (PostgreSQL 16)

**Opción A — Con Docker Compose (recomendado):**

```bash
docker compose up -d
```

Esto levanta PostgreSQL 16 en `localhost:5432` (`deso_evaluaciones`, usuario `postgres`, contraseña `postgres`) y ejecuta automáticamente `db/01_schema.sql` y `db/02_seed.sql`.

**Opción B — PostgreSQL instalado localmente:**

```bash
psql -U postgres -c "CREATE DATABASE deso_evaluaciones;"
psql -U postgres -d deso_evaluaciones -f db/01_schema.sql
psql -U postgres -d deso_evaluaciones -f db/02_seed.sql
```

**Credenciales de prueba incluidas en el seed:**
- **Consultor:** usuario `ADMIN` / contraseña `admin123` (o `CONSULTOR1` / `consultor123`)
- **Candidato (CU 01 / CU 26):** tipo `DNI`, documento `35111222`, clave `AB12CD34`

### 2. Backend (`/api`)

Requiere Java 21+ y Maven (variables opcionales: `DB_URL`, `DB_USER`, `DB_PASSWORD`):

```bash
cd api
mvn spring-boot:run
```

- API disponible en: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Healthcheck: `GET http://localhost:8080/api/health`

### 3. Frontend (`/frontend`)

Requiere Node.js 20+:

```bash
cd frontend
cp .env.local.example .env.local
npm install
npm run dev
```

- Aplicación web disponible en: `http://localhost:3000`

### 4. Pruebas Unitarias y Cobertura (JaCoCo)

```bash
cd api
mvn test jacoco:report
```

El reporte HTML de cobertura se genera en `api/target/site/jacoco/index.html`.

## Endpoints de Ejemplo

### CU 01 — Autenticar Usuario

**1. Login de Consultor (`POST /api/auth/consultor`)**

```bash
curl -X POST http://localhost:8080/api/auth/consultor \
  -H "Content-Type: application/json" \
  -d '{"usuario":"ADMIN","password":"admin123"}'
```

**2. Login de Candidato (`POST /api/auth/candidato`)**

```bash
curl -X POST http://localhost:8080/api/auth/candidato \
  -H "Content-Type: application/json" \
  -d '{"tipoDocumento":"DNI","nroDocumento":"35111222","clave":"AB12CD34"}'
```

### CU 13 y 17 — Competencias y Factores

**1. Alta de Competencia (`POST /api/competencias`)**

```bash
curl -X POST http://localhost:8080/api/competencias \
  -H "Content-Type: application/json" \
  -d '{"codigo":"COMP-SEC","nombre":"SEGURIDAD INFORMATICA","descripcion":"BUENAS PRACTICAS OWASP","tipo":"TECNICA"}'
```

**2. Alta de Factor (`POST /api/factores`)**

```bash
curl -X POST http://localhost:8080/api/factores \
  -H "Content-Type: application/json" \
  -d '{"idCompetencia":1,"codigo":"FAC-RIE","nombre":"GESTION DE RIESGOS","descripcion":"ANALISIS DE RIESGOS","orden":3}'
```

### CU 09 — Puestos

**Alta de Puesto (`POST /api/puestos`)**

```bash
curl -X POST http://localhost:8080/api/puestos \
  -H "Content-Type: application/json" \
  -d '{"codigo":"PUE-QA-SR","nombre":"ANALISTA QA","descripcion":"AUTOMATIZACION","idEmpresa":1,"competencias":[{"idCompetencia":2,"puntajeMinimo":7.5}]}'
```

### CU 06 — Importar Candidatos

**Importar CSV (`POST /api/candidatos/importar`)** — Archivo de ejemplo en `db/candidatos_ejemplo.csv`:

```bash
curl -X POST http://localhost:8080/api/candidatos/importar \
  -F "archivo=@db/candidatos_ejemplo.csv"
```

### CU 24 y CU 29 — Opciones de Respuesta

**1. Buscar grupos de opciones (`GET /api/opciones-respuesta`)**

```bash
curl "http://localhost:8080/api/opciones-respuesta?nombre=LIKERT"
```

**2. Alta de grupo de opciones (`POST /api/opciones-respuesta`)**

```bash
curl -X POST http://localhost:8080/api/opciones-respuesta \
  -H "Content-Type: application/json" \
  -d '{"nombre":"ESCALA 3 NIVELES","descripcion":"ESCALA BASICA","items":[{"orden":1,"descripcion":"BAJO"},{"orden":2,"descripcion":"MEDIO"},{"orden":3,"descripcion":"ALTO"}]}'
```

### CU 20, 21, 22 y 23 — Banco de Preguntas

**1. Buscar preguntas (`GET /api/preguntas`)**

```bash
curl "http://localhost:8080/api/preguntas?competencia=PROYECTOS&nombre=WBS"
```

**2. Alta de pregunta (`POST /api/preguntas`)**

```bash
curl -X POST http://localhost:8080/api/preguntas \
  -H "Content-Type: application/json" \
  -d '{"idFactor":1,"idGrupoOpcion":1,"nombre":"PREGUNTA DEMO","enunciado":"¿ES UNA PREGUNTA DE PRUEBA?","descripcion":"DEMO","tipo":"SINGLE_CHOICE","ponderaciones":[{"orden":1,"puntaje":10.0},{"orden":2,"puntaje":0.0}]}'
```

**3. Modificar pregunta (`PUT /api/preguntas/{id}`)**

```bash
curl -X PUT http://localhost:8080/api/preguntas/1 \
  -H "Content-Type: application/json" \
  -d '{"idGrupoOpcion":1,"nombre":"WBS Y ALCANCE","enunciado":"¿LA WBS FORMA PARTE DEL ALCANCE?","descripcion":"ALCANCE","tipo":"SINGLE_CHOICE","ponderaciones":[{"orden":1,"puntaje":10.0},{"orden":2,"puntaje":0.0}]}'
```

**4. Baja lógica de pregunta con auditoría (`DELETE /api/preguntas/{id}`)**

```bash
curl -X DELETE "http://localhost:8080/api/preguntas/1?idUsuario=1"
```

### CU 25 — Evaluar Candidatos

**1. Validar candidatos (`POST /api/evaluaciones/validar-candidatos`)**

```bash
curl -X POST http://localhost:8080/api/evaluaciones/validar-candidatos \
  -H "Content-Type: application/json" \
  -d '{"idsCandidatos":[4]}'
```

**2. Validar competencias del puesto (`GET /api/evaluaciones/puestos/{idPerfil}/validar-competencias`)**

```bash
curl http://localhost:8080/api/evaluaciones/puestos/1/validar-competencias
```

**3. Iniciar evaluación y generar claves (`POST /api/evaluaciones`)**

```bash
curl -X POST http://localhost:8080/api/evaluaciones \
  -H "Content-Type: application/json" \
  -d '{"idPerfil":1,"idConsultor":1,"idsCandidatos":[4]}'
```

**4. Exportar claves a Excel (`GET /api/evaluaciones/{idEvaluacion}/exportar-excel`)**

```bash
curl -OJ http://localhost:8080/api/evaluaciones/1/exportar-excel
```

### CU 26 — Completar Cuestionario

**1. Consultar estado o retomar bloque (`GET /api/cuestionarios/{idCuestionario}`)**

```bash
curl http://localhost:8080/api/cuestionarios/1
```

**2. Aceptar instrucciones e iniciar (`POST /api/cuestionarios/{idCuestionario}/iniciar`)**

```bash
curl -X POST http://localhost:8080/api/cuestionarios/1/iniciar
```

**3. Responder bloque actual (`POST /api/cuestionarios/{idCuestionario}/bloques/{idBloque}/responder`)**

```bash
curl -X POST http://localhost:8080/api/cuestionarios/1/bloques/1/responder \
  -H "Content-Type: application/json" \
  -d '{"respuestas":[{"idPregunta":1,"idOpcion":1}]}'
```

### CU 28 — Emitir Orden de Mérito

**1. Buscar puestos con evaluaciones (`GET /api/reportes/puestos`)**

```bash
curl "http://localhost:8080/api/reportes/puestos?codigo=PUE-DEV"
```

**2. Emitir reporte de orden de mérito (`GET /api/reportes/orden-merito`)**

```bash
curl "http://localhost:8080/api/reportes/orden-merito?idPerfil=1&criterio=PUNTAJE_TOTAL"
```

## Flujo de Trabajo con Git

- Ramas por funcionalidad desde `develop`: `feat/<cu-o-modulo>`, `fix/<descripcion>`, `test/<modulo>`, `docs/<tema>`.
- Mensajes de commit con **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`).
- Integración mediante **Pull Requests** revisados por el equipo.
