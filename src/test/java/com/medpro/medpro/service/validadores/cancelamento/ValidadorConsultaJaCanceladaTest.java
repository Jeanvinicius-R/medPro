package com.medpro.medpro.service.validadores.cancelamento;

import com.medpro.medpro.enums.MotivoCancelamento;
import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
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
class ValidadorConsultaJaCanceladaTest {

    @Mock
    private ConsultaRepository repository;

    @InjectMocks
    private ValidadorConsultaJaCancelada validador;

    private final DadosCancelamentoConsulta dados =
            new DadosCancelamentoConsulta(1L, MotivoCancelamento.OUTROS);

    private void consulta(LocalDateTime data, MotivoCancelamento motivo) {
        when(repository.getReferenceById(1L)).thenReturn(new Consulta(1L, null, null, data, motivo));
    }

    @Test
    void aceitaConsultaAtiva() {
        consulta(LocalDateTime.now().plusDays(3), null);
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @Test
    void recusaConsultaJaCancelada() {
        consulta(LocalDateTime.now().plusDays(3), MotivoCancelamento.PACIENTE_DESISTIU);
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }
}
