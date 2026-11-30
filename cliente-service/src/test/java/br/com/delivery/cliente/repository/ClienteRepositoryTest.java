package br.com.delivery.cliente.repository;

import br.com.delivery.cliente.entity.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:clientetest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ClienteRepositoryTest {
    @Autowired
    ClienteRepository repository;

    @Test
    void devePersistirEConsultar() {
        Cliente salvo = repository
                .save(new Cliente("Bia", "bia@examplo.com", "73999990000"));
        assertNotNull(salvo.getId());
        assertEquals("bia@examplo.com", repository
                .findById(salvo.getId())
                .orElseThrow()
                .getEmail());
    }
}
