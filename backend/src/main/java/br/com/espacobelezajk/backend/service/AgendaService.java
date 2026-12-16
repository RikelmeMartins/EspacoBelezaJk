package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.AgendamentoResponse;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class AgendaService {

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
}