package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.RelatorioResponse;
import com.agenda.agendamento.service.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "5. Relatórios", description = "Indicadores para o administrador.")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @Operation(summary = "Relatório de faturamento (ADMIN)",
            description = "Total faturado e quantidade de agendamentos, por serviço e por profissional, "
                    + "no período informado. Agendamentos cancelados não entram na soma.")
    @ApiResponse(responseCode = "200", description = "Relatório gerado")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @GetMapping("/faturamento")
    @PreAuthorize("hasRole('ADMIN')")
    public RelatorioResponse faturamento(
            @Parameter(description = "Data inicial (AAAA-MM-DD). Opcional.", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @Parameter(description = "Data final (AAAA-MM-DD). Opcional.", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return service.faturamento(de, ate);
    }
}