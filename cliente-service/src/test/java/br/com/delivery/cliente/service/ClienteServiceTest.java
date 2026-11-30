package br.com.delivery.cliente.service;

import br.com.delivery.cliente.dto.ClienteDtos.Request;
import br.com.delivery.cliente.dto.ClienteDtos.Response;
import br.com.delivery.cliente.entity.Cliente;
import br.com.delivery.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repo;

    @InjectMocks
    private ClienteService service;

    @Test
    void deveCriarCliente() {
        Request dto = new Request("João Silva", "joao@email.com", "73999999999");
        when(repo.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        Response resultado = service.criar(dto);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.nome());
        assertEquals("joao@email.com", resultado.email());
        assertEquals("73999999999", resultado.telefone());
        verify(repo).save(any(Cliente.class));
    }

    @Test
    void deveListarClientes() {
        Cliente cliente = new Cliente("Maria Souza", "maria@email.com", "73988888888");
        when(repo.findAll()).thenReturn(List.of(cliente));

        List<Response> lista = service.listar();

        assertEquals(1, lista.size());
        assertEquals("Maria Souza", lista.get(0).nome());
        assertEquals("maria@email.com", lista.get(0).email());
    }

    @Test
    void deveBuscarPorId() {
        Cliente cliente = new Cliente("Carlos Lima", "carlos@email.com", "73977777777");
        when(repo.findById(1L)).thenReturn(Optional.of(cliente));

        Response resultado = service.buscar(1L);

        assertEquals("Carlos Lima", resultado.nome());
        assertEquals("carlos@email.com", resultado.email());
        assertEquals("73977777777", resultado.telefone());
    }

    @Test
    void deveLancarQuandoClienteNaoEncontrado() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> service.buscar(99L)
        );
        assertEquals("Cliente não encontrado", exception.getMessage());
    }

    @Test
    void deveAtualizarClienteComSucesso() {
        Cliente existente = new Cliente("Nome Antigo", "antigo@email.com", "73900000000");
        Request dtoAtualizado = new Request("Nome Novo", "novo@email.com", "73911111111");

        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        Response resultado = service.atualizar(1L, dtoAtualizado);

        assertEquals("Nome Novo", resultado.nome());
        assertEquals("novo@email.com", resultado.email());
        assertEquals("73911111111", resultado.telefone());
        verify(repo).save(existente);
    }

    @Test
    void deveLancarQuandoAtualizarClienteInexistente() {
        Request dto = new Request("Nome", "email@email.com", "73911111111");
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.atualizar(99L, dto));
        verify(repo, never()).save(any());
    }

    @Test
    void deveExcluirCliente() {
        when(repo.existsById(1L)).thenReturn(true);

        service.excluir(1L);

        verify(repo).deleteById(1L);
    }

    @Test
    void deveLancarQuandoExcluirClienteInexistente() {
        when(repo.existsById(99L)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> service.excluir(99L));
        verify(repo, never()).deleteById(any());
    }
}
