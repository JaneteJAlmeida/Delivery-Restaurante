package br.com.delivery.pedido.controller;

import br.com.delivery.pedido.dto.PedidoDtos.*;
import br.com.delivery.pedido.service.PedidoService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService s) {
        service = s;
    }

    @PostMapping
    public ResponseEntity<Response> criar(@Valid @RequestBody Request dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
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
        return ResponseEntity.noContent()
                .build();
    }

}
