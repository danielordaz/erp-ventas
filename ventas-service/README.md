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

Opción rápida con Docker:

```bash
docker run --name ventas-mysql \
  -e MYSQL_DATABASE=ventas \
  -e MYSQL_USER=erp \
  -e MYSQL_PASSWORD=erp \
  -e MYSQL_ROOT_PASSWORD=root \
  -p 3306:3306 \
  -d mysql:8.4
```

La configuración por defecto de `application.properties` apunta a `localhost:3306/ventas` con usuario `erp` y contraseña `erp`. En Docker se sobrescribe con variables de entorno.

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

Se usará a partir de la Fase 0.5 para trabajar sin los servicios de CRM, Inventario y RRHH:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=stub
```
