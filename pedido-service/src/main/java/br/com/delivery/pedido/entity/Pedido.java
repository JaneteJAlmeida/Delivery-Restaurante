package br.com.delivery.pedido.entity;

import javax.persistence.*;

@Entity
@Table(name = "PEDIDOS")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;
    @Column(nullable = true)
    private Long clienteId;
    @Column(nullable = true)
    private String descricao;
    @Column(precision = 18, scale = 2)
    private java.math.BigDecimal valorTotal;
    @Column(nullable = true)
    private String status;

    protected Pedido() {
    }

    public Pedido(Long clienteId, String descricao, java.math.BigDecimal valorTotal, String status) {
        this.clienteId = clienteId;
        this.descricao = descricao;
        this.valorTotal = valorTotal;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long value) {
        this.clienteId = value;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String value) {
        this.descricao = value;
    }

    public java.math.BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(java.math.BigDecimal value) {
        this.valorTotal = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String value) {
        this.status = value;
    }

}
