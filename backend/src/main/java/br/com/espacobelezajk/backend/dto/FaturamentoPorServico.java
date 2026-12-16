package br.com.espacobelezajk.backend.dto;

import java.math.BigDecimal;

public record FaturamentoPorServico(String servico, long quantidade, BigDecimal total) {
}