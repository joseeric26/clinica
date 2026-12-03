package com.trabalho.repository;

import com.trabalho.model.Agendamento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Busca a reserva do paciente e bloqueia alterações concorrentes nessa linha.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Agendamento> findByIdAndPacienteId(Long id, Long pacienteId);
    // Consulta somente os horários ocupados no intervalo da semana.
    @Query("""
        select a.horario
        from Agendamento a
        where a.status = :status
          and a.horario >= :inicio
          and a.horario < :fim
        order by a.horario
        """)
    List<OffsetDateTime> buscarHorariosOcupados(
            @Param("status") Agendamento.Status status,
            @Param("inicio") OffsetDateTime inicio,
            @Param("fim") OffsetDateTime fim
    );
    // Lista as reservas do paciente, das datas mais recentes para as mais antigas.
    List<Agendamento> findByPacienteIdOrderByHorarioDescIdDesc(Long pacienteId);
}