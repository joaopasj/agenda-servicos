package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.ServicoRequest;
import com.agenda.agendamento.model.Servico;
import com.agenda.agendamento.repository.ServicoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final ServicoRepository repo;

    public ServicoController(ServicoRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Servico> listar() {
        return repo.findByAtivoTrue();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Servico criar(@Valid @RequestBody ServicoRequest req) {
        return repo.save(aplicar(new Servico(), req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Servico atualizar(@PathVariable Long id, @Valid @RequestBody ServicoRequest req) {
        return repo.save(aplicar(buscar(id), req));
    }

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