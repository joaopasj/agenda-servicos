package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ServicoRequest(
        @Schema(description = "Nome do serviço", example = "Hidratação") @NotBlank String nome,
        @Schema(description = "Descrição", example = "Tratamento profundo") String descricao,
        @Schema(description = "Duração em minutos", example = "40")
        @Positive(message = "A duração deve ser maior que zero") int duracaoMinutos,
        @Schema(description = "Preço em reais", example = "55.00")
        @NotNull @Positive(message = "O preço deve ser maior que zero") BigDecimal preco) {
}