package com.trabalho.repository;

import com.trabalho.model.Agendamento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Busca a reserva do paciente e bloqueia alterações concorrentes nessa linha.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Agendamento> findByIdAndPacienteId(Long id, Long pacienteId);
}