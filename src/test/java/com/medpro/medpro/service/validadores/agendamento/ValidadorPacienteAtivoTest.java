package com.medpro.medpro.service.validadores.agendamento;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidadorPacienteAtivoTest {

    @Mock
    private PacienteRepository repository;

    @InjectMocks
    private ValidadorPacienteAtivo validador;

    private final DadosAgendamentoConsulta dados =
            new DadosAgendamentoConsulta(1L, 2L, LocalDateTime.now().plusDays(1));

    private void cadastroAtivo(boolean ativo) {
        var cadastro = mock(Paciente.class);
        when(cadastro.isAtivo()).thenReturn(ativo);
        when(repository.getReferenceById(dados.idPaciente())).thenReturn(cadastro);
    }

    @Test
    void aceitaAtivo() {
        cadastroAtivo(true);
        assertDoesNotThrow(() -> validador.validar(dados));
    }

    @Test
    void recusaInativo() {
        cadastroAtivo(false);
        assertThrows(ValidacaoException.class, () -> validador.validar(dados));
    }
}
