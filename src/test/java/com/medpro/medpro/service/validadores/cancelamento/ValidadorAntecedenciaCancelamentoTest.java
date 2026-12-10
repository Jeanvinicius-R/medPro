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
class ValidadorAntecedenciaCancelamentoTest {

    @Mock
    private ConsultaRepository repository;

    @InjectMocks
    private ValidadorAntecedenciaCancelamento validador;

    private final DadosCancelamentoConsulta dados =
            new DadosCancelamentoConsulta(1L, MotivoCancelamento.OUTROS);

    private void consulta(LocalDateTime data, MotivoCancelamento motivo) {
        when(repository.getReferenceById(1L)).thenReturn(new Consulta(1L, null, null, data, motivo));
    }

    @Test
    void aceitaComMaisDe24Horas() {
        consulta(LocalDateTime.now().plusHours(25), null);
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @Test
    void recusaComMenosDe24Horas() {
        consulta(LocalDateTime.now().plusHours(23), null);
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }
}
