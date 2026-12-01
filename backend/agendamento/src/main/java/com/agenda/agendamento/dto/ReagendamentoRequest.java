package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReagendamentoRequest(
        @Schema(description = "Novo início do atendimento (data futura, 09:00 às 18:00)",
                example = "2026-12-16T14:00:00") @NotNull LocalDateTime dataHoraInicio) {
}