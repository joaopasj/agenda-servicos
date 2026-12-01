package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(description = "E-mail do usuário", example = "admin@agenda.com") @NotBlank String email,
        @Schema(description = "Senha do usuário", example = "admin123") @NotBlank String senha) {
}