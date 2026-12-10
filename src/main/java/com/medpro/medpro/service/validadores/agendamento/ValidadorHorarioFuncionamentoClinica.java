package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    // A clínica fecha às 19:00 e a consulta dura 1 hora
    private static final LocalTime ULTIMO_INICIO = LocalTime.of(18, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var data = dados.data();
        var horario = data.toLocalTime();
        if (data.getDayOfWeek() == DayOfWeek.SUNDAY || horario.isBefore(ABERTURA) || horario.isAfter(ULTIMO_INICIO)) {
            throw new ValidacaoException("Consulta fora do horário de funcionamento da clínica");
        }
    }
}
