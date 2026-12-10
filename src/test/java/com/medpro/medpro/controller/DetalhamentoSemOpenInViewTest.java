package com.medpro.medpro.controller;

import com.medpro.medpro.enums.Especialidade;
import com.medpro.medpro.model.dto.DadosCadastroMedico;
import com.medpro.medpro.model.dto.DadosCadastroPaciente;
import com.medpro.medpro.model.dto.DadosEndereco;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sem @Transactional na classe de propósito: uma transação aberta pelo teste esconderia
// o erro de carregamento preguiçoso que aparece com spring.jpa.open-in-view=false
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class DetalhamentoSemOpenInViewTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private ConsultaRepository consultaRepository;

    private Medico medico;
    private Paciente paciente;
    private Consulta consulta;

    @BeforeEach
    void criarDados() {
        var endereco = new DadosEndereco("Rua A", null, null, "Centro", "São Carlos", "SP", "13560000");
        medico = medicoRepository.save(new Medico(new DadosCadastroMedico("Médico Detalhe",
                "detalhe.medico@teste.com", "1699999999", "999901", Especialidade.CARDIOLOGIA, endereco)));
        paciente = pacienteRepository.save(new Paciente(new DadosCadastroPaciente("Paciente Detalhe",
                "detalhe.paciente@teste.com", "1699999999", "99999999901", endereco)));
        consulta = consultaRepository.save(
                new Consulta(null, medico, paciente, LocalDateTime.parse("2040-03-05T10:00:00"), null));
    }

    @AfterEach
    void apagarDados() {
        consultaRepository.delete(consulta);
        medicoRepository.delete(medico);
        pacienteRepository.delete(paciente);
    }

    @Test
    void detalhaMedico() throws Exception {
        mvc.perform(get("/medicos/{id}", medico.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endereco.cidade").value("São Carlos"));
    }

    @Test
    void detalhaPaciente() throws Exception {
        mvc.perform(get("/pacientes/{id}", paciente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endereco.cidade").value("São Carlos"));
    }

    @Test
    void detalhaConsulta() throws Exception {
        mvc.perform(get("/consultas/{id}", consulta.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMedico").value(medico.getId()))
                .andExpect(jsonPath("$.idPaciente").value(paciente.getId()));
    }

    @Test
    void idInexistenteRetorna404() throws Exception {
        for (var recurso : new String[]{"medicos", "pacientes", "consultas"}) {
            mvc.perform(get("/{recurso}/999999999", recurso))
                    .andExpect(status().isNotFound());
        }
    }
}
