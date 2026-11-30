package com.agenda.agendamento.config;

import com.agenda.agendamento.model.*;
import com.agenda.agendamento.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner carregarDados(UsuarioRepository usuarios, ServicoRepository servicos,
                                    ProfissionalRepository profissionais, PasswordEncoder encoder) {
        return args -> {
            if (!usuarios.existsByEmail("admin@agenda.com")) {
                Usuario admin = new Usuario();
                admin.setNome("Administrador");
                admin.setEmail("admin@agenda.com");
                admin.setSenha(encoder.encode("admin123"));
                admin.setPerfil(Perfil.ADMIN);
                usuarios.save(admin);
            }
            if (servicos.count() == 0) {
                servicos.save(novoServico("Corte de cabelo", "Corte simples", 30, "40.00"));
                servicos.save(novoServico("Barba", "Aparar e modelar", 20, "25.00"));
                servicos.save(novoServico("Corte e barba", "Combo completo", 50, "60.00"));
            }
            if (profissionais.count() == 0) {
                profissionais.save(novoProfissional("Carlos Souza", "Cabelo e barba"));
                profissionais.save(novoProfissional("Marina Lima", "Cabelo"));
            }
        };
    }

    private Servico novoServico(String nome, String descricao, int minutos, String preco) {
        Servico s = new Servico();
        s.setNome(nome);
        s.setDescricao(descricao);
        s.setDuracaoMinutos(minutos);
        s.setPreco(new BigDecimal(preco));
        return s;
    }

    private Profissional novoProfissional(String nome, String especialidade) {
        Profissional p = new Profissional();
        p.setNome(nome);
        p.setEspecialidade(especialidade);
        return p;
    }
}