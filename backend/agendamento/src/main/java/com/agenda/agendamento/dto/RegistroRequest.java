package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @Schema(description = "Nome completo", example = "Maria Silva") @NotBlank String nome,
        @Schema(description = "E-mail (deve ser único)", example = "maria@email.com") @NotBlank @Email String email,
        @Schema(description = "Senha com no mínimo 6 caracteres", example = "123456")
        @NotBlank @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres") String senha,
        @Schema(description = "Telefone (opcional)", example = "21999990000") String telefone) {
}