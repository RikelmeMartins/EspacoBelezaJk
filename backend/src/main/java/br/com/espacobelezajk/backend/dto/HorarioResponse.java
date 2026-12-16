package br.com.espacobelezajk.backend.dto;

import br.com.espacobelezajk.backend.entity.HorarioTrabalho;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;

public record HorarioResponse(
        Long id,
        Integer diaSemana,
        @JsonFormat(pattern = "HH:mm") LocalTime horaInicio,
        @JsonFormat(pattern = "HH:mm") LocalTime horaFim
) {

    public static HorarioResponse de(HorarioTrabalho horario) {
        return new HorarioResponse(
                horario.getId(),
                horario.getDiaSemana().getValue(),
                horario.getHoraInicio(),
                horario.getHoraFim());
    }
}