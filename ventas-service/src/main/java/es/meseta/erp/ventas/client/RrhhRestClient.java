package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.EmpleadoDTO;
import es.meseta.erp.ventas.exception.RecursoNoEncontradoException;
import es.meseta.erp.ventas.exception.ReglaNegocioException;
import es.meseta.erp.ventas.exception.ServicioExternoNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Implementación REST real de RRHH (I3).
 *
 * <p><strong>CONTRATO PROVISIONAL.</strong> Los endpoints son los del
 * enunciado, pero los nombres exactos de los campos JSON deben revisarse en
 * <strong>A4b</strong> contra el {@code openapi.yaml} real de RRHH.</p>
 */
@Component
@Profile("!stub")
public class RrhhRestClient implements RrhhClient {

    // TODO(A4b): revisar nombres de campos y mapping contra el openapi.yaml real de RRHH.
    private final RestClient restClient;

    public RrhhRestClient(RestClientFactory factory, @Value("${rrhh.service.url}") String baseUrl) {
        this.restClient = factory.crear(baseUrl);
    }

    @Override
    public EmpleadoDTO obtenerEmpleado(Long id) {
        try {
            return restClient.get()
                    .uri("/api/empleados/{id}", id)
                    .retrieve()
                    .body(EmpleadoDTO.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new RecursoNoEncontradoException("No existe el empleado con id " + id);
            }
            if (ex.getStatusCode().value() == 409) {
                throw new ReglaNegocioException(
                        "RRHH ha rechazado el empleado " + id + ": " + ex.getResponseBodyAsString());
            }
            throw new ServicioExternoNoDisponibleException("RRHH", ex);
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoNoDisponibleException("RRHH", ex);
        } catch (RestClientException ex) {
            throw new ServicioExternoNoDisponibleException("RRHH", ex);
        }
    }
}
