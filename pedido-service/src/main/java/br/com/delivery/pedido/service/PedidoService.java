package br.com.delivery.pedido.service;

import br.com.delivery.pedido.dto.PedidoDtos.*;
import br.com.delivery.pedido.entity.Pedido;
import br.com.delivery.pedido.repository.PedidoRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Service
@Transactional
public class PedidoService {
    private final PedidoRepository repo;
    private final org.springframework.web.client.RestTemplate rest;

    public PedidoService(PedidoRepository repo, org.springframework.web.client.RestTemplate rest) {
        this.repo = repo;
        this.rest = rest;
    }

    public Response criar(Request dto) {
        validarVinculo(dto.clienteId());
        return response(repo.save(new Pedido(dto.clienteId(), dto.descricao(), dto.valorTotal(), dto.status())));
    }

    @Transactional(readOnly = true)
    public List<Response> listar() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public Response buscar(Long id) {
        return response(repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Pedido não encontrado")));
    }

    public Response atualizar(Long id, Request dto) {
        Pedido atual = repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Pedido não encontrado"));
        validarVinculo(dto.clienteId());
        return response(repo.save(atualizarEntidade(atual, dto)));
    }

    private void validarVinculo(Long id) {
        try {
            String url = System.getenv().getOrDefault("CLIENTE_SERVICE_URL", "http://localhost:8082") + "/api/clientes/" + id;
            HttpHeaders headers = new HttpHeaders();
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                String auth = attrs.getRequest().getHeader("Authorization");
                if (auth != null) {
                    headers.set("Authorization", auth);
                }
            }
            rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Object.class);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Cliente informado não existe ou serviço relacionado indisponível");
        }
    }

    protected Pedido atualizarEntidade(Pedido atual, Request dto) {
        atual.setClienteId(dto.clienteId());
        atual.setDescricao(dto.descricao());
        atual.setValorTotal(dto.valorTotal());
        atual.setStatus(dto.status());
        return atual;
    }

    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new java.util.NoSuchElementException("Pedido não encontrado");
        repo.deleteById(id);
    }

    private Response response(Pedido e) {
        return new Response(e.getId(), e.getClienteId(), e.getDescricao(), e.getValorTotal(), e.getStatus());
    }
}
