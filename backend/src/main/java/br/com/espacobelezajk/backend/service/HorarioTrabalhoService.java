package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.CriarHorarioRequest;
import br.com.espacobelezajk.backend.dto.HorarioResponse;
import br.com.espacobelezajk.backend.entity.HorarioTrabalho;
import br.com.espacobelezajk.backend.repository.HorarioTrabalhoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.util.List;

@Service
public class HorarioTrabalhoService {

    private final HorarioTrabalhoRepository horarioTrabalhoRepository;

    public HorarioTrabalhoService(HorarioTrabalhoRepository horarioTrabalhoRepository) {
        this.horarioTrabalhoRepository = horarioTrabalhoRepository;
    }

    public List<HorarioResponse> listar() {
        return horarioTrabalhoRepository.findAllByOrderByDiaSemanaAscHoraInicioAsc().stream()
                .map(HorarioResponse::de)
                .toList();
    }

    public HorarioResponse criar(CriarHorarioRequest req) {
        if (!req.horaFim().isAfter(req.horaInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A hora de fim deve ser depois da hora de início.");
        }

        DayOfWeek dia = DayOfWeek.of(req.diaSemana());
        boolean cruza = horarioTrabalhoRepository
                .findByDiaSemanaOrderByHoraInicioAsc((short) dia.getValue()).stream()
                .anyMatch(h -> h.getHoraInicio().isBefore(req.horaFim())
                        && req.horaInicio().isBefore(h.getHoraFim()));
        if (cruza) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse período cruza com outro já cadastrado nesse dia.");
        }

        HorarioTrabalho horario = new HorarioTrabalho(dia, req.horaInicio(), req.horaFim());
        return HorarioResponse.de(horarioTrabalhoRepository.save(horario));
    }

    public void remover(Long id) {
        HorarioTrabalho horario = horarioTrabalhoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Horário não encontrado."));
        horarioTrabalhoRepository.delete(horario);
    }
}