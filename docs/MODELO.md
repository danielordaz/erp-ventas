# Modelo de datos y conceptos del módulo de Ventas

> Documento de apoyo para el equipo y para la defensa. No es un diagrama UML; explica cómo se guardan los datos y cómo se relacionan los servicios.

## 1. Qué significa `BORRADOR`

`BORRADOR` **no es un documento ni una tabla temporal**. Es el estado inicial de un pedido de venta.

El pedido tiene un campo `estado` con este ciclo de vida:

```text
BORRADOR → CONFIRMADO → SERVIDO → FACTURADO
     \          /
      → CANCELADO
```

| Estado | Qué significa |
|---|---|
| `BORRADOR` | El pedido se ha creado, pero aún se puede modificar: cliente, comercial, líneas, cantidades y descuentos. |
| `CONFIRMADO` | Ya no se edita. Está listo para servirse. |
| `SERVIDO` | Se ha registrado la salida de stock en Inventario. |
| `FACTURADO` | Se ha generado la factura. |
| `CANCELADO` | El pedido se ha anulado. Es un estado final. |

Es como un carrito de la compra: mientras está en `BORRADOR` puedes cambiar las líneas; cuando lo confirmas, se bloquea y empieza el proceso de negocio.

En código:

- `EstadoPedidoVenta` es un `enum`.
- `PedidoVenta.estado` guarda el estado actual.
- `POST /api/pedidos` crea siempre en `BORRADOR`.
- `PUT /api/pedidos/{id}` solo funciona si está en `BORRADOR`; si no, responde `409`.
- Las transiciones a `CONFIRMADO`, `SERVIDO`, etc. las implementa el paquete B.

## 2. Qué datos guarda Ventas y cuáles no

Cada microservicio es dueño de su base de datos. **Ventas no guarda una tabla de clientes, empleados ni productos.**

Ventas guarda solo:

```text
ventas-db
├─ pedido_venta
│  ├─ id
│  ├─ numero
│  ├─ fecha
│  ├─ cliente_id        ← referencia a CRM
│  ├─ comercial_id      ← referencia a RRHH
│  ├─ estado
│  ├─ base_imponible
│  ├─ total_iva
│  ├─ total
│  └─ observaciones
├─ linea_pedido_venta
│  ├─ id
│  ├─ pedido_id
│  ├─ producto_id       ← referencia a Inventario
│  ├─ descripcion       ← copia histórica del producto
│  ├─ cantidad
│  ├─ precio_unitario   ← copia histórica del producto
│  ├─ descuento
│  └─ iva               ← copia histórica del producto
└─ contador_pedido
   ├─ anio
   └─ ultimo_numero     ← numeración PV-AAAA-NNNN sin huecos
```

El `importe` de la línea no se persiste: se calcula en la entidad con
`getImporte()` a partir de cantidad, precio y descuento.

`cliente_id`, `comercial_id` y `producto_id` son **identificadores**, no claves foráneas a otras bases de datos. Para validar o completar datos se llama a las APIs de CRM, RRHH e Inventario.

### ¿Por qué se copian descripción, precio e IVA en la línea?

Porque el enunciado lo exige: si mañana cambia el precio del producto en Inventario, el pedido antiguo debe conservar el precio con el que se vendió. Es una **copia histórica**, no una tabla provisional de productos.

```text
Producto en Inventario: Monitor 24" · 149,99 € · IVA 21 %
Pedido creado hoy:      Monitor 24" · 149,99 € · IVA 21 %
Producto cambia mañana: Monitor 24" · 159,99 € · IVA 21 %
Pedido antiguo:         Monitor 24" · 149,99 € · IVA 21 %  ← no cambia
```

No se copia la ficha completa del producto ni el stock; solo lo necesario para la línea del pedido.

### ¿Y el cliente y el comercial?

En el pedido se guarda solo su ID:

- `cliente_id`: ID del cliente en CRM (I1).
- `comercial_id`: ID del empleado en RRHH (I3).

Si la interfaz necesita mostrar el nombre del cliente o del comercial, se consulta a CRM o RRHH. No se duplican esas tablas en Ventas.

La factura es otro caso: el paquete C copiará NIF y razón social del cliente a la factura, porque una factura emitida debe ser inmutable. Eso es una copia histórica, no una tabla de clientes.

## 3. Qué es el «comercial»

Hay dos sentidos que conviene no mezclar:

1. **Actor o usuario**: la persona que usa la aplicación. Podría ser un comercial, administración, etc. En el ERP no hay autenticación, así que Ventas no sabe quién ha iniciado sesión.
2. **Dato del dominio**: un empleado de RRHH con `rol = COMERCIAL`. Es el comercial **asignado al pedido**.

En el pedido, `comercialId` es el ID de ese empleado en RRHH. Ejemplos de los datos semilla:

| ID | Empleado | Rol |
|---|---|---|
| 1 | Marta Gil Herrero | DIRECCION |
| 2 | Lucía Pardo Martín | COMERCIAL |
| 3 | Diego Sanz Ortega | COMERCIAL |
| 4 | Andrés Rojo Calvo | ALMACEN |
| 5 | Elena Ruiz Pastor | COMPRAS |
| 6 | Pablo Vega Antón | ADMINISTRACION |

Cuando Ventas crea un pedido con `comercialId = 2`, llama a:

```text
GET http://rrhh-service:8085/api/empleados/2
```

y comprueba que existe y que su rol es `COMERCIAL`. Si no existe → `404`; si existe pero no es comercial → `409`; si RRHH no responde → `503`.

## 4. Qué son los stubs y por qué no son tablas

Un stub es una **implementación falsa de un cliente REST**, no una tabla de base de datos.

```text
client/
├─ CrmClient.java          ← interfaz
├─ CrmRestClient.java      ← llama de verdad a CRM
└─ CrmStubClient.java      ← devuelve datos de prueba
```

- `CrmRestClient` se usa cuando los servicios reales están disponibles.
- `CrmStubClient` se activa con el perfil `stub` y devuelve los datos semilla del PDF.
- Los datos del stub viven en código o en recursos, no en `ventas-db`.
- El servicio (`PedidoService`) depende de la interfaz `CrmClient`; no sabe si detrás hay un stub o una llamada real.

Así se puede programar aunque CRM, RRHH e Inventario todavía no estén listos, sin inventar tablas ni romper la arquitectura.

## 5. Ejemplo completo de creación

Petición:

```json
{
  "clienteId": 1,
  "comercialId": 2,
  "fecha": "2026-11-30",
  "observaciones": "Pedido de prueba",
  "lineas": [
    { "productoId": 2, "cantidad": 5, "descuento": 0 }
  ]
}
```

Proceso:

1. Ventas llama a CRM: `GET /api/clientes/1` → Talleres Duero, `ACTIVO`.
2. Ventas llama a RRHH: `GET /api/empleados/2` → Lucía Pardo, `COMERCIAL`.
3. Ventas llama a Inventario: `GET /api/productos/2` → Monitor 24", 149,99 €, IVA 21 %, stock 6.
4. Ventas guarda el pedido:
   - `clienteId = 1`
   - `comercialId = 2`
   - `estado = BORRADOR`
   - `numero = PV-2026-0001`
   - base = 749,95 €; IVA = 157,49 €; total = 907,44 €
5. Ventas guarda la línea:
   - `productoId = 2`
   - `descripcion = Monitor 24"`
   - `precioUnitario = 149,99`
   - `iva = 21`
   - `cantidad = 5`
   - `descuento = 0`
   - `importe` calculado = 749,95

No se guarda el nombre del cliente ni el de Lucía en `ventas-db`; solo sus IDs.

## 6. Resumen para la defensa

- `BORRADOR` es un estado del pedido, no un documento.
- Ventas es dueño de `pedido_venta` y `linea_pedido_venta`.
- Los IDs de cliente, comercial y producto apuntan a otros servicios.
- La línea guarda una copia histórica de descripción, precio e IVA.
- El comercial es un empleado de RRHH con rol `COMERCIAL`, no un usuario autenticado.
- Los stubs son clientes REST falsos, no tablas.
