package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.AgendamentoResponse;
import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class AgendaService {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final int MAXIMO_DE_DIAS = 31;

    private final AgendamentoRepository agendamentoRepository;

    public AgendaService(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    public List<AgendamentoResponse> listar(LocalDate inicio, LocalDate fim) {
        LocalDate ultimoDia = fim == null ? inicio : fim;

        if (ultimoDia.isBefore(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data final não pode ser antes da inicial.");
        }
        if (!ultimoDia.isBefore(inicio.plusDays(MAXIMO_DE_DIAS))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Consulte no máximo 31 dias por vez.");
        }

        return agendamentoRepository
                .buscarAgendaDoPeriodo(inicio.atStartOfDay(), ultimoDia.plusDays(1).atStartOfDay()).stream()
                .map(AgendamentoResponse::de)
                .toList();
    }

    @Transactional
    public AgendamentoResponse concluir(Long id) {
        return registrarResultado(id, StatusAgendamento.CONCLUIDO);
    }

    @Transactional
    public AgendamentoResponse marcarFalta(Long id) {
        return registrarResultado(id, StatusAgendamento.FALTOU);
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        Agendamento agendamento = buscar(id);
        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Só é possível cancelar um atendimento que ainda está agendado.");
        }
        agendamento.setStatus(StatusAgendamento.CANCELADO);
        return AgendamentoResponse.de(agendamento);
    }

    private AgendamentoResponse registrarResultado(Long id, StatusAgendamento resultado) {
        Agendamento agendamento = buscar(id);
        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Este agendamento foi cancelado.");
        }
        if (agendamento.getInicio().isAfter(LocalDateTime.now(ZONA))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse atendimento ainda não começou.");
        }
        agendamento.setStatus(resultado);
        return AgendamentoResponse.de(agendamento);
    }

    private Agendamento buscar(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Agendamento não encontrado."));
    }
}