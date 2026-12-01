package com.agenda.agendamento;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AgendamentoIntegracaoTest {

    @Autowired
    private MockMvc mvc;

    // ---------- utilitários ----------

    private String extrair(MvcResult resultado, String regex) throws Exception {
        Matcher m = Pattern.compile(regex).matcher(resultado.getResponse().getContentAsString());
        assertThat(m.find()).as("padrão %s na resposta", regex).isTrue();
        return m.group(1);
    }

    private String registrarCliente() throws Exception {
        String corpo = """
                {"nome":"Cliente Teste","email":"cliente-%s@teste.com","senha":"123456","telefone":"21999990000"}
                """.formatted(UUID.randomUUID());
        MvcResult r = mvc.perform(post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn();
        return extrair(r, "\"token\":\"([^\"]+)\"");
    }

    private String loginAdmin() throws Exception {
        MvcResult r = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@agenda.com\",\"senha\":\"admin123\"}"))
                .andExpect(status().isOk()).andReturn();
        return extrair(r, "\"token\":\"([^\"]+)\"");
    }

    private String corpoAgendamento(LocalDate data, String hora) {
        return "{\"servicoId\":1,\"profissionalId\":1,\"dataHoraInicio\":\"%sT%s\"}".formatted(data, hora);
    }

    private MvcResult agendar(String token, LocalDate data, String hora, int statusEsperado) throws Exception {
        return mvc.perform(post("/agendamentos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAgendamento(data, hora)))
                .andExpect(status().is(statusEsperado)).andReturn();
    }

    // ---------- autenticação e autorização ----------

    @Test
    @DisplayName("Login com senha errada retorna 401")
    void loginInvalido() throws Exception {
        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@agenda.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Rota protegida sem token retorna 401")
    void semToken() throws Exception {
        mvc.perform(get("/servicos")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Cadastro com senha curta retorna 400")
    void senhaCurta() throws Exception {
        mvc.perform(post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"A\",\"email\":\"a@teste.com\",\"senha\":\"123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Cliente consegue listar serviços")
    void clienteListaServicos() throws Exception {
        String token = registrarCliente();
        mvc.perform(get("/servicos").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Cliente não pode criar serviço (403) e admin pode (201)")
    void apenasAdminCriaServico() throws Exception {
        String corpo = "{\"nome\":\"Hidratação\",\"descricao\":\"Tratamento\",\"duracaoMinutos\":40,\"preco\":55.00}";

        mvc.perform(post("/servicos")
                        .header("Authorization", "Bearer " + registrarCliente())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isForbidden());

        mvc.perform(post("/servicos")
                        .header("Authorization", "Bearer " + loginAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Lista geral de agendamentos: admin 200, cliente 403")
    void listaGeralSoParaAdmin() throws Exception {
        mvc.perform(get("/agendamentos").header("Authorization", "Bearer " + loginAdmin()))
                .andExpect(status().isOk());
        mvc.perform(get("/agendamentos").header("Authorization", "Bearer " + registrarCliente()))
                .andExpect(status().isForbidden());
    }

    // ---------- regras de negócio ----------

    @Test
    @DisplayName("Agendamento válido retorna 201")
    void agendarComSucesso() throws Exception {
        agendar(registrarCliente(), LocalDate.now().plusDays(10), "10:00:00", 201);
    }

    @Test
    @DisplayName("Mesmo profissional e horário: segundo agendamento retorna 409")
    void conflitoDeHorario() throws Exception {
        LocalDate data = LocalDate.now().plusDays(12);
        agendar(registrarCliente(), data, "10:00:00", 201);
        agendar(registrarCliente(), data, "10:00:00", 409);
    }

    @Test
    @DisplayName("Horário que sobrepõe parcialmente outro agendamento retorna 409")
    void conflitoParcial() throws Exception {
        LocalDate data = LocalDate.now().plusDays(13);
        agendar(registrarCliente(), data, "10:00:00", 201);   // ocupa 10:00 às 10:30
        agendar(registrarCliente(), data, "10:15:00", 409);   // começa no meio do anterior
        agendar(registrarCliente(), data, "10:30:00", 201);   // começa quando o outro termina
    }

    @Test
    @DisplayName("Agendar no passado retorna 400")
    void agendarNoPassado() throws Exception {
        agendar(registrarCliente(), LocalDate.now().minusDays(1), "10:00:00", 400);
    }

    @Test
    @DisplayName("Agendar fora do horário de funcionamento retorna 400")
    void foraDoExpediente() throws Exception {
        agendar(registrarCliente(), LocalDate.now().plusDays(14), "20:00:00", 400);
    }

    @Test
    @DisplayName("Cliente não pode cancelar agendamento de outro cliente (403)")
    void cancelarDeOutroCliente() throws Exception {
        MvcResult criado = agendar(registrarCliente(), LocalDate.now().plusDays(15), "11:00:00", 201);
        String id = extrair(criado, "\"id\":(\\d+)");

        mvc.perform(patch("/agendamentos/" + id + "/cancelar")
                        .header("Authorization", "Bearer " + registrarCliente()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Cancelar libera o horário para outro cliente")
    void cancelarLiberaHorario() throws Exception {
        LocalDate data = LocalDate.now().plusDays(16);
        String dono = registrarCliente();
        MvcResult criado = agendar(dono, data, "14:00:00", 201);
        String id = extrair(criado, "\"id\":(\\d+)");

        mvc.perform(patch("/agendamentos/" + id + "/cancelar")
                        .header("Authorization", "Bearer " + dono))
                .andExpect(status().isOk());

        agendar(registrarCliente(), data, "14:00:00", 201);
    }

    @Test
    @DisplayName("Reagendar move o agendamento e libera o horário antigo")
    void reagendar() throws Exception {
        LocalDate data = LocalDate.now().plusDays(17);
        String dono = registrarCliente();
        MvcResult criado = agendar(dono, data, "10:00:00", 201);
        String id = extrair(criado, "\"id\":(\\d+)");

        mvc.perform(patch("/agendamentos/" + id + "/reagendar")
                        .header("Authorization", "Bearer " + dono)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataHoraInicio\":\"" + data + "T16:00:00\"}"))
                .andExpect(status().isOk());

        agendar(registrarCliente(), data, "10:00:00", 201);   // horário antigo ficou livre
        agendar(registrarCliente(), data, "16:00:00", 409);   // horário novo está ocupado
    }
}