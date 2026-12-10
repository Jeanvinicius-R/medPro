package com.medpro.medpro.repository;

import com.medpro.medpro.enums.Especialidade;
import com.medpro.medpro.enums.MotivoCancelamento;
import com.medpro.medpro.model.dto.DadosCadastroMedico;
import com.medpro.medpro.model.dto.DadosCadastroPaciente;
import com.medpro.medpro.model.dto.DadosEndereco;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Usa o PostgreSQL do docker-compose. Cada teste roda numa transação que é desfeita ao final.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MedicoRepositoryTest {

    private static final LocalDateTime DATA = LocalDateTime.parse("2040-03-05T10:00:00");
    private static final DadosEndereco ENDERECO =
            new DadosEndereco("Rua A", null, null, "Centro", "São Carlos", "SP", "13560000");

    @Autowired
    private MedicoRepository repository;

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private TestEntityManager em;

    @BeforeEach
    void desativarMedicosJaExistentes() {
        // Só os médicos criados no teste participam do sorteio (alteração desfeita no rollback)
        em.getEntityManager().createQuery("update Medico m set m.ativo = false").executeUpdate();
    }

    @Test
    void nuncaEscolheMedicoOcupadoOuInativo() {
        var ocupado = medico("ocupado@teste.com", "900001");
        var inativo = medico("inativo@teste.com", "900002");
        inativo.excluir();
        var livre = medico("livre@teste.com", "900003");
        consulta(ocupado, null);
        em.flush();

        for (int i = 0; i < 30; i++) {
            assertThat(sortear(DATA)).isEqualTo(livre);
        }
    }

    @Test
    void retornaNuloQuandoNaoHaMedicoLivre() {
        consulta(medico("ocupado@teste.com", "900001"), null);
        em.flush();

        assertThat(sortear(DATA)).isNull();
    }

    @Test
    void consultaCanceladaNaoOcupaOMedico() {
        var medico = medico("cancelado@teste.com", "900001");
        consulta(medico, MotivoCancelamento.OUTROS);
        em.flush();

        assertThat(sortear(DATA)).isEqualTo(medico);
    }

    @ParameterizedTest
    @ValueSource(strings = {"09:30:00", "10:30:00"})
    void medicoComConsultaSobrepostaNaoEEscolhido(String horario) {
        var medico = medico("ocupado@teste.com", "900001");
        consulta(medico, null);
        em.flush();

        var pedido = LocalDateTime.parse("2040-03-05T" + horario);
        assertThat(sortear(pedido)).isNull();
        assertThat(ocupado(medico, pedido)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"09:00:00", "11:00:00"})
    void medicoLivreUmaHoraAntesOuDepois(String horario) {
        var medico = medico("livre@teste.com", "900001");
        consulta(medico, null);
        em.flush();

        var pedido = LocalDateTime.parse("2040-03-05T" + horario);
        assertThat(sortear(pedido)).isEqualTo(medico);
        assertThat(ocupado(medico, pedido)).isFalse();
    }

    private Medico sortear(LocalDateTime data) {
        return repository.escolherMedicoAleatorioLivre(data.minus(Consulta.DURACAO), data.plus(Consulta.DURACAO));
    }

    private boolean ocupado(Medico medico, LocalDateTime data) {
        return consultaRepository.existsByMedicoIdAndDataAfterAndDataBeforeAndMotivoCancelamentoIsNull(
                medico.getId(), data.minus(Consulta.DURACAO), data.plus(Consulta.DURACAO));
    }

    private Medico medico(String email, String crm) {
        return em.persist(new Medico(new DadosCadastroMedico(
                "Médico de Teste", email, "1", crm, Especialidade.ORTOPEDIA, ENDERECO)));
    }

    private void consulta(Medico medico, MotivoCancelamento motivo) {
        var paciente = em.persist(new Paciente(new DadosCadastroPaciente(
                "Paciente de Teste", "paciente@teste.com", "1", "99999999999", ENDERECO)));
        em.persist(new Consulta(null, medico, paciente, DATA, motivo));
    }
}
