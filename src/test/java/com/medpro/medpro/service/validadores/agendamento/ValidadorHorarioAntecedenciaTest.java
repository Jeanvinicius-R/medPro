package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorHorarioAntecedenciaTest {

    private final ValidadorHorarioAntecedencia validador = new ValidadorHorarioAntecedencia();

    @Test
    void aceitaComMaisDe30Minutos() {
        var dados = new DadosAgendamentoConsulta(1L, 1L, LocalDateTime.now().plusMinutes(31));
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @Test
    void recusaComMenosDe30Minutos() {
        var dados = new DadosAgendamentoConsulta(1L, 1L, LocalDateTime.now().plusMinutes(29));
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }
}
