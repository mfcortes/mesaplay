# Art Generation Pipeline (OpenAI + SVG Roadmap)

Fecha: 2026-02-17

## Objetivo

Generar arte de cartas en forma dinamica segun:

- criterios de la carta (tipo, rareza, historia),
- descripcion del cliente,
- estetica propia del restaurante/bar.

## Estado implementado

Se implementaron 4 pilares:

1. **Modelo de datos**
   - `restaurante_estetica`: perfil visual por restaurante.
   - `carta_imagenes`: historial/versionado de generaciones por carta.

2. **Perfil visual por restaurante**
   - Endpoint:
     - `GET /restaurantes/{codigoRestaurante}/estetica`
     - `PUT /restaurantes/{codigoRestaurante}/estetica`
   - Campos:
     - `palette`, `mood`, `referencias`, `negativePrompt`, `logoRules`, `estiloPrincipal`.

3. **Generación desacoplada por proveedor**
   - Endpoint:
     - `POST /cartas/{id}/imagenes/generar`
   - Servicio `CartaArtService` usa interfaz `ImageGenerationProvider`.
   - Implementación actual:
     - `HybridImageGenerationProvider`:
       - modo `mock` (default local)
       - modo `openai` (si existe `OPENAI_API_KEY`)

4. **Preparación para SVG paramétrico**
   - En cada versión se guarda `svg_spec_json`.
   - Modos:
     - `RASTER_MVP` (imagen raster para validación rápida)
     - `SVG_SPEC_V1` (especificación para renderer SVG futuro)

## Configuración

En `application.yml`:

```yaml
app:
  art:
    provider: ${ART_PROVIDER:mock}
    openai:
      api-key: ${OPENAI_API_KEY:}
      model: ${OPENAI_IMAGE_MODEL:gpt-image-1}
```

## Flujo recomendado (MVP)

1. Ajustar perfil visual del restaurante (`PUT /estetica`).
2. Crear/editar carta base.
3. Generar arte (`POST /cartas/{id}/imagenes/generar`).
4. Consultar historial (`GET /cartas/{id}/imagenes`).
5. Elegir versión final para mostrar en frontend.

## Integracion frontend actual

- La vista `dashboard` ya incluye:
  - formulario de perfil visual (`palette`, `mood`, `referencias`, etc.),
  - selector de carta y modo de generación (`RASTER_MVP` / `SVG_SPEC_V1`),
  - historial de versiones por carta con link de imagen.
- Archivo principal:
  - `frontend/mesaplay-frontend/src/pages/DashboardPage.tsx`

## Próximos pasos recomendados

1. Cola async real (job queue) para no generar dentro del request.
2. Subida de imágenes a storage persistente (S3/Cloudinary).
3. Selector avanzado de versiones en frontend (comparador lado a lado y marcar favorita).
4. Renderer SVG propio a partir de `svg_spec_json`.
5. Cuotas y control de costos por restaurante.
