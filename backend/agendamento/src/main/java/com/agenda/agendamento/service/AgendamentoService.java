package com.agenda.agendamento.service;

import com.agenda.agendamento.dto.AgendamentoRequest;
import com.agenda.agendamento.dto.AgendamentoResponse;
import com.agenda.agendamento.model.*;
import com.agenda.agendamento.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AgendamentoService {

    private static final LocalTime ABERTURA = LocalTime.of(9, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(18, 0);
    private static final int INTERVALO_MINUTOS = 30;
    private static final int ANTECEDENCIA_CANCELAR_HORAS = 2;

    private final AgendamentoRepository agendamentos;
    private final UsuarioRepository usuarios;
    private final ServicoRepository servicos;
    private final ProfissionalRepository profissionais;

    public AgendamentoService(AgendamentoRepository agendamentos, UsuarioRepository usuarios,
                              ServicoRepository servicos, ProfissionalRepository profissionais) {
        this.agendamentos = agendamentos;
        this.usuarios = usuarios;
        this.servicos = servicos;
        this.profissionais = profissionais;
    }

    @Transactional
    public AgendamentoResponse criar(Long clienteId, AgendamentoRequest req) {
        Usuario cliente = usuarios.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        Servico servico = servicos.findById(req.servicoId()).filter(Servico::isAtivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));
        Profissional profissional = profissionais.findById(req.profissionalId()).filter(Profissional::isAtivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado"));

        LocalDateTime inicio = req.dataHoraInicio();
        LocalDateTime fim = inicio.plusMinutes(servico.getDuracaoMinutos());

        if (inicio.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível agendar no passado");
        }
        if (!inicio.toLocalDate().equals(fim.toLocalDate())
                || inicio.toLocalTime().isBefore(ABERTURA) || fim.toLocalTime().isAfter(FECHAMENTO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Fora do horário de funcionamento (09:00 às 18:00)");
        }
        if (agendamentos.existeConflito(profissional.getId(), inicio, fim)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário indisponível para este profissional");
        }

        Agendamento a = new Agendamento();
        a.setCliente(cliente);
        a.setProfissional(profissional);
        a.setServico(servico);
        a.setDataHoraInicio(inicio);
        a.setDataHoraFim(fim);
        a.setPrecoCobrado(servico.getPreco());
        a.setStatus(StatusAgendamento.AGENDADO);
        return paraResposta(agendamentos.save(a));
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id, Long usuarioId, boolean admin) {
        Agendamento a = buscar(id);
        if (!admin && !a.getCliente().getId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode cancelar este agendamento");
        }
        if (a.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas agendamentos ativos podem ser cancelados");
        }
        if (!admin && LocalDateTime.now().plusHours(ANTECEDENCIA_CANCELAR_HORAS).isAfter(a.getDataHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cancelamento permitido com no mínimo " + ANTECEDENCIA_CANCELAR_HORAS + " horas de antecedência");
        }
        a.setStatus(StatusAgendamento.CANCELADO);
        return paraResposta(agendamentos.save(a));
    }

    @Transactional
    public AgendamentoResponse concluir(Long id) {
        Agendamento a = buscar(id);
        if (a.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas agendamentos ativos podem ser concluídos");
        }
        a.setStatus(StatusAgendamento.CONCLUIDO);
        return paraResposta(agendamentos.save(a));
    }

    @Transactional
    public AgendamentoResponse reagendar(Long id, Long usuarioId, boolean admin, LocalDateTime novoInicio) {
        Agendamento a = buscar(id);
        if (!admin && !a.getCliente().getId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode reagendar este agendamento");
        }
        if (a.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas agendamentos ativos podem ser reagendados");
        }
        if (!admin && LocalDateTime.now().plusHours(ANTECEDENCIA_CANCELAR_HORAS).isAfter(a.getDataHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Reagendamento permitido com no mínimo " + ANTECEDENCIA_CANCELAR_HORAS + " horas de antecedência");
        }
        LocalDateTime novoFim = novoInicio.plusMinutes(a.getServico().getDuracaoMinutos());
        if (novoInicio.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível reagendar para o passado");
        }
        if (!novoInicio.toLocalDate().equals(novoFim.toLocalDate())
                || novoInicio.toLocalTime().isBefore(ABERTURA) || novoFim.toLocalTime().isAfter(FECHAMENTO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Fora do horário de funcionamento (09:00 às 18:00)");
        }
        if (agendamentos.existeConflitoExceto(a.getProfissional().getId(), novoInicio, novoFim, a.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário indisponível para este profissional");
        }
        a.setDataHoraInicio(novoInicio);
        a.setDataHoraFim(novoFim);
        return paraResposta(agendamentos.save(a));
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarDoCliente(Long clienteId) {
        return agendamentos.findByClienteIdOrderByDataHoraInicioDesc(clienteId)
                .stream().map(this::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarTodos(Long profissionalId, StatusAgendamento status, LocalDate data) {
        return agendamentos.findAll(Sort.by(Sort.Direction.DESC, "dataHoraInicio")).stream()
                .filter(a -> profissionalId == null || a.getProfissional().getId().equals(profissionalId))
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> data == null || a.getDataHoraInicio().toLocalDate().equals(data))
                .map(this::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public List<LocalDateTime> horariosDisponiveis(Long profissionalId, Long servicoId, LocalDate data) {
        Servico servico = servicos.findById(servicoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));
        int duracao = servico.getDuracaoMinutos();
        LocalDateTime limite = data.atTime(FECHAMENTO);
        List<LocalDateTime> livres = new ArrayList<>();
        for (LocalDateTime t = data.atTime(ABERTURA); !t.plusMinutes(duracao).isAfter(limite);
             t = t.plusMinutes(INTERVALO_MINUTOS)) {
            if (t.isAfter(LocalDateTime.now())
                    && !agendamentos.existeConflito(profissionalId, t, t.plusMinutes(duracao))) {
                livres.add(t);
            }
        }
        return livres;
    }

    private Agendamento buscar(Long id) {
        return agendamentos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
    }

    private AgendamentoResponse paraResposta(Agendamento a) {
        return new AgendamentoResponse(a.getId(), a.getCliente().getNome(), a.getProfissional().getNome(),
                a.getServico().getNome(), a.getDataHoraInicio(), a.getDataHoraFim(), a.getStatus(),
                a.getPrecoCobrado(), a.getProfissional().getId(), a.getServico().getId());
    }
}