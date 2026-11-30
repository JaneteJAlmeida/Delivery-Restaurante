package br.com.delivery.pedido.repository;

import br.com.delivery.pedido.entity.Pedido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:pedidotest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PedidoRepositoryTest {
    @Autowired
    PedidoRepository repository;

    @Test
    void devePersistirEConsultar() {
        Pedido salvo = repository.save(new Pedido(1L, "Pizza", new java.math.BigDecimal("49.90"), "RECEBIDO"));
        assertNotNull(salvo.getId());
        assertEquals("RECEBIDO", repository.findById(salvo.getId())
                .orElseThrow()
                .getStatus());
    }
}
