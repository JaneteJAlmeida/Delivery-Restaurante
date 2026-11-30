package br.com.delivery.entrega.dto;

public class EntregaDtos {
    public record Request(@javax.validation.constraints.NotNull Long pedidoId,
                          @javax.validation.constraints.NotBlank String endereco,
                          @javax.validation.constraints.NotBlank String status) {
    }

    public record Response(Long id, Long pedidoId, String endereco, String status) {
    }
}
