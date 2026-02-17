# Sprint 0 - Setup Base (Windows + VS Code)

## Prerrequisitos
- Docker Desktop en ejecución.
- Java 21 instalado y disponible en `PATH`.
- Maven Wrapper disponible en `backend/mesaplay-backend`.
- VS Code abierto en la raíz del monorepo.

## 1) Configurar variables de entorno Docker
Desde la raíz del repo:

```powershell
Copy-Item .\infra\docker\.env.example .\infra\docker\.env
```

## 2) Levantar Postgres con Docker Compose

```powershell
Set-Location .\infra\docker
docker compose up -d
```

## 3) Verificar contenedor

```powershell
docker ps --filter "name=mesaplay_postgres"
docker logs mesaplay_postgres --tail 50
```

## 4) Correr backend Spring Boot
En otra terminal PowerShell:

```powershell
Set-Location <RUTA_DEL_REPO>\backend\mesaplay-backend
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="mesaplay"
$env:DB_USER="mesaplay_user"
$env:DB_PASSWORD="mesaplay_pass"
.\mvnw spring-boot:run
```

## 5) Comprobar health

```powershell
Invoke-WebRequest http://localhost:8080/health
Invoke-WebRequest http://localhost:8080/actuator/health
Invoke-WebRequest http://localhost:8080/actuator/info
```

## 6) Detener servicios Docker (opcional)

```powershell
Set-Location <RUTA_DEL_REPO>\infra\docker
docker compose down
```

## Solucion de problemas
Si aparece `password authentication failed` al correr el backend, probablemente hay un volumen previo de Postgres con credenciales antiguas.

```powershell
Set-Location <RUTA_DEL_REPO>\infra\docker
Copy-Item .\.env.example .\.env -Force
docker compose down -v
docker compose up -d
```
