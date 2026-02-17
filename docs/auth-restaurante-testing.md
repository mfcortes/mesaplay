# Auth y Restaurante - Pruebas Rapidas

Fecha: 2026-02-17

## Precondiciones

- Backend levantado en `http://localhost:8080`
- Migracion `V3__auth_restaurante_y_mazos.sql` aplicada
- Restaurante semilla: `MUNDOCARTA`
- Codigo nocturno semilla (fecha actual): `NOCHE123`

## 1) Registro

`POST /auth/register`

```json
{
  "nombre": "Marco",
  "email": "marco@example.com",
  "password": "abc12345",
  "restauranteCodigo": "MUNDOCARTA",
  "codigoNoche": "NOCHE123"
}
```

Esperado: `200` con `usuarioId`, `sessionToken` y `mazoId`.

## 2) Login

`POST /auth/login`

```json
{
  "email": "marco@example.com",
  "password": "abc12345",
  "restauranteCodigo": "MUNDOCARTA",
  "codigoNoche": "NOCHE123"
}
```

Esperado: `200` con datos de usuario/restaurante/mazo.

## 3) Recuperar password

`POST /auth/forgot-password`

```json
{
  "email": "marco@example.com"
}
```

Esperado: `200` con `message` y `resetTokenPreview` (solo entorno dev).

## 4) Crear codigo nocturno de restaurante

`POST /restaurantes/MUNDOCARTA/codigos-noche`

```json
{
  "codigo": "NOCHE999",
  "fechaOperacion": "2026-02-18"
}
```

Esperado: `201` con el nuevo codigo.
