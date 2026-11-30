package br.com.delivery.pedido.dto;

public class PedidoDtos {
    public record Request(@javax.validation.constraints.NotNull Long clienteId,
                          @javax.validation.constraints.NotBlank String descricao,
                          @javax.validation.constraints.NotNull java.math.BigDecimal valorTotal,
                          @javax.validation.constraints.NotBlank String status) {
    }

    public record Response(Long id, Long clienteId, String descricao, java.math.BigDecimal valorTotal, String status) {
    }
}
