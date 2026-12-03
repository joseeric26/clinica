package com.trabalho.service;

import com.trabalho.model.Agendamento;
import com.trabalho.repository.AgendamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class DisponibilidadeService {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    private static final List<Turno> TURNOS = List.of(
            new Turno(LocalTime.of(7, 30), LocalTime.NOON),
            new Turno(LocalTime.of(12, 40), LocalTime.of(17, 30))
    );

    private final AgendamentoRepository repository;

    public DisponibilidadeService(AgendamentoRepository repository) {
        this.repository = repository;
    }

    // Lista sete dias consecutivos a partir de hoje mais o número de semanas.
    public List<DiaDisponivel> listarSemana(int semana) {
        if (semana < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A semana deve ser zero ou maior."
            );
        }

        OffsetDateTime agora = OffsetDateTime.now(FUSO);
        LocalDate primeiroDia = agora.toLocalDate().plusWeeks(semana);
        OffsetDateTime inicio = primeiroDia.atStartOfDay(FUSO).toOffsetDateTime();
        OffsetDateTime fim = primeiroDia.plusDays(7)
                .atStartOfDay(FUSO).toOffsetDateTime();

        List<OffsetDateTime> ocupados = repository.buscarHorariosOcupados(
                Agendamento.Status.AGENDADO, inicio.minusHours(1), fim
        );

        List<DiaDisponivel> dias = new ArrayList<>();
        for (int indice = 0; indice < 7; indice++) {
            LocalDate data = primeiroDia.plusDays(indice);
            dias.add(new DiaDisponivel(data, horariosLivres(data, agora, ocupados)));
        }

        return dias;
    }

    // Filtra a grade do dia pelos horários futuros e livres.
    private List<OffsetDateTime> horariosLivres(
            LocalDate data, OffsetDateTime agora, List<OffsetDateTime> ocupados) {
        return horariosDoDia(data).stream()
                .filter(horario -> horario.isAfter(agora))
                .filter(horario -> !temSobreposicao(horario, ocupados))
                .toList();
    }

    // Gera a grade de uma hora nos dois turnos, de segunda a sexta.
    private List<OffsetDateTime> horariosDoDia(LocalDate data) {
        List<OffsetDateTime> horarios = new ArrayList<>();

        if (data.getDayOfWeek().getValue() > 5) {
            return horarios;
        }

        for (Turno turno : TURNOS) {
            for (LocalTime hora = turno.inicio();
                 !hora.plusHours(1).isAfter(turno.fim());
                 hora = hora.plusHours(1)) {
                horarios.add(data.atTime(hora).atZone(FUSO).toOffsetDateTime());
            }
        }

        return horarios;
    }

    // Confere se o horário pedido está na grade e se a consulta inteira está livre.
    public void validarHorarioParaReserva(OffsetDateTime horario, OffsetDateTime horarioAtual) {
        LocalDate data = horario.atZoneSameInstant(FUSO).toLocalDate();

        if (!horario.isAfter(OffsetDateTime.now(FUSO))
                || horariosDoDia(data).stream().noneMatch(horario::isEqual)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Escolha um horário futuro da grade da clínica."
            );
        }

        List<OffsetDateTime> ocupados = repository.buscarHorariosOcupados(
                Agendamento.Status.AGENDADO, horario.minusHours(1), horario.plusHours(1)
        );

        // Desconsidera a própria reserva ao conferir o novo horário.
        if (horarioAtual != null) {
            ocupados = ocupados.stream()
                    .filter(reserva -> !reserva.isEqual(horarioAtual))
                    .toList();
        }

        if (temSobreposicao(horario, ocupados)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário já ocupado.");
        }
    }

    // Detecta conflito entre consultas de uma hora, inclusive reservas antigas fora da grade.
    private boolean temSobreposicao(
            OffsetDateTime horario, List<OffsetDateTime> ocupados) {
        OffsetDateTime fim = horario.plusHours(1);

        return ocupados.stream().anyMatch(reserva ->
                reserva.isBefore(fim) && reserva.plusHours(1).isAfter(horario)
        );
    }

    public record DiaDisponivel(LocalDate data, List<OffsetDateTime> horariosLivres) {
    }

    private record Turno(LocalTime inicio, LocalTime fim) {
    }
}