package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.AgendamentoRequest;
import com.agenda.agendamento.dto.AgendamentoResponse;
import com.agenda.agendamento.dto.ReagendamentoRequest;
import com.agenda.agendamento.model.StatusAgendamento;
import com.agenda.agendamento.service.AgendamentoService;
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
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AgendamentoRequest req) {
        return service.criar(idDe(jwt), req);
    }

    @GetMapping("/meus")
    public List<AgendamentoResponse> meus(@AuthenticationPrincipal Jwt jwt) {
        return service.listarDoCliente(idDe(jwt));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AgendamentoResponse> listar(
            @RequestParam(required = false) Long profissionalId,
            @RequestParam(required = false) StatusAgendamento status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listarTodos(profissionalId, status, data);
    }

    @GetMapping("/horarios")
    public List<LocalDateTime> horarios(
            @RequestParam Long profissionalId,
            @RequestParam Long servicoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.horariosDisponiveis(profissionalId, servicoId, data);
    }

    @PatchMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        boolean admin = "ADMIN".equals(jwt.getClaimAsString("perfil"));
        return service.cancelar(id, idDe(jwt), admin);
    }

    @PatchMapping("/{id}/concluir")
    @PreAuthorize("hasRole('ADMIN')")
    public AgendamentoResponse concluir(@PathVariable Long id) {
        return service.concluir(id);
    }

    private Long idDe(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    @PatchMapping("/{id}/reagendar")
    public AgendamentoResponse reagendar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                         @Valid @RequestBody ReagendamentoRequest req) {
        boolean admin = "ADMIN".equals(jwt.getClaimAsString("perfil"));
        return service.reagendar(id, idDe(jwt), admin, req.dataHoraInicio());
    }
}