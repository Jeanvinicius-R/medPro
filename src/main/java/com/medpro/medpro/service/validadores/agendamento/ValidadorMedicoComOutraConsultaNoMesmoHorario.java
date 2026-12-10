package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ValidadorMedicoComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    @Autowired
    private ConsultaRepository repository;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }
        // Ocupado se outra consulta começa menos de 1 hora antes ou depois
        var ocupado = repository.existsByMedicoIdAndDataAfterAndDataBeforeAndMotivoCancelamentoIsNull(
                dados.idMedico(), dados.data().minus(Consulta.DURACAO), dados.data().plus(Consulta.DURACAO));
        if (ocupado) {
            throw new ValidacaoException("Médico já possui outra consulta agendada nesse horário");
        }
    }
}
