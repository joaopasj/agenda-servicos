package com.agenda.agendamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ServicoRequest(
        @NotBlank String nome,
        String descricao,
        @Positive(message = "A duração deve ser maior que zero") int duracaoMinutos,
        @NotNull @Positive(message = "O preço deve ser maior que zero") BigDecimal preco) {
}