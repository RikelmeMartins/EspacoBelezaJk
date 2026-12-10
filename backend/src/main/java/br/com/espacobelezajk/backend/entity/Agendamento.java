package br.com.espacobelezajk.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agendamento")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_nome", nullable = false, length = 100)
    private String clienteNome;

    @Column(name = "cliente_telefone", nullable = false, length = 20)
    private String clienteTelefone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID token;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected Agendamento() {
    }

    public Agendamento(String clienteNome, String clienteTelefone, Servico servico, LocalDateTime inicio) {
        this.clienteNome = clienteNome;
        this.clienteTelefone = clienteTelefone;
        this.servico = servico;
        this.inicio = inicio;
        this.fim = inicio.plusMinutes(servico.getDuracaoMin());
        this.preco = servico.getPreco();
        this.status = StatusAgendamento.AGENDADO;
        this.token = UUID.randomUUID();
        this.criadoEm = LocalDateTime.now();
    }

    public void remarcar(LocalDateTime novoInicio) {
        this.inicio = novoInicio;
        this.fim = novoInicio.plusMinutes(servico.getDuracaoMin());
    }

    public Long getId() { return id; }
    public String getClienteNome() { return clienteNome; }
    public String getClienteTelefone() { return clienteTelefone; }
    public Servico getServico() { return servico; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFim() { return fim; }
    public BigDecimal getPreco() { return preco; }
    public UUID getToken() { return token; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public StatusAgendamento getStatus() { return status; }
    public void setStatus(StatusAgendamento status) { this.status = status; }
}