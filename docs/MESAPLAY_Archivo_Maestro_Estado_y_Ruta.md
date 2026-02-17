# MESAPLAY - Archivo Maestro de Estado y Ruta

Fecha de corte: 2026-02-17 (actualizado)  
Ubicacion: `docs/MESAPLAY_Archivo_Maestro_Estado_y_Ruta.md`

## 1. Proposito

Este documento consolida:

- Lo que ya esta desarrollado en el repositorio (estado real de codigo).
- La brecha entre lo desarrollado y la vision de `MESAPLAY_Biblia_Definitiva_Completa_v3.md`.
- Los siguientes pasos recomendados, ordenados por prioridad.

## 2. Resumen Ejecutivo

Estado general actual: **Base tecnica funcional de backend + infraestructura local lista + primer modulo real (`cartas`) ya implementado**.

Lo mas relevante:

- Monorepo organizado por dominios: `backend`, `frontend`, `infra`, `api-contract`, `docs`.
- Backend Spring Boot operativo con perfiles `dev` y `test`, Flyway y JPA.
- Infra local con PostgreSQL 16 por Docker Compose.
- Modulo `cartas` implementado con CRUD completo (crear, listar, obtener por id, actualizar, eliminar).
- Manejo global de errores y validaciones basicas.
- Modelo inicial de autenticacion y acceso por restaurante/codigo nocturno implementado.
- JWT real implementado (token firmado) con seguridad stateless en backend.
- Frontend base en React + TypeScript iniciado para login/registro/recuperacion y laboratorio visual de cartas.
- Refactor inicial de dinamica de construccion:
  - tipos de carta personalizables por restaurante,
  - carta lider con distribucion exacta de 10 puntos,
  - set por lider de hasta 10 cartas base,
  - seleccion de dupla activa de 2 lideres por dia.
- Pipeline base de arte IA implementado:
  - perfil estético por restaurante,
  - versionado de imágenes por carta,
  - proveedor desacoplado (mock/OpenAI),
  - modo preparado para evolución a SVG paramétrico.

Principal brecha:

- Falta cerrar el producto jugable end-to-end (motor de partida/mesa, multitenencia robusta, analitica y cobertura de pruebas automatizadas).

## 3. Estado Concreto por Componente

## 3.1 Estructura de Repositorio

- `api-contract/openapi.yml`: actualizado con `/health` y CRUD de `/cartas`.
- `backend/mesaplay-backend`: implementado y con estructura por capas basica.
- `frontend/mesaplay-frontend`: app React funcional en etapa MVP.
- `infra/docker/docker-compose.yml`: Postgres 16 configurado.
- `docs/`: documentacion estrategica y tecnica inicial.

## 3.2 Backend (Implementado)

Stack confirmado en `backend/mesaplay-backend/pom.xml`:

- Java 21
- Spring Boot 3.5.0
- Spring Web
- Validation
- Spring Data JPA
- Actuator
- Flyway + soporte PostgreSQL
- Driver PostgreSQL
- Lombok
- Test con Spring Boot Test + H2 (perfil `test`)

Endpoints implementados:

- `GET /health` en `backend/mesaplay-backend/src/main/java/com/example/mesaplay/mesaplay_backend/health/HealthController.java`
- `POST /cartas` en `backend/mesaplay-backend/src/main/java/com/example/mesaplay/mesaplay_backend/cartas/CartaController.java`
- `GET /cartas` en `backend/mesaplay-backend/src/main/java/com/example/mesaplay/mesaplay_backend/cartas/CartaController.java`
- `GET /cartas/{id}` en `backend/mesaplay-backend/src/main/java/com/example/mesaplay/mesaplay_backend/cartas/CartaController.java`
- `PUT /cartas/{id}` en `backend/mesaplay-backend/src/main/java/com/example/mesaplay/mesaplay_backend/cartas/CartaController.java`
- `DELETE /cartas/{id}` en `backend/mesaplay-backend/src/main/java/com/example/mesaplay/mesaplay_backend/cartas/CartaController.java`

Logica y acceso a datos:

- Capa de servicio: `CartaService` con create/update/delete y validacion de codigo unico (`existsByCodigo`, `existsByCodigoAndIdNot`).
- Capa de repositorio: `CartaRepository` (JPA) con reglas de existencia para create/update.
- Entidad: `Carta` con campos de negocio y metadatos (`createdAt`, `updatedAt`), con mapeo JSONB para `tags`, `stats`, `efectos`.
- Manejo de errores:
  - `ConflictException` -> 409
  - `ResourceNotFoundException` -> 404
  - validacion request (`MethodArgumentNotValidException`) -> 400
  - centralizado en `GlobalExceptionHandler`.

## 3.3 Base de Datos y Migraciones

Migraciones Flyway detectadas:

- `V1__init.sql`: crea tablas base (`locales`, `usuarios`, `barajas`, `cartas`) en forma inicial.
- `V2__cartas.sql`: redefine `cartas` con estructura mas completa y campos JSONB.

Estado actual:

- Existe base para evolucion de dominio.
- El modulo `cartas` ya esta alineado con tabla avanzada (V2).
- `locales`, `usuarios`, `barajas` existen solo como tablas iniciales, sin modulo Java activo aun.

## 3.4 Infraestructura

En `infra/docker/docker-compose.yml`:

- Servicio `postgres` con imagen `postgres:16`
- Variables por `.env`
- Puerto `5432:5432`
- Volumen persistente `mesaplay_pgdata`

Configuracion backend:

- `application.yml`: perfil default `dev`, Flyway activo, Actuator health/info.
- `application-dev.yml`: datasource PostgreSQL por variables de entorno con defaults para desarrollo local.
- `application-test.yml`: datasource H2 en memoria.
- `.vscode/launch.json`: configuracion de arranque directo del backend desde VS Code.
- `.vscode/tasks.json`: tareas para iniciar backend y ejecutar pruebas API.
- `scripts/start-backend-dev.ps1`: arranque backend cargando `.env`.
- `scripts/probar-api.ps1`: smoke test API (health + cartas).

## 3.5 Frontend

Estado: **Iniciado funcionalmente (MVP base)**.

- Stack: React + TypeScript + Vite.
- Rutas disponibles:
  - `/login`
  - `/register`
  - `/forgot-password`
  - `/dashboard` (protegida por sesion JWT)
  - `/cards-lab`
- Conectado a backend para auth:
  - `POST /auth/login`
  - `POST /auth/register`
  - `POST /auth/forgot-password`

## 3.6 Contrato API

Estado: **Sincronizado con backend actual del modulo `cartas`**.

- `api-contract/openapi.yml` define `health`, `auth`, `cartas`, `restaurantes`, `leaders` y `art`.
- Incluye esquemas de request/response, errores y seguridad Bearer JWT para rutas protegidas.
- Swagger UI disponible en `http://localhost:8080/swagger` usando `backend/mesaplay-backend/src/main/resources/static/openapi.yml`.
- Incluye tambien endpoints de `auth` y `restaurantes` para el inicio de frontend.

## 3.7 Calidad y Pruebas

Actualmente:

- Existe un test de contexto: `MesaplayBackendApplicationTests`.
- No hay tests de negocio para `cartas` (servicio/controlador/repositorio).
- No hay coleccion de pruebas E2E/API publicada.
- Validacion manual exitosa en entorno local: `POST/GET/PUT/DELETE` de `cartas`.
- Validacion manual de auth pendiente de ejecucion final (register/login/forgot) tras migracion V3.
- Guion de pruebas: `docs/auth-restaurante-testing.md`.
- Guion de pruebas builder lideres: `docs/leaders-builder-testing.md`.
- Guion de pipeline arte IA: `docs/art-generation-pipeline.md`.

## 3.8 Modelo de Datos de Acceso (Nuevo)

Nuevas tablas en migracion `V3__auth_restaurante_y_mazos.sql`:

- `restaurantes`
- `usuarios_cuenta`
- `restaurante_codigos_noche`
- `mazos`
- `usuario_accesos_restaurante`
- `password_reset_tokens`

Nuevas tablas de dinamica de armado:

- `tipos_carta_restaurante`
- `cartas_lider`
- `lider_set_cartas`
- `dupla_lider_activa`

Nuevas tablas de arte IA:

- `restaurante_estetica`
- `carta_imagenes`

Regla implementada:

- El login/registro exige `restauranteCodigo` + `codigoNoche` valido para la fecha actual.
- Si valida, se registra acceso diario del jugador y queda asociado a su mazo inicial.
- Las rutas `/cartas/**` y `POST /restaurantes/{codigoRestaurante}/codigos-noche` requieren header `Authorization: Bearer <JWT>`.
- Nuevas rutas protegidas para construccion: `/leaders/**` y `/restaurantes/{codigoRestaurante}/tipos-carta`.
- Nuevas rutas de arte:
  - `PUT/GET /restaurantes/{codigoRestaurante}/estetica`
  - `POST /cartas/{id}/imagenes/generar`
  - `GET /cartas/{id}/imagenes`

Nota tecnica de esta revision:

- En este entorno no fue posible ejecutar tests Maven completos por restriccion de red para descargar dependencias.

## 4. Brecha contra Vision de la Biblia

Vision objetivo (Biblia) vs estado actual:

- Arquitectura robusta inicial: **parcialmente cumplida** (backend base y DB ok).
- Seguridad Spring Security + JWT: **implementado base** (pendiente roles/permisos finos y refresh token).
- Modelo por local / preparacion multi-tenant: **solo base inicial de tabla `locales`**, sin logica de aislamiento ni tenancy.
- Frontend base: **iniciado** (auth, dashboard builder y arte IA; falta flujo completo de juego).
- Motor de juego completo (partida, reglas, energia, efectos): **no implementado**.
- Integracion consumo real local: **no implementado**.
- Ranking/torneos/eventos: **no implementado**.
- Analitica y metricas de negocio: **no implementado**.

## 5. Siguientes Pasos Recomendados (Guia Operativa)

Prioridad definida para mover el proyecto de "base tecnica" a "MVP jugable".

## Fase 1 - Consolidar base actual (alta prioridad)

1. **Congelar contrato API real**
   - Completar `api-contract/openapi.yml` con `/health` y `/cartas`.
   - Definir esquemas `CartaCreateRequest`, `CartaResponse`, errores estandar.
2. **Cerrar calidad del modulo `cartas`**
   - Tests unitarios de `CartaService`.
   - Tests web (`MockMvc`) de `CartaController`.
   - Casos minimos: create ok, codigo duplicado, validaciones, getById no encontrado.
3. **Normalizar configuracion de desarrollo**
   - Agregar instrucciones unicas de arranque en un README raiz.
   - Verificar consistencia de `.env.example` con `application-dev.yml`.

## Fase 2 - Seguridad y multitenencia basica

1. **Implementar seguridad base**
   - Spring Security + JWT (auth y autorizacion inicial).
   - Endpoints publicos vs privados.
2. **Introducir `local` como eje de negocio**
   - Crear modulo `locales` (entidad, repositorio, servicio, controlador).
   - Relacionar `cartas` a `local` (si aplica al modelo elegido de inicio).
3. **Auditoria minima**
   - Campos creador/modificador o trazabilidad basica para operaciones clave.

## Fase 3 - Dominio MVP del juego

1. **Modulos nucleares**
   - `usuarios`
   - `barajas`
   - `partidas`
2. **Reglas de juego iniciales**
   - Flujo 1v1 simplificado.
   - Turnos, energia/costo, uso de cartas.
3. **Persistencia de resultados**
   - Estado de partida, resultado y estadisticas base.

## Fase 4 - Frontend MVP + integracion

1. Crear app frontend base (PWA) y autenticar contra backend.
2. Pantallas minimas:
   - login
   - listado/gestion de cartas
   - crear partida simple
3. Integrar con contrato OpenAPI para evitar desalineacion API/UI.

## 6. Checklist de Control Semanal

Usar esta lista para revisar estado cada semana:

- [ ] OpenAPI actualizado segun endpoints reales.
- [x] OpenAPI actualizado segun endpoints reales de `health` y `cartas`.
- [ ] Modulos nuevos con tests minimos.
- [ ] Migraciones Flyway versionadas por cambio de esquema.
- [ ] Seguridad activa en endpoints no publicos.
- [ ] Frontend integrado al menos con health/auth/cartas.
- [ ] Documento maestro actualizado con fecha y avances.

## 7. Estado Actual (Semaforo)

- Infra local (Docker + Postgres): **Verde**
- Backend base Spring Boot: **Verde**
- Modulo `cartas`: **Verde funcional** (CRUD operativo, falta cobertura automatizada y contrato OpenAPI)
- Contrato OpenAPI: **Verde** (alineado a endpoints actuales)
- Frontend: **Amarillo+** (dashboard permite auth, builder de lideres y arte IA)
- Generacion de arte IA: **Amarillo+** (pipeline y UI base listos; falta cola async real y selector avanzado de versiones)
- Seguridad JWT: **Amarillo** (implementada base; pendiente roles/permisos finos y refresh token)
- Dominio de juego MVP: **Rojo**

## 8. Proxima Meta Recomendada (1 semana)

Objetivo corto sugerido:

**"Dejar `cartas` como modulo de referencia completo"**:

1. OpenAPI de `cartas` completo.
2. Tests de `cartas` pasando.
3. README de arranque unico + ejemplo de requests.
4. Base para repetir patron en `locales`.

Con eso, el proyecto pasa de base tecnica suelta a plantilla de desarrollo repetible para todos los modulos del MVP.
