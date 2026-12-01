package com.agenda.agendamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record AgendamentoRequest(
        @Schema(description = "Id do serviço (veja GET /servicos)", example = "1") @NotNull Long servicoId,
        @Schema(description = "Id do profissional (veja GET /profissionais)", example = "1") @NotNull Long profissionalId,
        @Schema(description = "Início do atendimento. Use uma data futura, entre 09:00 e 18:00",
                example = "2026-12-15T10:00:00") @NotNull LocalDateTime dataHoraInicio) {
}