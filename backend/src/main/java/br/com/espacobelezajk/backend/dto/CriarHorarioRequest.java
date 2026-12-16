package br.com.espacobelezajk.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record CriarHorarioRequest(

        @NotNull(message = "Informe o dia da semana.")
        @Min(value = 1, message = "O dia deve ser de 1 (segunda) a 7 (domingo).")
        @Max(value = 7, message = "O dia deve ser de 1 (segunda) a 7 (domingo).")
        Integer diaSemana,

        @NotNull(message = "Informe a hora de início.")
        LocalTime horaInicio,

        @NotNull(message = "Informe a hora de fim.")
        LocalTime horaFim
) {
}