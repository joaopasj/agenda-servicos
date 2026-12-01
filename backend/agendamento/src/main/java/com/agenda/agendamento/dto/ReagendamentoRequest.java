package com.agenda.agendamento.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReagendamentoRequest(@NotNull LocalDateTime dataHoraInicio) {
}