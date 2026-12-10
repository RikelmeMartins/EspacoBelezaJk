package br.com.espacobelezajk.backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record CriarAgendamentoRequest(

        @NotBlank(message = "Informe seu nome.")
        @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
        String clienteNome,

        @NotBlank(message = "Informe seu telefone.")
        @Pattern(regexp = "^[0-9()+\\-\\s]{10,20}$", message = "Telefone inválido.")
        String clienteTelefone,

        @NotNull(message = "Escolha um serviço.")
        Long servicoId,

        @NotNull(message = "Escolha uma data.")
        @FutureOrPresent(message = "A data não pode estar no passado.")
        LocalDate data,

        @NotNull(message = "Escolha um horário.")
        LocalTime hora
) {
}