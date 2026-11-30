package br.com.delivery.cliente.dto;

public class ClienteDtos {
    public record Request(@javax.validation.constraints.NotBlank String nome,
                          @javax.validation.constraints.NotBlank String email, String telefone) {
    }

    public record Response(Long id, String nome, String email, String telefone) {
    }
}
