package es.meseta.erp.ventas.client.dto;

/**
 * Empleado tal y como lo devuelve RRHH (I3).
 *
 * <p>DTO provisional: los nombres exactos se ajustarán cuando RRHH publique
 * su contrato OpenAPI.</p>
 */
public record EmpleadoDTO(
        Long id,
        String nombre,
        RolEmpleado rol,
        boolean activo
) {
}
