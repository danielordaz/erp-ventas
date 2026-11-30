# `ventas-web`

Frontend del módulo de Ventas en HTML5, CSS3 y JavaScript ES.

> Se crea en el **Sprint 1**. Debe consumir `ventas-service` en `http://localhost:8083/api`.

## Estructura prevista

```text
ventas-web/
├─ index.html
├─ pedidos.html
├─ pedido-form.html
├─ css/
└─ js/
   ├─ config.js
   ├─ api.js
   ├─ pedidos.js
   └─ pedido-form.js
```

## Reglas

- Sin frameworks de JavaScript.
- Todas las llamadas `fetch` centralizadas en `js/api.js`.
- URL de la API en `js/config.js`.
- Menú con enlace al portal `http://localhost:8080`.
- Diseño responsive con Flexbox/Grid.
- Los errores del backend se muestran al usuario.
