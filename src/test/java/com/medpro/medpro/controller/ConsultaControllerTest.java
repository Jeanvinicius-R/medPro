package com.medpro.medpro.controller;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.infra.security.SecurityConfigurations;
import com.medpro.medpro.infra.security.TokenService;
import com.medpro.medpro.model.dto.DadosDetalhamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.UsuarioRepository;
import com.medpro.medpro.service.AgendaDeConsultas;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConsultaController.class)
@Import({SecurityConfigurations.class, TokenService.class})
class ConsultaControllerTest {

    private static final String AGENDAMENTO = """
            {"idPaciente": 1, "idMedico": 2, "data": "2040-03-05T10:00:00"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AgendaDeConsultas agenda;

    @MockitoBean
    private ConsultaRepository consultaRepository;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    @WithMockUser
    void agendamentoValidoRetorna201ComLocation() throws Exception {
        when(agenda.agendar(any())).thenReturn(
                new DadosDetalhamentoConsulta(7L, 2L, 1L, LocalDateTime.parse("2040-03-05T10:00:00")));

        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content(AGENDAMENTO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/consultas/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.idMedico").value(2));
    }

    @Test
    @WithMockUser
    void regraVioladaRetorna400ComMensagem() throws Exception {
        when(agenda.agendar(any())).thenThrow(new ValidacaoException("Regra violada"));

        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content(AGENDAMENTO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Regra violada"));
    }

    @Test
    @WithMockUser
    void camposInvalidosRetornam400ComLista() throws Exception {
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[?(@.campo == 'idPaciente')]").exists())
                .andExpect(jsonPath("$[?(@.campo == 'data')]").exists());
        verifyNoInteractions(agenda);
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content(AGENDAMENTO))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(""));
        verifyNoInteractions(agenda);
    }

    @Test
    @WithMockUser
    void detalhamentoRetorna200() throws Exception {
        var medico = mock(Medico.class);
        when(medico.getId()).thenReturn(2L);
        var paciente = mock(Paciente.class);
        when(paciente.getId()).thenReturn(1L);
        when(consultaRepository.getReferenceById(7L)).thenReturn(
                new Consulta(7L, medico, paciente, LocalDateTime.parse("2040-03-05T10:00:00"), null));

        mvc.perform(get("/consultas/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.idMedico").value(2))
                .andExpect(jsonPath("$.idPaciente").value(1))
                .andExpect(jsonPath("$.data").value("2040-03-05T10:00:00"));
    }

    @Test
    @WithMockUser
    void consultaInexistenteRetorna404SemCorpo() throws Exception {
        when(consultaRepository.getReferenceById(99L)).thenThrow(new EntityNotFoundException());

        mvc.perform(get("/consultas/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}
