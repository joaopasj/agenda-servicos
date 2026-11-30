package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.LoginRequest;
import com.agenda.agendamento.dto.RegistroRequest;
import com.agenda.agendamento.dto.TokenResponse;
import com.agenda.agendamento.model.Perfil;
import com.agenda.agendamento.model.Usuario;
import com.agenda.agendamento.repository.UsuarioRepository;
import com.agenda.agendamento.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokens) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse registrar(@Valid @RequestBody RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Usuario u = new Usuario();
        u.setNome(req.nome().trim());
        u.setEmail(email);
        u.setSenha(encoder.encode(req.senha()));
        u.setTelefone(req.telefone());
        u.setPerfil(Perfil.CLIENTE);
        usuarios.save(u);
        return new TokenResponse(tokens.gerar(u), u.getNome(), u.getPerfil().name());
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        Usuario u = usuarios.findByEmail(req.email().trim().toLowerCase())
                .filter(x -> encoder.matches(req.senha(), x.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        return new TokenResponse(tokens.gerar(u), u.getNome(), u.getPerfil().name());
    }
}