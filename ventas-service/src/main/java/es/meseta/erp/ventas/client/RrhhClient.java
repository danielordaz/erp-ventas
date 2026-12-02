package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.EmpleadoDTO;

/**
 * Cliente REST hacia RRHH (integración I3).
 */
public interface RrhhClient {

    /**
     * Obtiene un empleado por su identificador.
     *
     * @throws es.meseta.erp.ventas.exception.RecursoNoEncontradoException si no existe
     * @throws es.meseta.erp.ventas.exception.ServicioExternoNoDisponibleException si RRHH no responde
     */
    EmpleadoDTO obtenerEmpleado(Long id);
}
