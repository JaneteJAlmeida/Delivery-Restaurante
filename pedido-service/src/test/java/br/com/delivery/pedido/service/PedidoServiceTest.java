package br.com.delivery.pedido.service;

import br.com.delivery.pedido.dto.PedidoDtos.Request;
import br.com.delivery.pedido.dto.PedidoDtos.Response;
import br.com.delivery.pedido.entity.Pedido;
import br.com.delivery.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository repo;

    @Mock
    private RestTemplate rest;

    @InjectMocks
    private PedidoService service;

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void deveCriar() {
        Request dto = new Request(1L, "Teste", new BigDecimal("10.00"), "PENDENTE");

        when(rest.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Response resultado = service.criar(dto);

        assertNotNull(resultado);
        assertEquals(1L, resultado.clienteId());
        assertEquals("Teste", resultado.descricao());
        verify(repo).save(any());
    }

    @Test
    void deveRepassarHeaderAuthorizationAoValidarCliente() {
        Request dto = new Request(1L, "Teste", new BigDecimal("10.00"), "PENDENTE");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-jwt-teste");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(rest.exchange(
                anyString(),
                eq(HttpMethod.GET),
                argThat(entity -> "Bearer token-jwt-teste".equals(entity.getHeaders().getFirst("Authorization"))),
                eq(Object.class)
        )).thenReturn(ResponseEntity.ok().build());
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        assertNotNull(service.criar(dto));
        verify(repo).save(any());
    }

    @Test
    void deveLancarQuandoClienteInvalidoOuServicoIndisponivel() {
        Request dto = new Request(1L, "Teste", new BigDecimal("10.00"), "PENDENTE");

        when(rest.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenThrow(new RestClientException("Erro ao consultar cliente"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.criar(dto)
        );

        assertEquals("Cliente informado não existe ou serviço relacionado indisponível", exception.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void deveListarPedidos() {
        Pedido pedido = new Pedido(1L, "Pizza", new BigDecimal("50.00"), "ENTREGUE");
        when(repo.findAll()).thenReturn(List.of(pedido));

        List<Response> lista = service.listar();

        assertEquals(1, lista.size());
        assertEquals("Pizza", lista.get(0).descricao());
    }

    @Test
    void deveBuscarPorId() {
        Pedido pedido = new Pedido(1L, "Hambúrguer", new BigDecimal("35.00"), "EM_PREPARO");
        when(repo.findById(1L)).thenReturn(Optional.of(pedido));

        Response resultado = service.buscar(1L);

        assertEquals("Hambúrguer", resultado.descricao());
        assertEquals(new BigDecimal("35.00"), resultado.valorTotal());
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.buscar(99L));
    }

    @Test
    void deveAtualizarPedidoComSucesso() {
        Pedido existente = new Pedido(1L, "Descrição Antiga", new BigDecimal("10.00"), "PENDENTE");
        Request dtoAtualizado = new Request(2L, "Descrição Nova", new BigDecimal("25.50"), "CONFIRMADO");

        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(rest.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Response resultado = service.atualizar(1L, dtoAtualizado);

        assertEquals(2L, resultado.clienteId());
        assertEquals("Descrição Nova", resultado.descricao());
        assertEquals(new BigDecimal("25.50"), resultado.valorTotal());
        assertEquals("CONFIRMADO", resultado.status());
        verify(repo).save(existente);
    }

    @Test
    void deveLancarQuandoAtualizarPedidoInexistente() {
        Request dto = new Request(1L, "Teste", new BigDecimal("10.00"), "PENDENTE");
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.atualizar(99L, dto));
        verifyNoInteractions(rest);
        verify(repo, never()).save(any());
    }

    @Test
    void deveExcluir() {
        when(repo.existsById(1L)).thenReturn(true);
        service.excluir(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void deveLancarQuandoExcluirPedidoInexistente() {
        when(repo.existsById(99L)).thenReturn(false);
        assertThrows(NoSuchElementException.class, () -> service.excluir(99L));
        verify(repo, never()).deleteById(any());
    }
}
