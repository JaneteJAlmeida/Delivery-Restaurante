package br.com.delivery.cliente.service;

import br.com.delivery.cliente.dto.ClienteDtos.*;
import br.com.delivery.cliente.entity.Cliente;
import br.com.delivery.cliente.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService {
    private final ClienteRepository repo;

    public ClienteService(ClienteRepository repo) {
        this.repo = repo;
    }

    public Response criar(Request dto) {
        return response(repo.save(new Cliente(dto.nome(), dto.email(), dto.telefone())));
    }

    @Transactional(readOnly = true)
    public List<Response> listar() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public Response buscar(Long id) {
        return response(repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Cliente não encontrado")));
    }

    public Response atualizar(Long id, Request dto) {
        Cliente atual = repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Cliente não encontrado"));
        return response(repo.save(atualizarEntidade(atual, dto)));
    }

    protected Cliente atualizarEntidade(Cliente atual, Request dto) {
        atual.setNome(dto.nome());
        atual.setEmail(dto.email());
        atual.setTelefone(dto.telefone());
        return atual;
    }

    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new java.util.NoSuchElementException("Cliente não encontrado");
        repo.deleteById(id);
    }

    private Response response(Cliente e) {
        return new Response(e.getId(), e.getNome(), e.getEmail(), e.getTelefone());
    }
}
