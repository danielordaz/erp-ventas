package es.meseta.erp.ventas.client.dto;

/**
 * Cliente tal y como lo devuelve CRM (I1).
 *
 * <p>DTO provisional: los nombres exactos se ajustarán cuando CRM publique su
 * contrato OpenAPI.</p>
 */
public record ClienteDTO(
        Long id,
        String nif,
        String razonSocial,
        EstadoCliente estado,
        Long comercialId
) {
}
