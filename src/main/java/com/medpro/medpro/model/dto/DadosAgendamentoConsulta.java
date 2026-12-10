package com.medpro.medpro.model.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// idMedico é opcional: sem ele, a API escolhe um médico disponível
public record DadosAgendamentoConsulta(
        @NotNull Long idPaciente,
        Long idMedico,
        @NotNull @Future LocalDateTime data) {
}
