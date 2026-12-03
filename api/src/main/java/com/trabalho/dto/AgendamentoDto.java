package com.trabalho.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

public final class AgendamentoDto {

    private AgendamentoDto() {
    }

    // Recebe as credenciais e o horário da nova reserva.
    public record Agendar(
            String email,
            String senha,
            @NotNull @Future OffsetDateTime horario
    ) {
        @Override
        public String toString() {
            return "AgendamentoDto.Agendar";
        }
    }

    // Identifica a reserva existente e recebe o novo horário.
    public record Reagendar(
            String email,
            String senha,
            @NotNull @Positive Long agendamentoId,
            @NotNull @Future OffsetDateTime novoHorario
    ) {
        @Override
        public String toString() {
            return "AgendamentoDto.Reagendar";
        }
    }

    // Identifica a reserva que o paciente quer cancelar.
    public record Cancelar(
            String email,
            String senha,
            @NotNull @Positive Long agendamentoId
    ) {
        @Override
        public String toString() {
            return "AgendamentoDto.Cancelar";
        }
    }

    // Recebe as credenciais para consultar os próprios agendamentos.
    public record Consultar(String email, String senha) {

        @Override
        public String toString() {
            return "AgendamentoDto.Consultar";
        }
    }

    // Devolve os dados da reserva após a operação.
    public record Resposta(Long id, OffsetDateTime horario, String status) {
    }
}