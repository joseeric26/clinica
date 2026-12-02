package com.trabalho.repository;

import com.trabalho.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    // Busca o paciente pelo e-mail informado na autenticação.
    Optional<Paciente> findByEmail(String email);
}