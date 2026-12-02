package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.ClienteDTO;
import es.meseta.erp.ventas.client.dto.EstadoCliente;
import es.meseta.erp.ventas.exception.RecursoNoEncontradoException;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Implementación falsa de CRM para desarrollo local (I1).
 *
 * <p>Devuelve los clientes semilla del enunciado. No se activa en Docker: allí
 * se usará el cliente REST real cuando exista contrato.</p>
 */
@Component
@Profile("stub")
public class CrmStubClient implements CrmClient {

    private static final Map<Long, ClienteDTO> CLIENTES = Map.of(
            1L, new ClienteDTO(1L, "B12345678", "Talleres Duero", EstadoCliente.ACTIVO, 2L),
            2L, new ClienteDTO(2L, "B23456789", "Gestoría Pisuerga", EstadoCliente.ACTIVO, 2L),
            3L, new ClienteDTO(3L, "B34567890", "Academia Tormes", EstadoCliente.ACTIVO, 2L),
            4L, new ClienteDTO(4L, "B45678901", "Hostal Las Murallas", EstadoCliente.LEAD, 3L),
            5L, new ClienteDTO(5L, "B56789012", "Construcciones Arlanza", EstadoCliente.LEAD, 3L)
    );

    @Override
    public ClienteDTO obtenerCliente(Long id) {
        ClienteDTO cliente = CLIENTES.get(id);
        if (cliente == null) {
            throw new RecursoNoEncontradoException("No existe el cliente con id " + id);
        }
        return cliente;
    }
}
