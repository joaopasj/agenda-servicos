package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.ProfissionalRequest;
import com.agenda.agendamento.model.Profissional;
import com.agenda.agendamento.repository.ProfissionalRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/profissionais")
@Tag(name = "3. Profissionais", description = "Profissionais que realizam os atendimentos. Consulta para qualquer usuário logado; alterações apenas para ADMIN.")
public class ProfissionalController {

    private final ProfissionalRepository repo;

    public ProfissionalController(ProfissionalRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Listar profissionais ativos", description = "Retorna os profissionais disponíveis para agendamento.")
    @ApiResponse(responseCode = "200", description = "Lista de profissionais")
    @GetMapping
    public List<Profissional> listar() {
        return repo.findByAtivoTrue();
    }

    @Operation(summary = "Cadastrar profissional", description = "Apenas ADMIN.")
    @ApiResponse(responseCode = "201", description = "Profissional criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Profissional criar(@Valid @RequestBody ProfissionalRequest req) {
        return repo.save(aplicar(new Profissional(), req));
    }

    @Operation(summary = "Atualizar profissional", description = "Apenas ADMIN.")
    @ApiResponse(responseCode = "200", description = "Profissional atualizado")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @ApiResponse(responseCode = "404", description = "Profissional não encontrado")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Profissional atualizar(@PathVariable Long id, @Valid @RequestBody ProfissionalRequest req) {
        return repo.save(aplicar(buscar(id), req));
    }

    @Operation(summary = "Desativar profissional",
            description = "Desativação lógica (ativo = false): preserva os agendamentos antigos. Apenas ADMIN.")
    @ApiResponse(responseCode = "204", description = "Profissional desativado")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @ApiResponse(responseCode = "404", description = "Profissional não encontrado")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id) {
        Profissional p = buscar(id);
        p.setAtivo(false);
        repo.save(p);
    }

    private Profissional buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado"));
    }

    private Profissional aplicar(Profissional p, ProfissionalRequest req) {
        p.setNome(req.nome().trim());
        p.setEspecialidade(req.especialidade());
        return p;
    }
}