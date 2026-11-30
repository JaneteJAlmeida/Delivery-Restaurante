package br.com.delivery.auth.dto;

import javax.validation.constraints.*;

public class AuthDtos {
    public record Cadastro(@NotBlank @Email String email, @NotBlank @Size(min = 8) String senha) {
    }

    public record Login(@NotBlank @Email String email, @NotBlank String senha) {
    }

    public record Token(String token, String tipo, long expiracaoSegundos) {
    }
}
