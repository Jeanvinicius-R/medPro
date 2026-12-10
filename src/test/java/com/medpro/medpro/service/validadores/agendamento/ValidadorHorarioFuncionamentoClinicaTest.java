package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorHorarioFuncionamentoClinicaTest {

    private final ValidadorHorarioFuncionamentoClinica validador = new ValidadorHorarioFuncionamentoClinica();

    private DadosAgendamentoConsulta dados(String data) {
        return new DadosAgendamentoConsulta(1L, 1L, LocalDateTime.parse(data));
    }

    // 2030-01-07 é segunda-feira, 2030-01-12 é sábado
    @ParameterizedTest
    @ValueSource(strings = {"2030-01-07T07:00:00", "2030-01-07T18:00:00", "2030-01-12T10:00:00"})
    void aceitaHorarioDeFuncionamento(String data) {
        assertDoesNotThrow(() -> validador.validar(dados(data)));
    }

    // 2030-01-13 é domingo
    @ParameterizedTest
    @ValueSource(strings = {"2030-01-13T10:00:00", "2030-01-07T06:59:00", "2030-01-07T18:01:00", "2030-01-07T19:00:00"})
    void recusaDomingoEForaDoHorario(String data) {
        assertThrows(ValidacaoException.class, () -> validador.validar(dados(data)));
    }
}
