package br.com.delivery.entrega.repository;

import br.com.delivery.entrega.entity.Entrega;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:entregatest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EntregaRepositoryTest {
    @Autowired
    EntregaRepository repository;

    @Test
    void devePersistirEConsultar() {
        Entrega salvo = repository.save(new Entrega(1L, "Rua A, 10", "PENDENTE"));
        assertNotNull(salvo.getId());
        assertEquals("PENDENTE", repository
                .findById(salvo.getId())
                .orElseThrow()
                .getStatus());
    }
}
