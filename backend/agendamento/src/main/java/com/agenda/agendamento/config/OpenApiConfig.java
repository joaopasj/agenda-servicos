package com.agenda.agendamento.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Hora Marcada - API de Agendamento de Serviços",
                version = "1.0",
                description = """
                        API REST do sistema **Hora Marcada**: clientes agendam serviços com profissionais, \
                        e o administrador gerencia serviços, profissionais e a agenda.

                        ### Como testar (30 segundos)
                        1. Clique em **Authorize** (cadeado, no topo).
                        2. Na seção **loginSenha**, informe `username` = `admin@agenda.com` e `password` = `admin123`. \
                        Deixe client_id e client_secret em branco.
                        3. Clique em **Authorize** e depois em **Close**. Pronto: todos os endpoints já funcionam.

                        ### Perfis de acesso
                        | Perfil | O que pode fazer |
                        |---|---|
                        | CLIENTE | Consultar serviços e profissionais, agendar, ver, reagendar e cancelar os próprios agendamentos |
                        | ADMIN | Tudo do cliente, mais CRUD de serviços e profissionais, lista geral de agendamentos, concluir e relatórios |

                        ### Regras de negócio
                        - Não há dois agendamentos sobrepostos para o mesmo profissional (**409**)
                        - Não é possível agendar no passado nem fora do horário de funcionamento, 09:00 às 18:00 (**400**)
                        - O cliente só cancela ou reagenda com no mínimo 2 horas de antecedência e apenas os próprios agendamentos (**400** / **403**)

                        ### Códigos de resposta comuns
                        **401** sem login válido, **403** sem permissão para a ação, \
                        **400** dados inválidos, **409** conflito.
                        """,
                contact = @Contact(name = "João Paulo", url = "https://github.com/joaopasj/agenda-servicos")),
        security = {
                @SecurityRequirement(name = "loginSenha"),
                @SecurityRequirement(name = "bearerAuth")
        })
@SecurityScheme(
        name = "loginSenha",
        type = SecuritySchemeType.OAUTH2,
        description = "Informe o e-mail em username e a senha em password. Deixe client_id e client_secret em branco.",
        flows = @OAuthFlows(password = @OAuthFlow(tokenUrl = "/auth/token")))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Alternativa: cole o token retornado por POST /auth/login (sem a palavra Bearer).")
public class OpenApiConfig {
}