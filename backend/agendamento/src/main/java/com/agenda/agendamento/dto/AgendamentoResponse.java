package com.agenda.agendamento.dto;

import com.agenda.agendamento.model.StatusAgendamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AgendamentoResponse(
        Long id,
        String clienteNome,
        String profissionalNome,
        String servicoNome,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        StatusAgendamento status,
        BigDecimal precoCobrado,
        Long profissionalId,
        Long servicoId) {
}