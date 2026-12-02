package es.meseta.erp.ventas.client;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("stub")
class StubProfileTest {

    @Autowired
    private CrmClient crmClient;

    @Autowired
    private RrhhClient rrhhClient;

    @Autowired
    private InventarioClient inventarioClient;

    @Test
    void elPerfilStubCargaLasImplementacionesFalsas() {
        assertInstanceOf(CrmStubClient.class, crmClient);
        assertInstanceOf(RrhhStubClient.class, rrhhClient);
        assertInstanceOf(InventarioStubClient.class, inventarioClient);
    }
}
