package com.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "agendamentos", schema = "public")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paciente_id", nullable = false)
    private Long pacienteId;

    @Column(nullable = false)
    private OffsetDateTime horario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Status status;

    // O JPA usa este construtor ao carregar um agendamento do banco.
    protected Agendamento() {
    }

    // Cria uma reserva ativa para o paciente autenticado.
    public Agendamento(Long pacienteId, OffsetDateTime horario) {
        this.pacienteId = pacienteId;
        this.horario = horario;
        this.status = Status.AGENDADO;
    }

    public enum Status {
        AGENDADO,
        CANCELADO
    }
}