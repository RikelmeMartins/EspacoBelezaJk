package br.com.espacobelezajk.backend.dto;

import br.com.espacobelezajk.backend.entity.Servico;

import java.math.BigDecimal;

public record ServicoResponse(Long id, String nome, Integer duracaoMin, BigDecimal preco, Boolean ativo) {

    public static ServicoResponse de(Servico servico) {
        return new ServicoResponse(
                servico.getId(),
                servico.getNome(),
                servico.getDuracaoMin(),
                servico.getPreco(),
                servico.getAtivo());
    }
}