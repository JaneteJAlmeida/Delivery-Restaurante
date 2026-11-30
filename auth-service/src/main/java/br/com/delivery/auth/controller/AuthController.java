package br.com.delivery.auth.controller;

import br.com.delivery.auth.dto.AuthDtos.*;
import br.com.delivery.auth.service.AuthService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService s) {
        service = s;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<Void> cadastro(@Valid @RequestBody Cadastro dto) {
        service.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public Token login(@Valid @RequestBody Login dto) {
        return service.login(dto);
    }
}
