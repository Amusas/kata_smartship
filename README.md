# SmartShip — MVP (Gestión de Envíos)

![SmartShip](./frontend/src/assets/logo.png)

Última actualización: 30 de abril de 2026

Resumen breve
------------
SmartShip es un MVP para gestión de paquetería que soporta el ciclo de vida de un
paquete desde `RECIBIDO` → `EN_TRANSITO` → `ENTREGADO`. Incluye backend en Java
(Spring Boot 3.x, soportando Java 21 y con opción de Kotlin) y frontend en Angular 17
con Standalone Components y Signals.

IA: Uso estratégico
-------------------
Se utilizó IA (Copilot, Codex, ChatGPT/Gemini) para acelerar generación de código,
generación de OpenAPI y tests base. En el apartado "IA Skill Log" figura la bitácora
de prompts y qué aportes fueron refactorizados manualmente por criterio senior.

Stack y versiones recomendadas
------------------------------
- Java: 21 (LTS) — probado con OpenJDK 21
- Spring Boot: 3.x (3.2+ recomendado)
- Kotlin: opcional, el proyecto está preparado para Kotlin en módulos futuros
- Node.js: 20.x (recomendado para Angular 17)
- npm / pnpm / yarn: npm 9+
- Angular: 17
- Docker: 24+
- Docker Compose: v2 (uso de `docker compose`) o `docker-compose` compatible

Estructura principal
--------------------
- `backend/` — aplicación Spring Boot (controladores, servicios, health endpoints, static openapi)
- `frontend/` — aplicación Angular 17 (standalone components, tests en Jasmine/Karma + Puppeteer helper)
- `docker-compose.yml` — orquesta backend + BD (MySQL por defecto) + frontend (opcional)

Ejecutar con Docker Compose (paso a paso)
---------------------------------------
1. Construir y levantar los servicios (en la raíz del repo):

```bash
# Con Docker Compose v2+ (recomendado)
docker compose up --build

# O con docker-compose clásico
docker-compose up --build
```

2. Acceso a servicios (puertos por defecto, revisa `docker-compose.yml`):
   - Backend: http://localhost:8080
   - Frontend (si se sirve por nginx): http://localhost:4200 o el puerto expuesto

Credenciales MySQL (por defecto para desarrollo/pruebas)
--------------------------------------------------
- Usuario: `root`
- Contraseña: `root`
- Base de datos: `smartship_dev`

Nota: Estos valores son para desarrollo. Cambia las credenciales en `docker-compose.yml`
o en `backend/src/main/resources/application.yml`/`application-dev.yml` antes de
usar en producción.

Comandos útiles local (sin Docker)
----------------------------------
- Backend (Gradle wrapper):

```bash
cd backend
./gradlew bootRun        # ejecutar app
./gradlew test           # ejecutar tests backend (JUnit 5 + Mockito)
```

- Frontend:

```bash
cd frontend
npm install
npm run test:ci          # tests headless (Puppeteer + Karma) y cobertura
npm run build            # compilar frontend
```

OpenAPI, Swagger UI y documentación
----------------------------------
El proyecto incluye un archivo OpenAPI 3.0.3 generado y servido estáticamente por
el backend en `/openapi/openapi.json` y una interfaz HTML en `/swagger.html` que
consume ese JSON. Accede a:

- Swagger UI: http://localhost:8080/swagger.html
- OpenAPI JSON: http://localhost:8080/openapi/openapi.json

Endpoints de Health
-------------------
- `GET /health` — estado general (200) con detalles. Ejemplo:

```json
{ "status": "UP", "details": { "db": "UP" } }
```

- `GET /health/readiness` — verifica conexión a la base de datos. Devuelve 200
  si la BD responde `SELECT 1`, de lo contrario 503 indicando dependencia crítica.

Requisitos funcionales — Implementación
--------------------------------------
1) Registro de Envíos
   - Endpoint `POST /packages` para crear paquetes. Payload obligatorio:
     `trackingId` (generado por servidor), `weight`, `dimensions` (formato NxNxN), `recipient`.
   - Endpoint `GET /packages` lista todos los paquetes.

2) Logistics Board
   - En el frontend `BoardComponent` (standalone) se muestran columnas por estado:
     `RECIBIDO`, `EN_TRANSITO`, `ENTREGADO` usando Signals y computeds.

3) Drag & Drop y regla de negocio
   - La UI permite arrastrar paquetes entre columnas. El backend valida la
     transición de estado y rechaza saltos no permitidos.
   - Regla obligatoria: NO se permite pasar directamente de `RECIBIDO` a `ENTREGADO`.
     El backend implementa la máquina de estados y responde 400 con mensaje de error
     si se intenta un salto ilegal.

4) Seguridad — JWT
   - Autenticación basada en JWT.
   - Roles: `ADMINISTRADOR` (puede crear paquetes) y `REPARTIDOR` (puede cambiar estados).
   - Interceptor añade `Authorization: Bearer <token>` y guard protege rutas UI.

Calidad y pruebas
-----------------
- Backend:
  - JUnit 5 + Mockito. Ejecutar: `./gradlew test`.
  - Los tests verifican la máquina de estados (casos permitidos y rechazos por salto).

- Frontend:
  - Jasmine + Karma; ejecución headless via Puppeteer helper (script `npm run test:ci`).
  - Se generan reportes de cobertura en `frontend/coverage` (HTML)
  - Se exige cobertura mínima del 80% en Statements, Branches, Functions y Lines.

Cómo se probó la regla de transición (ejemplo):

- Test unitario (backend): crea un paquete en `RECIBIDO`, intenta actualizar a
  `ENTREGADO` con PATCH `/packages/{id}/state` y espera `400 Bad Request`.

IA Skill Log (Bitácora de Prompts) — Detalle ampliado
----------------------------------------------------
Abajo se listan los prompts usados con formato: Contexto → Acción solicitada → Resultado esperado.

- Prompt 001 — Máquina de estados (Diseño de dominio)
  - Contexto: Necesitamos la lógica de transición de estados para paquetes
    (RECIBIDO, EN_TRANSITO, ENTREGADO) y reglas de negocio que impidan saltos
    ilegales entre estados.
  - Acción: "Diseña la máquina de estados para paquetes y devuelve una matriz
    de transiciones permitidas y los errores esperados cuando se intenta un salto ilegal."
  - Resultado esperado: Un diagrama y una lista clara de transiciones válidas,
    p. ej. RECIBIDO→EN_TRANSITO permitido; RECIBIDO→ENTREGADO NO permitido.

- Prompt 002 — OpenAPI (Contratos y seguridad)
  - Contexto: Necesitamos documentación OpenAPI que cubra `auth`, `packages` y
    `health`, incluyendo ejemplos y seguridad `bearerAuth` para endpoints protegidos.
  - Acción: "Genera un OpenAPI 3.0.3 JSON con paths `/auth/login`, `/packages`,
    `/packages/{id}/state`, `/health` y `/health/readiness`. Añade `bearerAuth` y
    ejemplos de request/response para cada path." 
  - Resultado esperado: Un `openapi.json` completo con `components/schemas`,
    ejemplos y `securitySchemes` listo para ser servido por el backend y consumido
    por `swagger.html`.

- Prompt 003 — Tests frontend (cobertura y ramas)
  - Contexto: `BoardComponent` contiene lógica de drag/drop, timers y ramificaciones
    por roles; necesitamos pruebas que eleven cobertura de branches.
  - Acción: "Escribe tests en Jasmine/Karma que cubran: submitCreate éxito/error,
    onDrop (early-return, cambio exitoso y error con mensaje), flash() con timers
    (usar `jasmine.clock()`), y ramas de `isAdmin`. Genera ejemplos de mocks para
    `PackageService` y `AuthService`."
  - Resultado esperado: Un conjunto de `spec.ts` que cubran las ramas críticas y
    permitan alcanzar >80% en Statements/Branches/Functions/Lines.

- Prompt 004 — CI / Headless testing
  - Contexto: En CI no hay navegador visible; `ChromeHeadless` puede fallar si no
    hay binario. Necesitamos ejecutar los tests headless reproduciblemente.
  - Acción: "Indica un script para lanzar Puppeteer en modo headless:'new',
    exportar `CHROME_BIN` y ejecutar `ng test --watch=false --browsers=ChromeHeadless`
    para generar cobertura. Provee un archivo `scripts/run-tests-with-puppeteer.js`."
  - Resultado esperado: Un helper que instala/usa Puppeteer y arranca Karma en CI,
    evitando el error `No binary for ChromeHeadless`.

Refactorizaciones realizadas (Criterio Senior)
--------------------------------------------
Se listan los cambios manuales realizados sobre código generado/ayudado por IA,
por razones de seguridad, calidad y compatibilidad (principalmente tests):

- Tests: Actualización por dependencias deprecadas
  - Problema: Algunas recomendaciones automáticas usaban `ChromeHeadless` sin un
    binario disponible en CI y opciones de Puppeteer obsoletas.
  - Acción/Refactor: Añadí `puppeteer` como devDependency y `scripts/run-tests-with-puppeteer.js`
    que lanza Chromium empaquetado por Puppeteer y exporta `process.env.CHROME_BIN`.
    Cambié la invocación para usar `headless: "new"` y ajusté Karma/launcher si hacía falta.
  - Resultado: Tests headless reproducibles en entornos CI/locales sin Chrome instalado.

- Tests: Temporizadores y timing
  - Problema: `flash()` usaba `setTimeout` sin estar testeado; tests anteriores fallaban
    por dependencias de tiempo real.
  - Acción/Refactor: Hice `flash()` compatible con `jasmine.clock()` en los `spec.ts`
    (o usé `fakeAsync`/`tick()` cuando fue más apropiado). Añadí tests que avanzan
    el reloj y asertan que los mensajes se limpian.
  - Resultado: Ramas de temporización cubiertas de manera determinista.

- TypeScript y typings
  - Problema: Predicados y tipos en algunos `spec.ts` provocaban errores TS2322/TS2552.
  - Acción/Refactor: Ajusté imports y tipos (`Router` importado en tests, spies tipados
    como `any` o `jasmine.SpyObj<T>` donde fue necesario). Simplifiqué assertions
    en tests para evitar inferencias problemáticas.
  - Resultado: Eliminados errores de compilación en la suite de tests.

- Seguridad JWT
  - Problema: `getRoles()` podía lanzar al decodificar tokens inválidos.
  - Acción/Refactor: Hice la función más defensiva (try/catch) y añadí tests que
    verifican tokens inválidos y tokens sin `roles` para cubrir ramas.
  - Resultado: Servicio de auth robusto frente a tokens malformados.

- Backend — validación de negocios
  - Problema: La IA generó transiciones iniciales; era necesario reforzar la
    validación para evitar saltos críticos.
  - Acción/Refactor: Implementé validación en el servicio de paquetes que
    verifica la transición solicitada contra la máquina de estados y retorna
    `400 Bad Request` cuando corresponde. Añadí tests unitarios que prueban
    la regla `RECIBIDO`→`ENTREGADO` (rechazado).
  - Resultado: Regla de negocio obligatoria probada y aplicada en el backend.

Otras mejoras sugeridas
----------------------
- Añadir badge de cobertura (Statements/Branches) en `README.md` mediante el
  servicio de cobertura que prefieras (Codecov, Coveralls o publicar HTML en GH Pages).
- Añadir Workflow de GitHub Actions para ejecutar `./gradlew test` y `npm run test:ci`
  y publicar reportes de cobertura.
- Convertir `frontend/swagger.html` y `backend/static/openapi/openapi.json` en
  artefactos desplegables (GH Pages o endpoint estático) y añadir enlaces
  directos desde el `README.md`.


Buenas prácticas y notas finales
-------------------------------
- Nunca uses credenciales por defecto en producción; usa secrets/variables de entorno.
- Registra los tokens JWT sólo en entorno seguro.
- Para CI recomiendo ejecutar:

```bash
# Backend tests
cd backend && ./gradlew test

# Frontend tests (headless)
cd frontend && npm ci && npm run test:ci
```