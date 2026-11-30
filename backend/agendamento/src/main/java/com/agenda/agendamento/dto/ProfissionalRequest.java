package com.agenda.agendamento.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfissionalRequest(@NotBlank String nome, String especialidade) {
}