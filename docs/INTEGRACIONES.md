# Integraciones del módulo de Ventas

> Estado de los contratos y de los stubs. Los contratos reales viven en
> `erp-integracion/contratos/` y los mantiene el comité de integración.
> Este documento es nuestra vista de consumidor y puede cambiar cuando el
> proveedor publique su `openapi.yaml`.

## 1. Resumen

| Código | Ventas es... | Servicio | Endpoint | Para qué |
|---|---|---|---|---|
| I1 | Consumidor | CRM | `GET /api/clientes/{id}` | Validar cliente y obtener NIF/razón social |
| I2 | Consumidor | Inventario | `GET /api/productos/{id}` | Precio, IVA, descripción y stock |
| I2 | Consumidor | Inventario | `POST /api/movimientos` | Registrar SALIDA al servir (B) |
| I3 | Consumidor | RRHH | `GET /api/empleados/{id}` | Validar comercial y rol `COMERCIAL` |
| I6 | Proveedor | CRM | `GET /api/pedidos?clienteId=` y `GET /api/facturas?clienteId=` | Ficha 360 del cliente (B/C) |
| I9 | Proveedor | RRHH | `GET /api/estadisticas/ventas-por-comercial?mes=&anio=` | Comisiones (D) |

Ventas **no** necesita una tabla de clientes, empleados ni productos. Solo guarda
los IDs y, en la línea del pedido, una copia histórica de descripción, precio e IVA.

## 2. Contratos provisionales

Mientras los otros grupos no entreguen su `openapi.yaml`, trabajamos contra esta
propuesta basada en los endpoints mínimos del enunciado. **El contrato del
proveedor tiene prioridad**; si cambia un nombre de campo, se ajusta el DTO del
cliente y el mapping, no la lógica de negocio.

### I1 · CRM · `GET /api/clientes/{id}`

Respuesta esperada:

```json
{
  "id": 1,
  "nif": "B12345678",
  "razonSocial": "Talleres Duero",
  "estado": "ACTIVO",
  "comercialId": 2
}
```

Campos que necesita Ventas:

| Campo | Uso |
|---|---|
| `id` | Referencia guardada en el pedido |
| `nif` | Copia en la factura (C) |
| `razonSocial` | Copia en la factura (C) |
| `estado` | Solo se puede pedir a clientes `ACTIVO` |

Códigos:

- `200`: cliente encontrado.
- `404`: no existe → Ventas responde `404`.
- `409` o estado distinto de `ACTIVO` → Ventas responde `409`.

### I2 · Inventario · `GET /api/productos/{id}`

Respuesta esperada:

```json
{
  "id": 2,
  "sku": "MON-024",
  "nombre": "Monitor 24\"",
  "descripcion": "Monitor 24\"",
  "precio": 149.99,
  "iva": 21,
  "stockActual": 6,
  "activo": true
}
```

Campos que necesita Ventas:

| Campo | Uso |
|---|---|
| `id` | Referencia guardada en la línea |
| `descripcion` | Copia histórica en la línea |
| `precio` | Copia histórica en la línea |
| `iva` | Copia histórica en la línea |
| `stockActual` | Informativo; la comprobación real se hace al servir (B) |
| `activo` | No permitir productos inactivos |

Códigos:

- `200`: producto encontrado.
- `404`: no existe → Ventas responde `404`.

### I3 · RRHH · `GET /api/empleados/{id}`

Respuesta esperada:

```json
{
  "id": 2,
  "nombre": "Lucía Pardo Martín",
  "rol": "COMERCIAL",
  "activo": true
}
```

Campos que necesita Ventas:

| Campo | Uso |
|---|---|
| `id` | Referencia guardada en el pedido |
| `rol` | Debe ser `COMERCIAL` |
| `activo` | No permitir empleados inactivos |

Códigos:

- `200`: empleado encontrado.
- `404`: no existe → Ventas responde `404`.
- `409` o rol distinto de `COMERCIAL` → Ventas responde `409`.

## 3. Qué pedir a cada grupo

Mensaje base para CRM:

> Hola, somos el Grupo 3 (Ventas). Para I1 necesitamos `GET /api/clientes/{id}`.
> ¿Podéis pasarnos vuestro `openapi.yaml` o confirmar el JSON de respuesta?
> Necesitamos al menos `id`, `nif`, `razonSocial` y `estado` (`ACTIVO`, `LEAD`,
> `INACTIVO`). Mientras tanto usamos un stub con los datos semilla del enunciado.

Mensaje base para Inventario:

> Hola, somos el Grupo 3 (Ventas). Para I2 necesitamos `GET /api/productos/{id}`.
> ¿Podéis pasarnos vuestro `openapi.yaml` o confirmar el JSON? Necesitamos
> `id`, `descripcion`, `precio`, `iva` y `stockActual`. Para el servicio del
> pedido (B) también usaremos `POST /api/movimientos`.

Mensaje base para RRHH:

> Hola, somos el Grupo 3 (Ventas). Para I3 necesitamos `GET /api/empleados/{id}`.
> ¿Podéis pasarnos vuestro `openapi.yaml` o confirmar el JSON? Necesitamos
> `id`, `rol` y `activo`; el rol debe poder compararse con `COMERCIAL`.

A Ventas también le interesa saber qué contrato esperan CRM y RRHH de nosotros
(I6 e I9), pero eso lo coordina el responsable de integración del grupo.

## 4. Estrategia con stubs

Mientras no haya contrato real:

```text
client/
├─ CrmClient.java          ← interfaz que usa PedidoService
├─ CrmRestClient.java      ← implementación real, @Profile("!stub")
└─ CrmStubClient.java      ← implementación falsa, @Profile("stub")
```

- El stub devuelve datos fijos con los IDs semilla del PDF.
- El `PedidoService` depende de la interfaz, no de la implementación.
- En local se activa con `-Dspring-boot.run.profiles=stub`.
- En Docker no se activa: se usan los clientes reales.
- Estado actual (2026-12-02): interfaces, DTOs, stubs, excepciones y perfil `stub` implementados y testeados. También existen `CrmRestClient`, `RrhhRestClient` e `InventarioRestClient` con timeout de 3 s y traducción de 404/409/503, pero usan el **contrato provisional** de este documento.
- **A4b pendiente de revisión obligatoria:** comparar los `RestClient` y los DTOs con los `openapi.yaml` reales de CRM, RRHH e Inventario; ajustar nombres de campos, enums y errores; probar contra los servicios reales. No dar por cerrada la integración hasta completar A4b.
- Cuando llegue el contrato real, se compara con esta propuesta y se ajusta el
  DTO/mapping del `RestClient`. Si el cambio es de contrato, pasa por el comité.

## 5. Datos semilla que deben devolver los stubs

### CRM

| ID | Cliente | Estado | Comercial |
|---|---|---|---|
| 1 | Talleres Duero | `ACTIVO` | 2 |
| 2 | Gestoría Pisuerga | `ACTIVO` | 2 |
| 3 | Academia Tormes | `ACTIVO` | 2 |
| 4 | Hostal Las Murallas | `LEAD` | 3 |
| 5 | Construcciones Arlanza | `LEAD` | 3 |

### RRHH

| ID | Empleado | Rol |
|---|---|---|
| 1 | Marta Gil Herrero | `DIRECCION` |
| 2 | Lucía Pardo Martín | `COMERCIAL` |
| 3 | Diego Sanz Ortega | `COMERCIAL` |
| 4 | Andrés Rojo Calvo | `ALMACEN` |
| 5 | Elena Ruiz Pastor | `COMPRAS` |
| 6 | Pablo Vega Antón | `ADMINISTRACION` |

### Inventario

| ID | SKU | Producto | Stock | Mínimo |
|---|---|---|---|---|
| 1 | PORT-001 | Portátil 15" | 12 | 5 |
| 2 | MON-024 | Monitor 24" | 6 | 5 |
| 3 | TEC-010 | Teclado | 40 | 10 |
| 4 | RAT-005 | Ratón inalámbrico | 35 | 10 |
| 5 | PAP-A4 | Folios A4 500 h. | 200 | 50 |
| 6 | TON-HP | Tóner HP | 8 | 6 |

Los precios e IVA de los productos son provisionales hasta que Inventario
publique su contrato; deben ser coherentes con su catálogo real.

## 6. Reglas

- El contrato del proveedor manda.
- Un cambio de contrato se propone en `erp-integracion` y lo aprueba el comité.
- No se accede a la base de datos de otro módulo.
- Si el proveedor cae o da timeout (3 s), Ventas responde `503`.
- Los errores `404` y `409` del proveedor se traducen a mensajes comprensibles.
