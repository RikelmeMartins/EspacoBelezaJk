package br.com.espacobelezajk.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RelatorioResponse(
        LocalDate inicio,
        LocalDate fim,
        BigDecimal faturamento,
        long concluidos,
        long faltas,
        long cancelados,
        long pendentes,
        List<FaturamentoPorServico> porServico
) {
}