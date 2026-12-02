# ERP Meseta · Ventas y facturación · Grupo 3

Repositorio del módulo **Ventas y facturación** del ERP «Meseta», desarrollado por el Grupo 3.

- **Backend:** `ventas-service` · Spring Boot 4.2.0 · Java 21 · Maven · MySQL 8.4
- **Frontend:** `ventas-web` · HTML5 · CSS3 · JavaScript ES · `fetch`
- **API:** puerto `8083`
- **Frontend:** puerto `8093`
- **Base de datos:** `ventas-db` · base `ventas`
- **Red Docker:** `erp-net`

> Estado: **Sprint 0 · preparación del proyecto**.
> El tablero de tareas está en GitHub Projects: _pendiente de enlazar_.

## Equipo

| Paquete | Alumno/a | Backend | Frontend |
|---|---|---|---|
| A | _pendiente_ | Pedidos, líneas, totales, validaciones CRM/RRHH | Listado y formulario de pedidos |
| B | _pendiente_ | Estados, servicio, integración con Inventario | Detalle y transiciones |
| C | _pendiente_ | Facturas, cobros, numeración y anulación | Facturas y cobros |
| D | _pendiente_ | Estadísticas, CSV, CORS y Docker | Dashboard y layout |

## Estructura

```text
erp-ventas/
├─ ventas-service/        # Backend Spring Boot
├─ ventas-web/            # Frontend HTML/CSS/JS
├─ docs/                  # Análisis, OpenAPI, Postman y manuales
├─ docker-compose.yml     # Se completa en el Sprint 2
├─ .env.example
└─ README.md
```

## Requisitos

- Java 21
- Maven 3.9+ o el wrapper `mvnw`
- MySQL 8.4 (local o Docker)
- Docker y Docker Compose v2
- Git

## Ejecución local

> Se completará cuando el esqueleto de Spring Boot esté creado (Fase 0.3).

```bash
cd ventas-service
./mvnw spring-boot:run
```

Para arrancar con stubs de integración:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=stub
```

## Base de datos de desarrollo

Para la primera prueba solo se necesita MySQL. Se levanta con:

```bash
cp .env.example .env
docker compose -f docker-compose.dev.yml up -d
```

Queda escuchando en `localhost:3307` para no chocar con un MySQL local en el puerto 3306. La configuración por defecto del backend ya apunta a ese puerto, así que basta con:

```bash
cd ventas-service
./mvnw spring-boot:run
```

En PowerShell:

```powershell
cd ventas-service
.\mvnw.cmd spring-boot:run
```

Para arrancar con stubs:

```powershell
$env:SPRING_PROFILES_ACTIVE="stub"
.\mvnw.cmd spring-boot:run
```

## Docker del módulo completo

> Se completará en el Sprint 2, cuando existan el Dockerfile del backend, el del frontend y `ventas-web`.

```bash
docker compose up -d
```

## Variables de entorno

| Variable | Ejemplo | Uso |
|---|---|---|
| `SERVER_PORT` | `8083` | Puerto del microservicio |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://ventas-db:3306/ventas` | Conexión a la BD |
| `SPRING_DATASOURCE_USERNAME` | `erp` | Usuario de la BD |
| `SPRING_DATASOURCE_PASSWORD` | `change_me` | Contraseña de la BD |
| `CRM_SERVICE_URL` | `http://crm-service:8081` | URL base de CRM |
| `INVENTARIO_SERVICE_URL` | `http://inventario-service:8082` | URL base de Inventario |
| `RRHH_SERVICE_URL` | `http://rrhh-service:8085` | URL base de RRHH |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:8080,http://localhost:8093` | Orígenes permitidos |

No se debe versionar el archivo `.env`. Solo se versiona `.env.example`.

## Flujo de trabajo

- `main`: estable, solo por pull request.
- `develop`: integración del grupo.
- `feature/<clave>-<slug>`: una rama por historia.
- Commits con Conventional Commits.
- PR a `develop` con al menos una revisión.
- Al final de cada sprint: PR de `develop` a `main`, tag `v0.1` o `v1.0`.

## Integraciones del módulo

| Código | Consumidor | Proveedor | Uso |
|---|---|---|---|
| I1 | Ventas | CRM | Validar cliente ACTIVO |
| I2 | Ventas | Inventario | Precio, IVA, stock y movimientos |
| I3 | Ventas | RRHH | Validar comercial |
| I6 | CRM | Ventas | Historial de pedidos y facturas |
| I9 | RRHH | Ventas | Ventas por comercial para comisiones |

## Documentación

- `docs/README.md`: índice de documentación pendiente.
- `docs/INTEGRACIONES.md`: estado de las integraciones y stubs (se crea en Fase 0.5).
- `docs/openapi.yaml`: contrato del módulo (se crea en Fase 0.4).
- UML: no requerido por confirmación del profesor (2026-11-30).

## Uso de IA

> Pendiente de completar al final del proyecto: herramienta utilizada y para qué.

## Enlaces

- Repositorio: https://github.com/danielordaz/erp-ventas
- GitHub Project: _pendiente_
- Repositorio común `erp-integracion`: _pendiente_
