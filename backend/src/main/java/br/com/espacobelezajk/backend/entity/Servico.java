package br.com.espacobelezajk.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "servico")
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 100)
    private  String nome;

    @Column(name = "duracao_min", nullable = false)
    private Integer duracaoMin;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private Boolean ativo = true;

    protected Servico() {}

    public Servico(String nome, Integer duracaoMin, BigDecimal preco) {
        this.nome = nome;
        this.duracaoMin = duracaoMin;
        this.preco = preco;
    }

    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public  Integer getDuracaoMin() { return duracaoMin; }
    public void setDuracaoMin(Integer duracaoMin) { this.duracaoMin = duracaoMin; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public  Boolean getAtivo() { return ativo; }
    public  void setAtivo(Boolean ativo) { this.ativo = ativo; }
}