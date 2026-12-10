package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.repository.ConsultaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidadorMedicoComOutraConsultaNoMesmoHorarioTest {

    private static final LocalDateTime CONSULTA_EXISTENTE = LocalDateTime.parse("2030-01-07T10:00:00");

    @Mock
    private ConsultaRepository repository;

    @InjectMocks
    private ValidadorMedicoComOutraConsultaNoMesmoHorario validador;

    // Simula um médico (id 2) com uma consulta às 10:00
    private DadosAgendamentoConsulta pedidoAs(String horario) {
        when(repository.existsByMedicoIdAndDataAfterAndDataBeforeAndMotivoCancelamentoIsNull(eq(2L), any(), any()))
                .thenAnswer(chamada -> CONSULTA_EXISTENTE.isAfter(chamada.getArgument(1))
                        && CONSULTA_EXISTENTE.isBefore(chamada.getArgument(2)));
        return new DadosAgendamentoConsulta(1L, 2L, LocalDateTime.parse("2030-01-07T" + horario));
    }

    @ParameterizedTest
    @ValueSource(strings = {"09:00:00", "11:00:00"})
    void aceitaComUmaHoraDeDiferenca(String horario) {
        var dados = pedidoAs(horario);
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @ParameterizedTest
    @ValueSource(strings = {"09:01:00", "09:30:00", "10:00:00", "10:30:00", "10:59:00"})
    void recusaHorarioSobreposto(String horario) {
        var dados = pedidoAs(horario);
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }

    @Test
    void ignoraQuandoMedicoNaoInformado() {
        var semMedico = new DadosAgendamentoConsulta(1L, null, CONSULTA_EXISTENTE);
        assertDoesNotThrow(() -> validador.validar(semMedico));
        verifyNoInteractions(repository);
    }
}
