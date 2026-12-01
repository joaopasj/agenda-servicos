package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.AgendamentoRequest;
import com.agenda.agendamento.dto.AgendamentoResponse;
import com.agenda.agendamento.dto.ReagendamentoRequest;
import com.agenda.agendamento.model.StatusAgendamento;
import com.agenda.agendamento.service.AgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/agendamentos")
@Tag(name = "4. Agendamentos", description = "Criação e gestão de agendamentos. O cliente só enxerga e altera os próprios; o ADMIN vê todos.")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @Operation(summary = "Criar agendamento",
            description = "Agenda um serviço com um profissional. O fim é calculado pela duração do serviço, "
                    + "e o preço é gravado no agendamento. O usuário é identificado pelo token.")
    @ApiResponse(responseCode = "201", description = "Agendamento criado")
    @ApiResponse(responseCode = "400", description = "Data no passado ou fora do horário de funcionamento (09:00 às 18:00)")
    @ApiResponse(responseCode = "404", description = "Serviço ou profissional não encontrado")
    @ApiResponse(responseCode = "409", description = "Horário indisponível para este profissional")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody AgendamentoRequest req) {
        return service.criar(idDe(jwt), req);
    }

    @Operation(summary = "Meus agendamentos", description = "Lista os agendamentos do usuário logado, do mais recente ao mais antigo.")
    @ApiResponse(responseCode = "200", description = "Lista de agendamentos")
    @GetMapping("/meus")
    public List<AgendamentoResponse> meus(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.listarDoCliente(idDe(jwt));
    }

    @Operation(summary = "Listar todos os agendamentos (ADMIN)",
            description = "Lista geral, com filtros opcionais por profissional, status e data.")
    @ApiResponse(responseCode = "200", description = "Lista de agendamentos")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AgendamentoResponse> listar(
            @Parameter(description = "Filtra pelo id do profissional") @RequestParam(required = false) Long profissionalId,
            @Parameter(description = "Filtra pelo status: AGENDADO, CONCLUIDO ou CANCELADO") @RequestParam(required = false) StatusAgendamento status,
            @Parameter(description = "Filtra pela data (AAAA-MM-DD)", example = "2026-12-15")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listarTodos(profissionalId, status, data);
    }

    @Operation(summary = "Consultar horários disponíveis",
            description = "Retorna os horários livres (de 30 em 30 minutos, 09:00 às 18:00) de um profissional "
                    + "para um serviço em uma data, já descontando conflitos e horários passados.")
    @ApiResponse(responseCode = "200", description = "Lista de horários livres")
    @ApiResponse(responseCode = "404", description = "Serviço não encontrado")
    @GetMapping("/horarios")
    public List<LocalDateTime> horarios(
            @Parameter(description = "Id do profissional", example = "1") @RequestParam Long profissionalId,
            @Parameter(description = "Id do serviço", example = "1") @RequestParam Long servicoId,
            @Parameter(description = "Data (AAAA-MM-DD)", example = "2026-12-15")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.horariosDisponiveis(profissionalId, servicoId, data);
    }

    @Operation(summary = "Cancelar agendamento",
            description = "O cliente só cancela os próprios agendamentos, com no mínimo 2 horas de antecedência. "
                    + "O ADMIN pode cancelar qualquer um. O horário volta a ficar livre.")
    @ApiResponse(responseCode = "200", description = "Agendamento cancelado")
    @ApiResponse(responseCode = "400", description = "Agendamento não está ativo ou falta menos de 2 horas")
    @ApiResponse(responseCode = "403", description = "Agendamento pertence a outro cliente")
    @ApiResponse(responseCode = "404", description = "Agendamento não encontrado")
    @PatchMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                        @PathVariable Long id) {
        boolean admin = "ADMIN".equals(jwt.getClaimAsString("perfil"));
        return service.cancelar(id, idDe(jwt), admin);
    }

    @Operation(summary = "Reagendar",
            description = "Muda o horário de um agendamento ativo, mantendo serviço e profissional. "
                    + "Valem as mesmas regras de conflito, expediente e antecedência.")
    @ApiResponse(responseCode = "200", description = "Agendamento reagendado")
    @ApiResponse(responseCode = "400", description = "Data inválida, fora do expediente ou antecedência insuficiente")
    @ApiResponse(responseCode = "403", description = "Agendamento pertence a outro cliente")
    @ApiResponse(responseCode = "409", description = "Novo horário indisponível")
    @PatchMapping("/{id}/reagendar")
    public AgendamentoResponse reagendar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                         @PathVariable Long id,
                                         @Valid @RequestBody ReagendamentoRequest req) {
        boolean admin = "ADMIN".equals(jwt.getClaimAsString("perfil"));
        return service.reagendar(id, idDe(jwt), admin, req.dataHoraInicio());
    }

    @Operation(summary = "Concluir agendamento (ADMIN)", description = "Marca um agendamento ativo como CONCLUIDO.")
    @ApiResponse(responseCode = "200", description = "Agendamento concluído")
    @ApiResponse(responseCode = "400", description = "Agendamento não está ativo")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @PatchMapping("/{id}/concluir")
    @PreAuthorize("hasRole('ADMIN')")
    public AgendamentoResponse concluir(@PathVariable Long id) {
        return service.concluir(id);
    }

    private Long idDe(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}