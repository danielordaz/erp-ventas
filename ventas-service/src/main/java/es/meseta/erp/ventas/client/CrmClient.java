package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.ClienteDTO;

/**
 * Cliente REST hacia CRM (integración I1).
 */
public interface CrmClient {

    /**
     * Obtiene un cliente por su identificador.
     *
     * @throws es.meseta.erp.ventas.exception.RecursoNoEncontradoException si no existe
     * @throws es.meseta.erp.ventas.exception.ServicioExternoNoDisponibleException si CRM no responde
     */
    ClienteDTO obtenerCliente(Long id);
}
