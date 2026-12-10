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
class ValidadorMedicoComOutraConsultaNoMesmoHorarioTest {

    @Mock
    private ConsultaRepository repository;

    @InjectMocks
    private ValidadorMedicoComOutraConsultaNoMesmoHorario validador;

    private final DadosAgendamentoConsulta dados =
            new DadosAgendamentoConsulta(1L, 2L, LocalDateTime.parse("2030-01-07T10:00:00"));

    @Test
    void aceitaMedicoLivre() {
        when(repository.existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(2L, dados.data())).thenReturn(false);
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @Test
    void recusaMedicoOcupado() {
        when(repository.existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(2L, dados.data())).thenReturn(true);
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }
}
