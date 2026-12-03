# Gestión de Evaluaciones de Perfiles

Trabajo Práctico Final — **Desarrollo de Software (2026)**  
UTN Facultad Regional Santa Fe — Ingeniería en Sistemas de Información

## Integrantes — Grupo 26

- Fabricio Mangioni
- Thiago Beutel
- Franco Chiani

## Estructura del Repositorio

```text
TP_FINAL_DESO_2026/
├── api/                 # Backend — Spring Boot 3.4.5 (Java 21 + API REST + DAO + Mockito/JUnit)
├── frontend/            # Frontend — Next.js 15 + TypeScript + Tailwind CSS
├── db/                  # Scripts SQL de creación de tablas (01_schema.sql) y seed (02_seed.sql)
├── docs/
│   └── diagramas/       # Diagramas de Diseño de Sistemas (Clases, DER, Despliegue y Secuencia)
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
| CU 20 | Gestionar preguntas | Pendiente | Pendiente |
| CU 21 | Dar de alta pregunta | Pendiente | Pendiente |
| CU 22 | Modificar pregunta | Pendiente | Pendiente |
| CU 23 | Dar de baja pregunta | Pendiente | Pendiente |
| CU 24 | Gestionar opciones de respuestas | Pendiente | Pendiente |
| CU 29 | Dar de alta opción de respuesta | Pendiente | Pendiente |
| CU 25 | Evaluar candidatos | Pendiente | Pendiente |
| CU 26 | Completar cuestionario | Pendiente | Pendiente |
| CU 28 | Emitir orden de mérito | Pendiente | Pendiente |
| CU 33 | Generar pregunta con IA *(opcional)* | Opcional | Opcional |

## Patrones de Diseño Implementados

- **DAO (Data Access Object)** — Contratos `I*DAO` e implementaciones relacionales (`*DAORelacional` con `JdbcTemplate`) desacoplando los servicios de la persistencia en PostgreSQL.
- **Adapter (Estructural)** — `IAutenticacionLDAP` / `AdaptadorLDAP` (CU 01) e `IImportadorCandidatos` / `AdaptadorCSV` (CU 06). *(Se sumarán Adapter Excel, State, Strategy y Auditoría en los módulos restantes).*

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

## Flujo de Trabajo con Git

- Ramas por funcionalidad desde `develop`: `feat/<cu-o-modulo>`, `fix/<descripcion>`, `test/<modulo>`, `docs/<tema>`.
- Mensajes de commit con **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`).
- Integración mediante **Pull Requests** revisados por el equipo.
