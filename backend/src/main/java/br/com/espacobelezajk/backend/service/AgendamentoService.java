package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.AgendamentoResponse;
import br.com.espacobelezajk.backend.dto.CriarAgendamentoRequest;
import br.com.espacobelezajk.backend.dto.RemarcarAgendamentoRequest;
import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.Servico;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import br.com.espacobelezajk.backend.repository.ServicoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AgendamentoService {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final Duration ANTECEDENCIA_MINIMA = Duration.ofHours(3);

    private final AgendamentoRepository agendamentoRepository;
    private final ServicoRepository servicoRepository;
    private final DisponibilidadeService disponibilidadeService;

    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                              ServicoRepository servicoRepository,
                              DisponibilidadeService disponibilidadeService) {
        this.agendamentoRepository = agendamentoRepository;
        this.servicoRepository = servicoRepository;
        this.disponibilidadeService = disponibilidadeService;
    }

    @Transactional
    public AgendamentoResponse criar(CriarAgendamentoRequest req) {
        String telefone = normalizarTelefone(req.clienteTelefone());
        LocalDateTime agora = LocalDateTime.now(ZONA);

        boolean jaTemAgendamento = agendamentoRepository
                .existsByClienteTelefoneAndStatusAndInicioAfter(telefone, StatusAgendamento.AGENDADO, agora);
        if (jaTemAgendamento) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Você já tem um horário marcado. Cancele ou remarque pelo link que recebeu.");
        }

        boolean horarioLivre = disponibilidadeService
                .horariosLivres(req.data(), req.servicoId())
                .contains(req.hora());
        if (!horarioLivre) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse horário não está disponível. Escolha outro.");
        }

        Servico servico = servicoRepository.getReferenceById(req.servicoId());
        Agendamento agendamento = new Agendamento(
                req.clienteNome().trim(),
                telefone,
                servico,
                req.data().atTime(req.hora())
        );

        try {
            agendamentoRepository.saveAndFlush(agendamento);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse horário acabou de ser reservado por outra pessoa. Escolha outro.");
        }

        return AgendamentoResponse.de(agendamento);
    }

    @Transactional(readOnly = true)
    public AgendamentoResponse consultar(UUID token) {
        return AgendamentoResponse.de(buscarPorToken(token));
    }

    @Transactional
    public AgendamentoResponse cancelar(UUID token) {
        Agendamento agendamento = buscarPorToken(token);
        validarPodeAlterar(agendamento);
        agendamento.setStatus(StatusAgendamento.CANCELADO);
        return AgendamentoResponse.de(agendamento);
    }

    @Transactional
    public AgendamentoResponse remarcar(UUID token, RemarcarAgendamentoRequest req) {
        Agendamento agendamento = buscarPorToken(token);
        validarPodeAlterar(agendamento);

        boolean horarioLivre = disponibilidadeService
                .horariosLivres(req.data(), agendamento.getServico().getId(), agendamento.getId())
                .contains(req.hora());
        if (!horarioLivre) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse horário não está disponível. Escolha outro.");
        }

        agendamento.remarcar(req.data().atTime(req.hora()));
        try {
            agendamentoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse horário acabou de ser reservado por outra pessoa. Escolha outro.");
        }

        return AgendamentoResponse.de(agendamento);
    }

    @Transactional(readOnly = true)
    public List<LocalTime> horariosParaRemarcar(UUID token, LocalDate data) {
        Agendamento agendamento = buscarPorToken(token);
        validarPodeAlterar(agendamento);
        return disponibilidadeService.horariosLivres(
                data, agendamento.getServico().getId(), agendamento.getId());
    }

    private void validarPodeAlterar(Agendamento agendamento) {
        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Este agendamento não pode mais ser alterado.");
        }

        LocalDateTime limite = agendamento.getInicio().minus(ANTECEDENCIA_MINIMA);
        if (LocalDateTime.now(ZONA).isAfter(limite)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Alterações só podem ser feitas até 3 horas antes. Entre em contato com o salão.");
        }
    }

    private Agendamento buscarPorToken(UUID token) {
        return agendamentoRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Agendamento não encontrado."));
    }

    static String normalizarTelefone(String telefone) {
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.startsWith("55") && digitos.length() >= 12) {
            digitos = digitos.substring(2);
        }
        if (digitos.length() != 10 && digitos.length() != 11) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe o telefone com DDD.");
        }
        return digitos;
    }
}