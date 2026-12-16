package br.com.espacobelezajk.backend.dto;

import br.com.espacobelezajk.backend.entity.Bloqueio;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record BloqueioResponse(
        Long id,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime inicio,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fim,
        String motivo
) {

    public static BloqueioResponse de(Bloqueio bloqueio) {
        return new BloqueioResponse(
                bloqueio.getId(),
                bloqueio.getInicio(),
                bloqueio.getFim(),
                bloqueio.getMotivo());
    }
}