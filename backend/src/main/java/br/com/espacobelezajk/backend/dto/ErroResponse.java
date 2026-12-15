package br.com.espacobelezajk.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(String erro, Map<String, String> detalhes) {

    public ErroResponse(String erro) {
        this(erro, null);
    }
}