package br.com.delivery.auth.repository;

import br.com.delivery.auth.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:authtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UsuarioRepositoryTest {
    @Autowired
    UsuarioRepository repository;

    @Test
    void devePersistirEConsultar() {
        Usuario salvo = repository.save(new Usuario("usuario@examplo.com", "hash"));
        assertNotNull(salvo.getId());
        assertEquals("usuario@examplo.com", repository
                .findById(salvo.getId())
                .orElseThrow()
                .getEmail());
    }
}
