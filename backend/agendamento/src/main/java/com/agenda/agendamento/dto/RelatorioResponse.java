package com.agenda.agendamento.dto;

import java.math.BigDecimal;
import java.util.List;

public record RelatorioResponse(
        BigDecimal totalGeral,
        long totalAgendamentos,
        List<ItemRelatorio> porServico,
        List<ItemRelatorio> porProfissional) {

    public record ItemRelatorio(String nome, long quantidade, BigDecimal total) {
    }
}