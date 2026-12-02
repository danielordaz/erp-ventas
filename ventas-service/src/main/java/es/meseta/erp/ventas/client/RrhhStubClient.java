package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.EmpleadoDTO;
import es.meseta.erp.ventas.client.dto.RolEmpleado;
import es.meseta.erp.ventas.exception.RecursoNoEncontradoException;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Implementación falsa de RRHH para desarrollo local (I3).
 *
 * <p>Devuelve los empleados semilla del enunciado. No se activa en Docker: allí
 * se usará el cliente REST real cuando exista contrato.</p>
 */
@Component
@Profile("stub")
public class RrhhStubClient implements RrhhClient {

    private static final Map<Long, EmpleadoDTO> EMPLEADOS = Map.of(
            1L, new EmpleadoDTO(1L, "Marta Gil Herrero", RolEmpleado.DIRECCION, true),
            2L, new EmpleadoDTO(2L, "Lucía Pardo Martín", RolEmpleado.COMERCIAL, true),
            3L, new EmpleadoDTO(3L, "Diego Sanz Ortega", RolEmpleado.COMERCIAL, true),
            4L, new EmpleadoDTO(4L, "Andrés Rojo Calvo", RolEmpleado.ALMACEN, true),
            5L, new EmpleadoDTO(5L, "Elena Ruiz Pastor", RolEmpleado.COMPRAS, true),
            6L, new EmpleadoDTO(6L, "Pablo Vega Antón", RolEmpleado.ADMINISTRACION, true)
    );

    @Override
    public EmpleadoDTO obtenerEmpleado(Long id) {
        EmpleadoDTO empleado = EMPLEADOS.get(id);
        if (empleado == null) {
            throw new RecursoNoEncontradoException("No existe el empleado con id " + id);
        }
        return empleado;
    }
}
