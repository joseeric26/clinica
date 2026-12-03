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

    // Gera horários de uma hora e retira os que já passaram ou se sobrepõem a reservas.
    private List<OffsetDateTime> horariosLivres(
            LocalDate data, OffsetDateTime agora, List<OffsetDateTime> ocupados
    ) {
        List<OffsetDateTime> livres = new ArrayList<>();
        if (data.getDayOfWeek().getValue() > 5) {
            return livres;
        }

        for (Turno turno : TURNOS) {
            for (LocalTime hora = turno.inicio();
                 !hora.plusHours(1).isAfter(turno.fim());
                 hora = hora.plusHours(1)) {
                OffsetDateTime inicio = data.atTime(hora).atZone(FUSO).toOffsetDateTime();
                OffsetDateTime fim = inicio.plusHours(1);

                boolean ocupado = ocupados.stream().anyMatch(reserva ->
                        reserva.isBefore(fim) && reserva.plusHours(1).isAfter(inicio)
                );

                if (inicio.isAfter(agora) && !ocupado) {
                    livres.add(inicio);
                }
            }
        }

        return livres;
    }

    public record DiaDisponivel(LocalDate data, List<OffsetDateTime> horariosLivres) {
    }

    private record Turno(LocalTime inicio, LocalTime fim) {
    }
}