package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TokenResponse(
        @Schema(description = "Token JWT: use no botão Authorize") String token,
        @Schema(description = "Nome do usuário", example = "Administrador") String nome,
        @Schema(description = "Perfil de acesso", example = "ADMIN") String perfil) {
}