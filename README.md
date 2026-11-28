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
├── api/                 # Backend — Spring Boot (API REST + capa de servicios + DAO)
├── frontend/            # Frontend — Next.js
├── db/                  # Scripts SQL de creación de tablas y seed de datos
├── docs/
│   └── diagramas/       # Diagramas de Diseño de Sistemas (Clases, DER, Despliegue y Secuencia)
├── .gitignore
└── README.md
```

## Casos de Uso en Alcance

| Código | Caso de Uso | Backend | Frontend |
| :--- | :--- | :---: | :---: |
| CU 01 | Autenticar usuario | Pendiente | Pendiente |
| CU 06 | Importar candidatos | Pendiente | Pendiente |
| CU 09 | Dar de alta puesto | Pendiente | Pendiente |
| CU 13 | Dar de alta competencia | Pendiente | — |
| CU 17 | Dar de alta factor | Pendiente | — |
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

- **DAO (Data Access Object)** — Capa de persistencia relacional.
- *(A completar con los 4 patrones adicionales seleccionados por el grupo).*

## Ejecución Local

> *(Se completará a medida que se inicialicen la base de datos, `/api` y `/frontend`.)*

### 1. Base de Datos y Seed

```bash
# Comando para crear esquema y ejecutar seed en /db
```

### 2. Backend (`/api`)

```bash
cd api
# ./mvnw spring-boot:run
```

### 3. Frontend (`/frontend`)

```bash
cd frontend
# npm install && npm run dev
```

### 4. Pruebas Unitarias

```bash
cd api
# ./mvnw test
```

## Endpoints de Ejemplo

> *(A documentar con ejemplos de requests/responses por cada CU y enlace a Swagger UI.)*

## Flujo de Trabajo con Git

- Ramas por funcionalidad desde `develop` (o `main`): `feat/<cu-o-modulo>`, `fix/<descripcion>`, `test/<modulo>`, `docs/<tema>`.
- Mensajes de commit con **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`).
- Integración mediante **Pull Requests** revisados por el equipo.
