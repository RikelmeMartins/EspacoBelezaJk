package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.FaturamentoPorServico;
import br.com.espacobelezajk.backend.dto.RelatorioResponse;
import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RelatorioService {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final int MAXIMO_DE_DIAS = 366;

    private final AgendamentoRepository agendamentoRepository;

    public RelatorioService(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    public RelatorioResponse gerar(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data final não pode ser antes da inicial.");
        }
        if (!fim.isBefore(inicio.plusDays(MAXIMO_DE_DIAS))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Consulte no máximo um ano por vez.");
        }

        List<Agendamento> agendamentos = agendamentoRepository
                .buscarAgendaDoPeriodo(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());

        List<Agendamento> concluidos = agendamentos.stream()
                .filter(a -> a.getStatus() == StatusAgendamento.CONCLUIDO)
                .toList();

        LocalDateTime agora = LocalDateTime.now(ZONA);
        long pendentes = agendamentos.stream()
                .filter(a -> a.getStatus() == StatusAgendamento.AGENDADO)
                .filter(a -> a.getFim().isBefore(agora))
                .count();

        return new RelatorioResponse(
                inicio,
                fim,
                somar(concluidos),
                concluidos.size(),
                contar(agendamentos, StatusAgendamento.FALTOU),
                contar(agendamentos, StatusAgendamento.CANCELADO),
                pendentes,
                agruparPorServico(concluidos));
    }

    private List<FaturamentoPorServico> agruparPorServico(List<Agendamento> concluidos) {
        Map<Long, List<Agendamento>> porServico = concluidos.stream()
                .collect(Collectors.groupingBy(a -> a.getServico().getId()));

        return porServico.values().stream()
                .map(grupo -> new FaturamentoPorServico(
                        grupo.getFirst().getServico().getNome(),
                        grupo.size(),
                        somar(grupo)))
                .sorted(Comparator.comparing(FaturamentoPorServico::total).reversed())
                .toList();
    }

    private BigDecimal somar(List<Agendamento> agendamentos) {
        return agendamentos.stream()
                .map(Agendamento::getPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long contar(List<Agendamento> agendamentos, StatusAgendamento status) {
        return agendamentos.stream()
                .filter(a -> a.getStatus() == status)
                .count();
    }
}