package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.repository.ConsultaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidadorPacienteSemOutraConsultaNoDiaTest {

    @Mock
    private ConsultaRepository repository;

    @InjectMocks
    private ValidadorPacienteSemOutraConsultaNoDia validador;

    private final DadosAgendamentoConsulta dados =
            new DadosAgendamentoConsulta(1L, 2L, LocalDateTime.parse("2030-01-07T10:00:00"));

    private void existeConsultaNoDia(boolean existe) {
        when(repository.existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(
                1L, LocalDateTime.parse("2030-01-07T00:00:00"), LocalDateTime.parse("2030-01-07T23:59:59")))
                .thenReturn(existe);
    }

    @Test
    void aceitaPacienteSemConsultaNoDia() {
        existeConsultaNoDia(false);
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @Test
    void recusaSegundaConsultaNoMesmoDia() {
        existeConsultaNoDia(true);
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }
}
