package br.com.delivery.entrega.entity;

import javax.persistence.*;

@Entity
@Table(name = "ENTREGAS")
public class Entrega {
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;
    @Column(nullable = true)
    private Long pedidoId;
    @Column(nullable = true)
    private String endereco;
    @Column(nullable = true)
    private String status;

    protected Entrega() {
    }

    public Entrega(Long pedidoId, String endereco, String status) {
        this.pedidoId = pedidoId;
        this.endereco = endereco;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Long value) {
        this.pedidoId = value;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String value) {
        this.endereco = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String value) {
        this.status = value;
    }

}
