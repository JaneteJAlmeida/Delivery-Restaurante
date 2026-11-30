package br.com.delivery.auth.service;

import br.com.delivery.auth.dto.AuthDtos.Cadastro;
import br.com.delivery.auth.dto.AuthDtos.Login;
import br.com.delivery.auth.dto.AuthDtos.Token;
import br.com.delivery.auth.entity.Usuario;
import br.com.delivery.auth.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository repo;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private AuthService service;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "secret", "chave-secreta-super-segura-para-testes-jwt-256bits");
        ReflectionTestUtils.setField(service, "expiration", 3600000L);
    }

    @Test
    void deveCadastrarUsuarioComSucesso() {
        Cadastro dto = new Cadastro("novo@email.com", "senha1234");
        when(repo.existsByEmail("novo@email.com")).thenReturn(false);
        when(encoder.encode("senha1234")).thenReturn("hash_senha");

        service.cadastrar(dto);

        verify(repo).save(argThat(u ->
                "novo@email.com".equals(u.getEmail()) && "hash_senha".equals(u.getSenha())
        ));
    }

    @Test
    void deveLancarQuandoEmailJaCadastrado() {
        Cadastro dto = new Cadastro("existente@email.com", "senha1234");
        when(repo.existsByEmail("existente@email.com")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.cadastrar(dto)
        );

        assertEquals("E-mail já cadastrado", exception.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void deveRealizarLoginComSucesso() {
        Login dto = new Login("user@email.com", "senha1234");
        Usuario usuario = new Usuario("user@email.com", "hash_senha");

        when(repo.findByEmail("user@email.com")).thenReturn(Optional.of(usuario));
        when(encoder.matches("senha1234", "hash_senha")).thenReturn(true);

        Token token = service.login(dto);

        assertNotNull(token);
        assertNotNull(token.token());
        assertFalse(token.token().isBlank());
        assertEquals("Bearer", token.tipo());
        assertEquals(3600L, token.expiracaoSegundos());
    }

    @Test
    void deveLancarQuandoUsuarioNaoEncontradoNoLogin() {
        Login dto = new Login("inexistente@email.com", "senha1234");
        when(repo.findByEmail("inexistente@email.com")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.login(dto)
        );

        assertEquals("Credenciais inválidas", exception.getMessage());
        verifyNoInteractions(encoder);
    }

    @Test
    void deveLancarQuandoSenhaIncorretaNoLogin() {
        Login dto = new Login("user@email.com", "senhaErrada");
        Usuario usuario = new Usuario("user@email.com", "hash_senha");

        when(repo.findByEmail("user@email.com")).thenReturn(Optional.of(usuario));
        when(encoder.matches("senhaErrada", "hash_senha")).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.login(dto)
        );

        assertEquals("Credenciais inválidas", exception.getMessage());
    }
}
