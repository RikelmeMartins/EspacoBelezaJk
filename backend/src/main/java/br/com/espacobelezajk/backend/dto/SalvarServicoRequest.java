package br.com.espacobelezajk.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SalvarServicoRequest(

        @NotBlank(message = "Informe o nome do serviço.")
        @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
        String nome,

        @NotNull(message = "Informe a duração em minutos.")
        @Min(value = 5, message = "A duração mínima é de 5 minutos.")
        @Max(value = 480, message = "A duração máxima é de 480 minutos.")
        Integer duracaoMin,

        @NotNull(message = "Informe o preço.")
        @DecimalMin(value = "0.00", message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "Preço inválido. Use no máximo 2 casas decimais.")
        BigDecimal preco
) {
}