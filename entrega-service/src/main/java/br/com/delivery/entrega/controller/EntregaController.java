package br.com.delivery.entrega.controller;

import br.com.delivery.entrega.dto.EntregaDtos.*;
import br.com.delivery.entrega.service.EntregaService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/entregas")
public class EntregaController {
    private final EntregaService service;

    public EntregaController(EntregaService s) {
        service = s;
    }

    @PostMapping
    public ResponseEntity<Response> criar(@Valid @RequestBody Request dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.criar(dto));
    }

    @GetMapping
    public List<Response> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Response buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public Response atualizar(@PathVariable Long id, @Valid @RequestBody Request dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity
                .noContent()
                .build();
    }

}
