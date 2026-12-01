package com.agenda.agendamento.service;

import com.agenda.agendamento.dto.RelatorioResponse;
import com.agenda.agendamento.dto.RelatorioResponse.ItemRelatorio;
import com.agenda.agendamento.model.Agendamento;
import com.agenda.agendamento.model.StatusAgendamento;
import com.agenda.agendamento.repository.AgendamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RelatorioService {

    private final AgendamentoRepository agendamentos;

    public RelatorioService(AgendamentoRepository agendamentos) {
        this.agendamentos = agendamentos;
    }

    @Transactional(readOnly = true)
    public RelatorioResponse faturamento(LocalDate de, LocalDate ate) {
        List<Agendamento> ativos = agendamentos.findAll().stream()
                .filter(a -> a.getStatus() != StatusAgendamento.CANCELADO)
                .filter(a -> de == null || !a.getDataHoraInicio().toLocalDate().isBefore(de))
                .filter(a -> ate == null || !a.getDataHoraInicio().toLocalDate().isAfter(ate))
                .toList();

        return new RelatorioResponse(
                somar(ativos),
                ativos.size(),
                agrupar(ativos, a -> a.getServico().getNome()),
                agrupar(ativos, a -> a.getProfissional().getNome()));
    }

    private BigDecimal somar(List<Agendamento> lista) {
        return lista.stream().map(Agendamento::getPrecoCobrado).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<ItemRelatorio> agrupar(List<Agendamento> lista, Function<Agendamento, String> chave) {
        return lista.stream().collect(Collectors.groupingBy(chave)).entrySet().stream()
                .map(e -> new ItemRelatorio(e.getKey(), e.getValue().size(), somar(e.getValue())))
                .sorted(Comparator.comparing(ItemRelatorio::total).reversed())
                .toList();
    }
}