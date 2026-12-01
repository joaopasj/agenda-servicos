package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.ServicoRequest;
import com.agenda.agendamento.model.Servico;
import com.agenda.agendamento.repository.ServicoRepository;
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
@RequestMapping("/servicos")
@Tag(name = "2. Serviços", description = "Catálogo de serviços. Consulta para qualquer usuário logado; alterações apenas para ADMIN.")
public class ServicoController {

    private final ServicoRepository repo;

    public ServicoController(ServicoRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Listar serviços ativos", description = "Retorna os serviços disponíveis para agendamento.")
    @ApiResponse(responseCode = "200", description = "Lista de serviços")
    @GetMapping
    public List<Servico> listar() {
        return repo.findByAtivoTrue();
    }

    @Operation(summary = "Cadastrar serviço", description = "Apenas ADMIN.")
    @ApiResponse(responseCode = "201", description = "Serviço criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Servico criar(@Valid @RequestBody ServicoRequest req) {
        return repo.save(aplicar(new Servico(), req));
    }

    @Operation(summary = "Atualizar serviço", description = "Apenas ADMIN.")
    @ApiResponse(responseCode = "200", description = "Serviço atualizado")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @ApiResponse(responseCode = "404", description = "Serviço não encontrado")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Servico atualizar(@PathVariable Long id, @Valid @RequestBody ServicoRequest req) {
        return repo.save(aplicar(buscar(id), req));
    }

    @Operation(summary = "Desativar serviço",
            description = "Desativação lógica (ativo = false): o serviço some da lista, mas os agendamentos antigos são preservados. Apenas ADMIN.")
    @ApiResponse(responseCode = "204", description = "Serviço desativado")
    @ApiResponse(responseCode = "403", description = "Usuário não é ADMIN")
    @ApiResponse(responseCode = "404", description = "Serviço não encontrado")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id) {
        Servico s = buscar(id);
        s.setAtivo(false);
        repo.save(s);
    }

    private Servico buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));
    }

    private Servico aplicar(Servico s, ServicoRequest req) {
        s.setNome(req.nome().trim());
        s.setDescricao(req.descricao());
        s.setDuracaoMinutos(req.duracaoMinutos());
        s.setPreco(req.preco());
        return s;
    }
}