package com.medpro.medpro.model.dto;

import com.medpro.medpro.enums.MotivoCancelamento;
import com.medpro.medpro.model.entity.Consulta;

import java.time.LocalDateTime;

public record DadosListagemConsulta(
        Long id,
        DadosResumoPessoa paciente,
        DadosResumoPessoa medico,
        LocalDateTime data,
        MotivoCancelamento motivoCancelamento,
        boolean cancelada) {

    public DadosListagemConsulta(Consulta consulta) {
        this(consulta.getId(),
                new DadosResumoPessoa(consulta.getPaciente().getId(), consulta.getPaciente().getNome()),
                new DadosResumoPessoa(consulta.getMedico().getId(), consulta.getMedico().getNome()),
                consulta.getData(),
                consulta.getMotivoCancelamento(),
                consulta.isCancelada());
    }
}
