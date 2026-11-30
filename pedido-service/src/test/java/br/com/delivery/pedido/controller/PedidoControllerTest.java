package br.com.delivery.pedido.controller;

import br.com.delivery.pedido.dto.PedidoDtos.Request;
import br.com.delivery.pedido.dto.PedidoDtos.Response;
import br.com.delivery.pedido.service.PedidoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private PedidoService service;

    @InjectMocks
    private PedidoController controller;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deveCriarPedido() throws Exception {
        Request req = new Request(1L, "Pizza", new BigDecimal("50.00"), "PENDENTE");
        Response res = new Response(10L, 1L, "Pizza", new BigDecimal("50.00"), "PENDENTE");

        when(service.criar(any(Request.class))).thenReturn(res);

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.clienteId").value(1L))
                .andExpect(jsonPath("$.descricao").value("Pizza"))
                .andExpect(jsonPath("$.valorTotal").value(50.00))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void deveRetornar400QuandoPayloadInvalido() throws Exception {
        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void deveRetornar400QuandoClienteInvalido() throws Exception {
        Request req = new Request(99L, "Pizza", new BigDecimal("50.00"), "PENDENTE");
        when(service.criar(any(Request.class)))
                .thenThrow(new IllegalArgumentException("Cliente informado não existe ou serviço relacionado indisponível"));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Cliente informado não existe ou serviço relacionado indisponível"));
    }

    @Test
    void deveListarPedidos() throws Exception {
        Response res = new Response(10L, 1L, "Pizza", new BigDecimal("50.00"), "PENDENTE");
        when(service.listar()).thenReturn(List.of(res));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10L))
                .andExpect(jsonPath("$[0].descricao").value("Pizza"));
    }

    @Test
    void deveBuscarPorId() throws Exception {
        Response res = new Response(10L, 1L, "Pizza", new BigDecimal("50.00"), "PENDENTE");
        when(service.buscar(10L)).thenReturn(res);

        mockMvc.perform(get("/api/pedidos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.descricao").value("Pizza"));
    }

    @Test
    void deveRetornar404QuandoPedidoNaoEncontrado() throws Exception {
        when(service.buscar(99L)).thenThrow(new NoSuchElementException("Pedido não encontrado"));

        mockMvc.perform(get("/api/pedidos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Pedido não encontrado"));
    }

    @Test
    void deveAtualizarPedido() throws Exception {
        Request req = new Request(1L, "Pizza Grande", new BigDecimal("65.00"), "CONFIRMADO");
        Response res = new Response(10L, 1L, "Pizza Grande", new BigDecimal("65.00"), "CONFIRMADO");

        when(service.atualizar(eq(10L), any(Request.class))).thenReturn(res);

        mockMvc.perform(put("/api/pedidos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.descricao").value("Pizza Grande"))
                .andExpect(jsonPath("$.status").value("CONFIRMADO"));
    }

    @Test
    void deveExcluirPedido() throws Exception {
        doNothing().when(service).excluir(10L);

        mockMvc.perform(delete("/api/pedidos/10"))
                .andExpect(status().isNoContent());
    }
}
