# MESAPLAY_Sprint0B_Postgres_DockerCompose_y_Conexion_SpringBoot

_Fuente: `MESAPLAY_Sprint0B_Postgres_DockerCompose_y_Conexion_SpringBoot.pdf`_

MESAPLAY

Sprint 0B — PostgreSQL en Docker + Conexión Spring Boot
Objetivo: levantar PostgreSQL con docker-compose dentro de la estructura del repositorio y
conectar el backend (Java 21 + Spring Boot + Maven) usando drivers y configuración estándar.
Este paso elimina el error de DataSource y deja el proyecto listo para JPA.


---

1. Estructura de carpetas (dentro del monorepo)

Usaremos la carpeta 'infra/docker' para contener los archivos de infraestructura local. Así backend
y frontend quedan limpios.

         mesaplay/
           backend/
             mesaplay-backend/
           infra/
             docker/
               docker-compose.yml
               .env               (opcional, recomendado)
           docs/



2. Crear docker-compose.yml para PostgreSQL

Crea el archivo: infra/docker/docker-compose.yml

         version: "3.9"
         services:
           postgres:
             image: postgres:16
             container_name: mesaplay-postgres
             restart: unless-stopped
             environment:
               POSTGRES_DB: mesaplay
               POSTGRES_USER: mesaplay
               POSTGRES_PASSWORD: mesaplay
             ports:
               - "5432:5432"
             volumes:
               - mesaplay_pgdata:/var/lib/postgresql/data

         volumes:
           mesaplay_pgdata:

Notas:

• Usamos Postgres 16 (estable) y un volumen nombrado para persistencia.

• Usuario/clave simples para DEV. En producción se manejarán secretos.


3. Levantar PostgreSQL con docker-compose

Desde la terminal en VS Code, ubicado en la carpeta del compose:

         cd infra/docker
         docker compose up -d
         docker compose ps

Si quieres ver logs:

         docker compose logs -f postgres



4. Probar conexión a Postgres (opcional pero recomendado)

Si tienes psql en tu máquina:


---

        psql -h localhost -p 5432 -U mesaplay -d mesaplay

Alternativa con Docker (sin instalar psql):

        docker exec -it mesaplay-postgres psql -U mesaplay -d mesaplay
        \l
        \dt



5. Backend: verificar dependencias Maven

En el pom.xml del backend debes tener (por haber elegido JPA + PostgreSQL Driver):

        <!-- JPA -->
        <dependency>
          <groupId>org.springframework.boot</groupId>
          <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <!-- PostgreSQL Driver -->
        <dependency>
          <groupId>org.postgresql</groupId>
          <artifactId>postgresql</artifactId>
          <scope>runtime</scope>
        </dependency>

Si ya están, no toques nada. Si no están, los agregamos.


6. Configurar application.properties (o application.yml)

En backend/src/main/resources/application.properties agrega:

        spring.application.name=mesaplay-backend
        server.port=8080

        spring.datasource.url=jdbc:postgresql://localhost:5432/mesaplay
        spring.datasource.username=mesaplay
        spring.datasource.password=mesaplay

        spring.jpa.hibernate.ddl-auto=update
        spring.jpa.open-in-view=false

        # Logging útil en DEV (opcional)
        spring.jpa.show-sql=true
        spring.jpa.properties.hibernate.format_sql=true

Importante: si antes pusiste la línea de excluir DataSourceAutoConfiguration, debes eliminarla
ahora:

        spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration



7. Levantar backend conectado a Postgres

Desde la carpeta del backend:

        cd backend/mesaplay-backend
        mvn clean test -DskipTests
        mvn spring-boot:run -DskipTests

Si todo está bien, el error de DataSource desaparece.


---

8. Crear endpoint /health (para validar fin a fin)

Crea: src/main/java/.../modules/health/HealthController.java (ajusta tu package)

        @RestController
        public class HealthController {
          @GetMapping("/health")
          public String health() { return "OK"; }
        }

Prueba en: http://localhost:8080/health (o /api/health si definiste prefijo).


9. Checklist del paso

■ docker compose up -d (postgres arriba)

■ application.properties con datasource

■ backend levanta sin error de DataSource

■ endpoint /health responde OK


10. Próximo paso recomendado (Sprint 1)

Crear primer módulo real: venues (locales) + entidad Venue + repositorio JPA + migración inicial
(opcional).


---


