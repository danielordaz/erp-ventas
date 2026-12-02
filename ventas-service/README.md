# `ventas-service`

Backend Spring Boot del módulo de Ventas.

> Creado en la **Fase 0.3** con Spring Boot 4.2.0, Java 21 y Maven.
> Estructura: `config`, `controller`, `dto`, `service`, `repository`, `model`, `client` y `exception`.
>
> El PDF indica Spring Boot 3.x; el grupo ha elegido 4.2.0 y queda pendiente confirmarlo con el profesor.
> Si se exige 3.x, cambiar el parent a 3.5.16 y springdoc a 2.8.17.

## Requisitos

- JDK 21 (`C:\Program Files\Java\jdk-21` en este equipo).
- MySQL 8.4 para ejecución real.
- Docker opcional para levantar MySQL.

## Base de datos local

Desde la raíz del repositorio, levanta solo MySQL con:

```bash
cp .env.example .env
docker compose -f docker-compose.dev.yml up -d
```

El contenedor escucha en `localhost:3307` para no chocar con un MySQL local en el 3306.

La configuración por defecto de `application.properties` ya apunta a `localhost:3307/ventas` con usuario `erp` y contraseña `erp`, así que basta con:

```powershell
.\mvnw.cmd spring-boot:run
```

Si usas otro puerto o credenciales, sobrescribe con `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.

## Arranque

Con JDK 21:

```bash
./mvnw spring-boot:run
```

- Puerto: `8083`
- Health: `http://localhost:8083/actuator/health`
- Swagger: `http://localhost:8083/swagger-ui.html`
- OpenAPI: `http://localhost:8083/v3/api-docs`

## Tests

Los tests usan H2 en memoria con modo MySQL; no necesitan MySQL levantado.

```bash
./mvnw test
```

## Perfil `stub`

Se usa para trabajar sin los servicios de CRM, Inventario y RRHH:

```powershell
$env:SPRING_PROFILES_ACTIVE="stub"
.\mvnw.cmd spring-boot:run
```

En Bash:

```bash
SPRING_PROFILES_ACTIVE=stub ./mvnw spring-boot:run
```
