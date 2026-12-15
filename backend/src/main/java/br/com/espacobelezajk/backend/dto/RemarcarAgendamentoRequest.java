package br.com.espacobelezajk.backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record RemarcarAgendamentoRequest(

        @NotNull(message = "Escolha uma data.")
        @FutureOrPresent(message = "A data não pode estar no passado.")
        LocalDate data,

        @NotNull(message = "Escolha um horário.")
        LocalTime hora
) {
}