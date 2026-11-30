package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.ProfissionalRequest;
import com.agenda.agendamento.model.Profissional;
import com.agenda.agendamento.repository.ProfissionalRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {

    private final ProfissionalRepository repo;

    public ProfissionalController(ProfissionalRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Profissional> listar() {
        return repo.findByAtivoTrue();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Profissional criar(@Valid @RequestBody ProfissionalRequest req) {
        return repo.save(aplicar(new Profissional(), req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Profissional atualizar(@PathVariable Long id, @Valid @RequestBody ProfissionalRequest req) {
        return repo.save(aplicar(buscar(id), req));
    }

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