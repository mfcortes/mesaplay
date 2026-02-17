# mesaplay-frontend

Frontend inicial en React + TypeScript + Vite.

## Requisitos

- Node.js 20+
- Backend levantado en `http://localhost:8080`

## Instalacion

```powershell
cd frontend/mesaplay-frontend
npm install
```

## Ejecutar en desarrollo

```powershell
npm run dev
```

Abrir:

- `http://localhost:5173/login`
- `http://localhost:5173/register`
- `http://localhost:5173/forgot-password`
- `http://localhost:5173/dashboard`
- `http://localhost:5173/cards-lab`

## Flujo actual

- `login`: consume `POST /auth/login`
- `register`: consume `POST /auth/register`
- `forgot-password`: consume `POST /auth/forgot-password`
- `dashboard`: ruta protegida por sesion (JWT en localStorage), consume `GET /cartas`
- `dashboard`: ruta protegida por sesion (JWT en localStorage), permite:
  - listar cartas base
  - crear tipos de carta por restaurante
  - crear lideres con regla de 10 puntos
  - armar set de cartas por lider (hasta 10)
  - seleccionar dupla activa de 2 lideres
  - editar perfil estético del restaurante
  - generar imagen IA por carta (`RASTER_MVP` o `SVG_SPEC_V1`)
  - consultar historial/versiones de imagen por carta
- `cards-lab`: modelado visual de componente carta para iterar UI antes de la dinamica de juego
