package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ProfissionalRequest(
        @Schema(description = "Nome do profissional", example = "Ana Souza") @NotBlank String nome,
        @Schema(description = "Especialidade", example = "Cabelo e barba") String especialidade) {
}