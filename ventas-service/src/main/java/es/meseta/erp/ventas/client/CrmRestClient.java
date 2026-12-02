package es.meseta.erp.ventas.client;

import es.meseta.erp.ventas.client.dto.ClienteDTO;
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
 * Implementación REST real de CRM (I1).
 *
 * <p><strong>CONTRATO PROVISIONAL.</strong> Los endpoints son los del
 * enunciado, pero los nombres exactos de los campos JSON deben revisarse en
 * <strong>A4b</strong> contra el {@code openapi.yaml} real de CRM.</p>
 *
 * <p>Se activa cuando NO está el perfil {@code stub}; en Docker se usa esta
 * implementación. Si CRM no responde o supera el timeout, se lanza
 * {@link ServicioExternoNoDisponibleException} para responder 503.</p>
 */
@Component
@Profile("!stub")
public class CrmRestClient implements CrmClient {

    // TODO(A4b): revisar nombres de campos y mapping contra el openapi.yaml real de CRM.
    private final RestClient restClient;

    public CrmRestClient(RestClientFactory factory, @Value("${crm.service.url}") String baseUrl) {
        this.restClient = factory.crear(baseUrl);
    }

    @Override
    public ClienteDTO obtenerCliente(Long id) {
        try {
            return restClient.get()
                    .uri("/api/clientes/{id}", id)
                    .retrieve()
                    .body(ClienteDTO.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new RecursoNoEncontradoException("No existe el cliente con id " + id);
            }
            if (ex.getStatusCode().value() == 409) {
                throw new ReglaNegocioException(
                        "CRM ha rechazado el cliente " + id + ": " + ex.getResponseBodyAsString());
            }
            throw new ServicioExternoNoDisponibleException("CRM", ex);
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoNoDisponibleException("CRM", ex);
        } catch (RestClientException ex) {
            throw new ServicioExternoNoDisponibleException("CRM", ex);
        }
    }
}
