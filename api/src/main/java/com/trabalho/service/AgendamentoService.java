package com.trabalho.service;

import com.trabalho.dto.AgendamentoDto;
import com.trabalho.model.Agendamento;
import com.trabalho.repository.AgendamentoRepository;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final AutenticacaoPacienteService autenticacao;
    private final DisponibilidadeService disponibilidade;

    // Recebe o repositório e o serviço que verifica as credenciais do paciente.
    public AgendamentoService(
            AgendamentoRepository repository,
            AutenticacaoPacienteService autenticacao,
            DisponibilidadeService disponibilidade
    ) {
        this.repository = repository;
        this.autenticacao = autenticacao;
        this.disponibilidade = disponibilidade;
    }

    // Reserva o horário para o paciente identificado pelas credenciais.
    public AgendamentoDto.Resposta agendar(AgendamentoDto.Agendar entrada) {
        Long pacienteId = autenticacao.autenticar(entrada.email(), entrada.senha());

        // Confere se o horário pertence à grade da clínica e está livre antes de gravar.
        disponibilidade.validarHorarioParaReserva(entrada.horario(), null);

        Agendamento agendamento = new Agendamento(pacienteId, entrada.horario());
        return salvar(agendamento);
    }

    // Reagenda uma reserva ativa que pertence ao paciente autenticado.
    @Transactional
    public AgendamentoDto.Resposta reagendar(AgendamentoDto.Reagendar entrada) {
        Long pacienteId = autenticacao.autenticar(entrada.email(), entrada.senha());

        Agendamento reserva = repository.findByIdAndPacienteId(
                entrada.agendamentoId(), pacienteId
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Agendamento não encontrado."
        ));

        if (reserva.getStatus() == Agendamento.Status.CANCELADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "O agendamento está cancelado."
            );
        }

        disponibilidade.validarHorarioParaReserva(entrada.novoHorario(), reserva.getHorario());
        reserva.setHorario(entrada.novoHorario());
        return salvar(reserva);
    }

    // Cancela a reserva do paciente autenticado e libera o horário na agenda.
    @Transactional
    public AgendamentoDto.Resposta cancelar(AgendamentoDto.Cancelar entrada) {
        Long pacienteId = autenticacao.autenticar(entrada.email(), entrada.senha());

        Agendamento reserva = repository.findByIdAndPacienteId(
                entrada.agendamentoId(), pacienteId
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Agendamento não encontrado."
        ));

        reserva.setStatus(Agendamento.Status.CANCELADO);
        return salvar(reserva);
    }

    // Grava a reserva e converte a violação do índice de horário em conflito.
    private AgendamentoDto.Resposta salvar(Agendamento agendamento) {
        try {
            Agendamento salvo = repository.saveAndFlush(agendamento);
            return paraResposta(salvo);
        } catch (DataIntegrityViolationException erro) {
            if (erro.getMostSpecificCause() instanceof PSQLException pg
                    && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage() != null
                    && "uk_agendamentos_horario_ativo"
                    .equals(pg.getServerErrorMessage().getConstraint())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Horário já ocupado."
                );
            }

            throw erro;
        }
    }
    // Busca as reservas pelo ID obtido na autenticação.
    public List<AgendamentoDto.Resposta> listarMeus(AgendamentoDto.Consultar entrada) {
        Long pacienteId = autenticacao.autenticar(entrada.email(), entrada.senha());

        return repository.findByPacienteIdOrderByHorarioDescIdDesc(pacienteId)
                .stream()
                .map(this::paraResposta)
                .toList();
    }

    // Monta a mesma resposta usada nas operações de agendamento.
    private AgendamentoDto.Resposta paraResposta(Agendamento reserva) {
        return new AgendamentoDto.Resposta(
                reserva.getId(),
                reserva.getHorario(),
                reserva.getStatus().name()
        );
    }
}