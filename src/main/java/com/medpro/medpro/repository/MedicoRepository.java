package com.medpro.medpro.repository;

import com.medpro.medpro.model.entity.Medico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    // Médico ativo e sem consulta não cancelada que comece dentro do intervalo (limites excluídos),
    // sorteado pelo PostgreSQL
    @Query(value = """
            select m.* from medicos m
            where m.ativo
              and not exists (
                  select 1 from consultas c
                  where c.medico_id = m.id
                    and c.data > :depoisDe
                    and c.data < :antesDe
                    and c.motivo_cancelamento is null)
            order by random()
            limit 1
            """, nativeQuery = true)
    Medico escolherMedicoAleatorioLivre(LocalDateTime depoisDe, LocalDateTime antesDe);
}
