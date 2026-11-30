package br.com.delivery.entrega.service;

import br.com.delivery.entrega.dto.EntregaDtos.*;
import br.com.delivery.entrega.entity.Entrega;
import br.com.delivery.entrega.repository.EntregaRepository;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.List;

@Service
@Transactional
public class EntregaService {
    private final EntregaRepository repo;
    private final org.springframework.web.client.RestTemplate rest;

    public EntregaService(EntregaRepository repo, org.springframework.web.client.RestTemplate rest) {
        this.repo = repo;
        this.rest = rest;
    }

    public Response criar(Request dto) {
        validarVinculo(dto.pedidoId());
        return response(repo.save(new Entrega(dto.pedidoId(), dto.endereco(), dto.status())));
    }

    @Transactional(readOnly = true)
    public List<Response> listar() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public Response buscar(Long id) {
        return response(repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Entrega não encontrado")));
    }

    public Response atualizar(Long id, Request dto) {
        Entrega atual = repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Entrega não encontrado"));
        validarVinculo(dto.pedidoId());
        return response(repo.save(atualizarEntidade(atual, dto)));
    }

    private void validarVinculo(Long id) {
        try {
            String url = System.getenv().getOrDefault("PEDIDO_SERVICE_URL", "http://localhost:8083") + "/api/pedidos/" + id;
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
            throw new IllegalArgumentException("Pedido informado não existe ou serviço relacionado indisponível");
        }
    }


    protected Entrega atualizarEntidade(Entrega atual, Request dto) {
        atual.setPedidoId(dto.pedidoId());
        atual.setEndereco(dto.endereco());
        atual.setStatus(dto.status());
        return atual;
    }

    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new java.util.NoSuchElementException("Entrega não encontrado");
        repo.deleteById(id);
    }

    private Response response(Entrega e) {
        return new Response(e.getId(), e.getPedidoId(), e.getEndereco(), e.getStatus());
    }
}
