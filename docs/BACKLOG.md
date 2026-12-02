# Backlog inicial · Ventas · Grupo 3

> Backlog de referencia para crear las issues de GitHub.
>
> **No crear todo de golpe.** GitHub solo debe contener el trabajo que está en el sprint actual o que se va a empezar en breve. Este documento guarda las ideas y el resto de historias hasta que toque.
>
> GitHub asigna números automáticamente (`#1`, `#2`...). Los códigos `[A0]`, `[A1]`... son solo referencias humanas; para la rama usa el número real de la issue.
>
> No se usan story points ni campo `Estimate`: se planifica por prioridad y por tamaño de la historia.

## Épicas

| Ref. | Título | Etiqueta | Contenido |
|---|---|---|---|
| E-A1 | Pedidos de venta | `epic` | Alta, edición, listado, detalle y totales |
| E-A2 | Validaciones e integraciones | `epic` | I1 CRM, I2 Inventario, I3 RRHH y errores |
| E-A3 | Frontend de pedidos | `epic` | Listado, formulario, líneas dinámicas y totales |
| E-A4 | Calidad y documentación | `epic` | Tests, Postman, README y demo |
| E-B | Estados y servicio del pedido | `epic` | Máquina de estados, I2 y 409 de stock |
| E-C | Facturación y cobros | `epic` | Facturas, cobros, numeración y anulación |
| E-D | BI, CORS y Docker | `epic` | Estadísticas, CSV, dashboard y despliegue |

## Sprint 0

| Ref. | Título | Componente | Prioridad |
|---|---|---|---|
| A0 | Estructura del repositorio y README | Docs | Alta |
| A1 | Esqueleto Spring Boot y configuración | Backend | Alta |
| A3 | OpenAPI de pedidos | Docs | Alta |
| A4 | Stubs de CRM, Inventario y RRHH | Integraciones | Alta |
| A5 | Colección Postman inicial | Docs | Media |

## Sprint 1

| Ref. | Título | Componente | Prioridad |
|---|---|---|---|
| A6 | Crear pedido en borrador | Backend | Alta |
| A7 | Editar pedido en borrador | Backend | Alta |
| A8 | Calcular totales con BigDecimal | Backend | Alta |
| A9 | Validar cliente y comercial (I1, I3) | Integraciones | Alta |
| A10 | Copiar datos del producto (I2) | Integraciones | Alta |
| A11 | Listado de pedidos con filtros | Backend | Media |
| A12 | Frontend: listado de pedidos | Frontend | Media |
| A13 | Frontend: formulario con líneas dinámicas | Frontend | Alta |
| A14 | Tests y Postman de pedidos | Docs | Media |
| A15 | 503 controlado si falla un servicio | Integraciones | Alta |

## Pendiente de contrato (Sprint 2)

| Ref. | Título | Componente | Prioridad |
|---|---|---|---|
| A4b | Revisar `RestClient` contra contratos reales | Integraciones | Alta |

> A4b no se cierra hasta comparar los DTOs y el mapping de los tres `RestClient`
> con los `openapi.yaml` reales de CRM, RRHH e Inventario. Los clientes actuales
> usan el contrato provisional de `docs/INTEGRACIONES.md`.

## Placeholders de B, C y D

Estas issues se dejan en **Backlog** y las detalla cada responsable:

| Ref. | Título | Etiqueta | Nota |
|---|---|---|---|
| B0 | Estados, servicio e integración con Inventario | `backend` | Pendiente de detallar por B |
| C0 | Facturación, cobros y numeración | `backend` | Pendiente de detallar por C |
| D0 | Estadísticas, CORS, Docker y dashboard | `backend` | Pendiente de detallar por D |

## Orden de creación recomendado

1. No crear las 7 épicas de golpe. Usa este documento como backlog de ideas.
2. Crea solo la primera historia que vayas a empezar: `[A3] OpenAPI de pedidos`.
3. Añádela al GitHub Project, asígnale `Sprint 0`, `Component` y `Priority`, y muévela a `En curso` cuando empieces.
4. Crea la siguiente historia cuando vayas a trabajarla o en el sprint planning.
5. Crea una épica solo cuando tenga al menos 2–3 historias hijas reales; no hace falta crear épicas vacías.
6. En el sprint planning, detalla solo lo que se vaya a hacer; la tarjeta pasa a `En curso` cuando se empieza.

> **UML:** el profesor confirmó que no hacen falta diagramas (2026-11-30). Se omite el diagrama de clases y los demás UML. El PDF los pedía, pero se sigue la indicación del profesor.

## Cuerpo recomendado para una issue

```markdown
## Historia

Como comercial quiero crear un pedido en borrador para preparar una venta.

## Criterios de aceptación

- [ ] El pedido se crea en estado BORRADOR.
- [ ] Se valida que el cliente existe y está ACTIVO (I1).
- [ ] Se valida que el comercial existe y tiene rol COMERCIAL (I3).
- [ ] Se copian descripción, precio e IVA desde Inventario (I2).
- [ ] Los totales se calculan con BigDecimal y HALF_UP.
- [ ] Cliente inexistente → 404; inactivo → 409; RRHH caído → 503.
- [ ] Tests y Postman actualizados.
```
