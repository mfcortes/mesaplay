# Leaders Builder - Pruebas Web/API

Fecha: 2026-02-17

## Objetivo

Validar la nueva dinamica:

- tipos de carta personalizados por restaurante
- lideres con 10 puntos exactos
- set de 10 cartas por lider
- dupla activa de 2 lideres

## Flujo recomendado en frontend

1. Login en `http://localhost:5173/login`
2. Ir a `Dashboard`
3. Crear tipo personalizado (opcional)
4. Crear lider con puntos sumando exactamente 10
5. Agregar cartas base al set del lider (maximo 10)
6. Seleccionar dupla activa (2 lideres distintos)

## Endpoints principales

- `GET /restaurantes/{codigoRestaurante}/tipos-carta`
- `POST /restaurantes/{codigoRestaurante}/tipos-carta`
- `POST /leaders`
- `GET /leaders/mine`
- `POST /leaders/{liderId}/set`
- `GET /leaders/{liderId}/set`
- `POST /leaders/active-duo`
- `GET /leaders/active-duo`

Todos requieren JWT en `Authorization: Bearer <token>`, excepto `GET /health` y `auth`.

## Reglas de negocio implementadas

- Distribucion de puntos del lider debe sumar `10`.
- Cada lider admite maximo `10` cartas en su set.
- No se puede repetir carta en el mismo set.
- No se puede repetir orden (1..10) en el mismo set.
- Dupla activa exige dos lideres distintos y del mismo restaurante.
