package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ValidadorHorarioAntecedencia implements ValidadorAgendamentoDeConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.data().isBefore(LocalDateTime.now().plusMinutes(30))) {
            throw new ValidacaoException("A consulta deve ser agendada com antecedência mínima de 30 minutos");
        }
    }
}
