package br.com.delivery.entrega.service;

import br.com.delivery.entrega.dto.EntregaDtos.Request;
import br.com.delivery.entrega.dto.EntregaDtos.Response;
import br.com.delivery.entrega.entity.Entrega;
import br.com.delivery.entrega.repository.EntregaRepository;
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

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntregaServiceTest {

    @Mock
    private EntregaRepository repo;

    @Mock
    private RestTemplate rest;

    @InjectMocks
    private EntregaService service;

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void deveCriarEntrega() {
        Request dto = new Request(10L, "Rua A, 123", "EM_ROTA");

        when(rest.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(repo.save(any(Entrega.class))).thenAnswer(i -> i.getArgument(0));

        Response resultado = service.criar(dto);

        assertNotNull(resultado);
        assertEquals(10L, resultado.pedidoId());
        assertEquals("Rua A, 123", resultado.endereco());
        assertEquals("EM_ROTA", resultado.status());
        verify(repo).save(any(Entrega.class));
    }

    @Test
    void deveRepassarHeaderAuthorizationAoValidarPedido() {
        Request dto = new Request(10L, "Rua A, 123", "EM_ROTA");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-jwt-teste");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(rest.exchange(
                anyString(),
                eq(HttpMethod.GET),
                argThat(entity -> "Bearer token-jwt-teste".equals(entity.getHeaders().getFirst("Authorization"))),
                eq(Object.class)
        )).thenReturn(ResponseEntity.ok().build());
        when(repo.save(any(Entrega.class))).thenAnswer(i -> i.getArgument(0));

        assertNotNull(service.criar(dto));
        verify(repo).save(any(Entrega.class));
    }

    @Test
    void deveCriarQuandoRequestAtivaNaoPossuiHeaderAuthorization() {
        Request dto = new Request(10L, "Rua A, 123", "EM_ROTA");

        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(rest.exchange(
                anyString(),
                eq(HttpMethod.GET),
                argThat(entity -> !entity.getHeaders().containsKey("Authorization")),
                eq(Object.class)
        )).thenReturn(ResponseEntity.ok().build());
        when(repo.save(any(Entrega.class))).thenAnswer(i -> i.getArgument(0));

        assertNotNull(service.criar(dto));
        verify(repo).save(any(Entrega.class));
    }

    @Test
    void deveLancarQuandoPedidoInvalidoOuServicoIndisponivel() {
        Request dto = new Request(99L, "Rua A, 123", "EM_ROTA");

        when(rest.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenThrow(new RestClientException("Erro ao consultar pedido"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.criar(dto)
        );

        assertEquals("Pedido informado não existe ou serviço relacionado indisponível", exception.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void deveListarEntregas() {
        Entrega entrega = new Entrega(10L, "Rua B, 456", "ENTREGUE");
        when(repo.findAll()).thenReturn(List.of(entrega));

        List<Response> lista = service.listar();

        assertEquals(1, lista.size());
        assertEquals("Rua B, 456", lista.get(0).endereco());
        assertEquals("ENTREGUE", lista.get(0).status());
    }

    @Test
    void deveBuscarPorId() {
        Entrega entrega = new Entrega(10L, "Rua C, 789", "PENDENTE");
        when(repo.findById(1L)).thenReturn(Optional.of(entrega));

        Response resultado = service.buscar(1L);

        assertEquals(10L, resultado.pedidoId());
        assertEquals("Rua C, 789", resultado.endereco());
        assertEquals("PENDENTE", resultado.status());
    }

    @Test
    void deveLancarQuandoEntregaNaoEncontrada() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> service.buscar(99L)
        );
        assertEquals("Entrega não encontrado", exception.getMessage());
    }

    @Test
    void deveAtualizarEntregaComSucesso() {
        Entrega existente = new Entrega(10L, "Rua Antiga, 10", "PENDENTE");
        Request dtoAtualizado = new Request(20L, "Rua Nova, 20", "ENTREGUE");

        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(rest.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(repo.save(any(Entrega.class))).thenAnswer(i -> i.getArgument(0));

        Response resultado = service.atualizar(1L, dtoAtualizado);

        assertEquals(20L, resultado.pedidoId());
        assertEquals("Rua Nova, 20", resultado.endereco());
        assertEquals("ENTREGUE", resultado.status());
        verify(repo).save(existente);
    }

    @Test
    void deveLancarQuandoAtualizarEntregaInexistente() {
        Request dto = new Request(10L, "Rua A, 123", "EM_ROTA");
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.atualizar(99L, dto));
        verifyNoInteractions(rest);
        verify(repo, never()).save(any());
    }

    @Test
    void deveExcluirEntrega() {
        when(repo.existsById(1L)).thenReturn(true);

        service.excluir(1L);

        verify(repo).deleteById(1L);
    }

    @Test
    void deveLancarQuandoExcluirEntregaInexistente() {
        when(repo.existsById(99L)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> service.excluir(99L));
        verify(repo, never()).deleteById(any());
    }
}
