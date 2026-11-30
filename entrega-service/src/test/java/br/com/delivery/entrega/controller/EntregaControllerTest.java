package br.com.delivery.entrega.controller;

import br.com.delivery.entrega.dto.EntregaDtos.Request;
import br.com.delivery.entrega.dto.EntregaDtos.Response;
import br.com.delivery.entrega.service.EntregaService;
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

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EntregaControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private EntregaService service;

    @InjectMocks
    private EntregaController controller;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deveCriarEntrega() throws Exception {
        Request req = new Request(10L, "Rua A, 123", "EM_ROTA");
        Response res = new Response(1L, 10L, "Rua A, 123", "EM_ROTA");

        when(service.criar(any(Request.class))).thenReturn(res);

        mockMvc.perform(post("/api/entregas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.pedidoId").value(10L))
                .andExpect(jsonPath("$.endereco").value("Rua A, 123"))
                .andExpect(jsonPath("$.status").value("EM_ROTA"));
    }

    @Test
    void deveRetornar400QuandoPayloadInvalido() throws Exception {
        mockMvc.perform(post("/api/entregas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void deveRetornar400QuandoPedidoInvalido() throws Exception {
        Request req = new Request(99L, "Rua A, 123", "EM_ROTA");
        when(service.criar(any(Request.class)))
                .thenThrow(new IllegalArgumentException("Pedido informado não existe ou serviço relacionado indisponível"));

        mockMvc.perform(post("/api/entregas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Pedido informado não existe ou serviço relacionado indisponível"));
    }

    @Test
    void deveListarEntregas() throws Exception {
        Response res = new Response(1L, 10L, "Rua A, 123", "EM_ROTA");
        when(service.listar()).thenReturn(List.of(res));

        mockMvc.perform(get("/api/entregas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].endereco").value("Rua A, 123"));
    }

    @Test
    void deveBuscarPorId() throws Exception {
        Response res = new Response(1L, 10L, "Rua A, 123", "EM_ROTA");
        when(service.buscar(1L)).thenReturn(res);

        mockMvc.perform(get("/api/entregas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.endereco").value("Rua A, 123"));
    }

    @Test
    void deveRetornar404QuandoEntregaNaoEncontrada() throws Exception {
        when(service.buscar(99L)).thenThrow(new NoSuchElementException("Entrega não encontrado"));

        mockMvc.perform(get("/api/entregas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Entrega não encontrado"));
    }

    @Test
    void deveAtualizarEntrega() throws Exception {
        Request req = new Request(10L, "Rua Nova, 456", "ENTREGUE");
        Response res = new Response(1L, 10L, "Rua Nova, 456", "ENTREGUE");

        when(service.atualizar(eq(1L), any(Request.class))).thenReturn(res);

        mockMvc.perform(put("/api/entregas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.endereco").value("Rua Nova, 456"))
                .andExpect(jsonPath("$.status").value("ENTREGUE"));
    }

    @Test
    void deveExcluirEntrega() throws Exception {
        doNothing().when(service).excluir(1L);

        mockMvc.perform(delete("/api/entregas/1"))
                .andExpect(status().isNoContent());
    }
}
