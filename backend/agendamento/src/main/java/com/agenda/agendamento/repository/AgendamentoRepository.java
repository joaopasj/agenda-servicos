package com.agenda.agendamento.repository;

import com.agenda.agendamento.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByClienteIdOrderByDataHoraInicioDesc(Long clienteId);

    // Regra de conflito: existe outro agendamento ativo do mesmo profissional
    // que começa antes do fim e termina depois do início do novo?
    @Query("""
        select count(a) > 0 from Agendamento a
        where a.profissional.id = :profissionalId
          and a.status <> com.agenda.agendamento.model.StatusAgendamento.CANCELADO
          and a.dataHoraInicio < :fim
          and a.dataHoraFim > :inicio
        """)
    boolean existeConflito(@Param("profissionalId") Long profissionalId,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

    @Query("""
        select count(a) > 0 from Agendamento a
        where a.profissional.id = :profissionalId
          and a.id <> :ignorarId
          and a.status <> com.agenda.agendamento.model.StatusAgendamento.CANCELADO
          and a.dataHoraInicio < :fim
          and a.dataHoraFim > :inicio
        """)
    boolean existeConflitoExceto(@Param("profissionalId") Long profissionalId,
                                 @Param("inicio") LocalDateTime inicio,
                                 @Param("fim") LocalDateTime fim,
                                 @Param("ignorarId") Long ignorarId);
}