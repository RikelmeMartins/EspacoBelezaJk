package br.com.espacobelezajk.backend.dto;

import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public record AgendamentoResponse(
        Long id,
        String clienteNome,
        String clienteTelefone,
        String servico,
        LocalDate data,
        String hora,
        String horaFim,
        BigDecimal preco,
        StatusAgendamento status,
        UUID token
) {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public static AgendamentoResponse de(Agendamento a) {
        return new AgendamentoResponse(
                a.getId(),
                a.getClienteNome(),
                a.getClienteTelefone(),
                a.getServico().getNome(),
                a.getInicio().toLocalDate(),
                a.getInicio().format(HORA),
                a.getFim().format(HORA),
                a.getPreco(),
                a.getStatus(),
                a.getToken()
        );
    }
}