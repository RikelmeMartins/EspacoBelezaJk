package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.Bloqueio;
import br.com.espacobelezajk.backend.entity.HorarioTrabalho;
import br.com.espacobelezajk.backend.entity.Servico;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import br.com.espacobelezajk.backend.repository.BloqueioRepository;
import br.com.espacobelezajk.backend.repository.HorarioTrabalhoRepository;
import br.com.espacobelezajk.backend.repository.ServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class DisponibilidadeService {

    private static final Duration INTERVALO = Duration.ofMinutes(30);
    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    private final ServicoRepository servicoRepository;
    private final HorarioTrabalhoRepository horarioTrabalhoRepository;
    private final BloqueioRepository bloqueioRepository;
    private final AgendamentoRepository agendamentoRepository;

    public DisponibilidadeService(ServicoRepository servicoRepository,
                                  HorarioTrabalhoRepository horarioTrabalhoRepository,
                                  BloqueioRepository bloqueioRepository,
                                  AgendamentoRepository agendamentoRepository) {
        this.servicoRepository = servicoRepository;
        this.horarioTrabalhoRepository = horarioTrabalhoRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional(readOnly = true)
    public List<LocalTime> horariosLivres(LocalDate data, Long servicoId) {
        return horariosLivres(data, servicoId, null);
    }

    @Transactional(readOnly = true)
    public List<LocalTime> horariosLivres(LocalDate data, Long servicoId, Long agendamentoIgnoradoId) {
        Servico servico = servicoRepository.findById(servicoId)
                .filter(Servico::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado."));

        LocalDateTime agora = LocalDateTime.now(ZONA);
        if (data.isBefore(agora.toLocalDate())) {
            return List.of();
        }

        Duration duracao = Duration.ofMinutes(servico.getDuracaoMin());
        List<Intervalo> ocupados = buscarOcupados(data, agendamentoIgnoradoId);

        short diaSemana = (short) data.getDayOfWeek().getValue();
        List<HorarioTrabalho> periodos = horarioTrabalhoRepository.findByDiaSemanaOrderByHoraInicioAsc(diaSemana);

        List<LocalTime> livres = new ArrayList<>();
        for (HorarioTrabalho periodo : periodos) {
            LocalDateTime inicioPeriodo = data.atTime(periodo.getHoraInicio());
            LocalDateTime fimPeriodo = data.atTime(periodo.getHoraFim());

            for (LocalDateTime candidato = inicioPeriodo;
                 !candidato.plus(duracao).isAfter(fimPeriodo);
                 candidato = candidato.plus(INTERVALO)) {

                LocalDateTime fimCandidato = candidato.plus(duracao);

                if (candidato.isBefore(agora)) {
                    continue;
                }
                if (cruzaAlgum(candidato, fimCandidato, ocupados)) {
                    continue;
                }
                livres.add(candidato.toLocalTime());
            }
        }
        return livres;
    }

    private List<Intervalo> buscarOcupados(LocalDate data, Long agendamentoIgnoradoId) {
        LocalDateTime inicioDia = data.atStartOfDay();
        LocalDateTime fimDia = data.plusDays(1).atStartOfDay();

        List<Intervalo> ocupados = new ArrayList<>();
        for (Bloqueio b : bloqueioRepository.buscarQueCruzam(inicioDia, fimDia)) {
            ocupados.add(new Intervalo(b.getInicio(), b.getFim()));
        }
        for (Agendamento a : agendamentoRepository.buscarAtivosQueCruzam(inicioDia, fimDia)) {
            if (a.getId().equals(agendamentoIgnoradoId)) {
                continue;
            }
            ocupados.add(new Intervalo(a.getInicio(), a.getFim()));
        }
        return ocupados;
    }

    private boolean cruzaAlgum(LocalDateTime inicio, LocalDateTime fim, List<Intervalo> ocupados) {
        for (Intervalo o : ocupados) {
            if (o.cruza(inicio, fim)) {
                return true;
            }
        }
        return false;
    }

    private record Intervalo(LocalDateTime inicio, LocalDateTime fim) {
        boolean cruza(LocalDateTime outroInicio, LocalDateTime outroFim) {
            return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
        }
    }
}