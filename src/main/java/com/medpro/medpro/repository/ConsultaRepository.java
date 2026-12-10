package com.medpro.medpro.repository;

import com.medpro.medpro.model.entity.Consulta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    boolean existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(
            Long idPaciente, LocalDateTime inicio, LocalDateTime fim);

    boolean existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(Long idMedico, LocalDateTime data);

    // Carrega médico e paciente na mesma consulta SQL da página
    @Override
    @EntityGraph(attributePaths = {"medico", "paciente"})
    Page<Consulta> findAll(Pageable paginacao);
}
