package com.agenda.agendamento.controller;

import com.agenda.agendamento.dto.LoginRequest;
import com.agenda.agendamento.dto.RegistroRequest;
import com.agenda.agendamento.dto.TokenResponse;
import com.agenda.agendamento.model.Perfil;
import com.agenda.agendamento.model.Usuario;
import com.agenda.agendamento.repository.UsuarioRepository;
import com.agenda.agendamento.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.MediaType;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "1. Autenticação", description = "Cadastro e login. Rotas públicas: não exigem token.")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokens) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    @Operation(summary = "Cadastrar cliente",
            description = "Cria uma conta com perfil CLIENTE (senha guardada com BCrypt) e já devolve o token JWT.",
            security = {})
    @ApiResponse(responseCode = "201", description = "Conta criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (e-mail mal formatado, senha com menos de 6 caracteres...)")
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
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

    @Operation(summary = "Fazer login",
            description = "Valida e-mail e senha e devolve o token JWT, com validade de 8 horas. "
                    + "Administrador de exemplo: admin@agenda.com / admin123.",
            security = {})
    @ApiResponse(responseCode = "200", description = "Login realizado")
    @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        Usuario u = usuarios.findByEmail(req.email().trim().toLowerCase())
                .filter(x -> encoder.matches(req.senha(), x.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        return new TokenResponse(tokens.gerar(u), u.getNome(), u.getPerfil().name());
    }

    @Operation(hidden = true)
    @PostMapping(value = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Map<String, Object> token(@RequestParam String username, @RequestParam String password) {
        Usuario u = usuarios.findByEmail(username.trim().toLowerCase())
                .filter(x -> encoder.matches(password, x.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        return Map.of("access_token", tokens.gerar(u), "token_type", "Bearer", "expires_in", 28800);
    }
}