package com.agenda.agendamento.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record AgendamentoRequest(
        @NotNull Long servicoId,
        @NotNull Long profissionalId,
        @NotNull LocalDateTime dataHoraInicio) {
}