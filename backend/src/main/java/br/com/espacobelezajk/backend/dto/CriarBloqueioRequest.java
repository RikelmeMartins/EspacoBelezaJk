package br.com.espacobelezajk.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CriarBloqueioRequest(

        @NotNull(message = "Informe o início do bloqueio.")
        LocalDateTime inicio,

        @NotNull(message = "Informe o fim do bloqueio.")
        LocalDateTime fim,

        @Size(max = 150, message = "O motivo pode ter no máximo 150 caracteres.")
        String motivo
) {
}