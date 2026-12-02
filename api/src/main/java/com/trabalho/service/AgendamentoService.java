package com.trabalho.service;

import com.trabalho.dto.AgendamentoDto;
import com.trabalho.model.Agendamento;
import com.trabalho.repository.AgendamentoRepository;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final AutenticacaoPacienteService autenticacao;

    // Recebe o repositório e o serviço que verifica as credenciais do paciente.
    public AgendamentoService(
            AgendamentoRepository repository,
            AutenticacaoPacienteService autenticacao
    ) {
        this.repository = repository;
        this.autenticacao = autenticacao;
    }

    // Reserva o horário para o paciente identificado pelas credenciais.
    public AgendamentoDto.Resposta agendar(AgendamentoDto.Agendar entrada) {
        Long pacienteId = autenticacao.autenticar(entrada.email(), entrada.senha());
        Agendamento agendamento = new Agendamento(pacienteId, entrada.horario());

        return salvar(agendamento);
    }

    // Grava a reserva e converte a violação do índice de horário em conflito.
    private AgendamentoDto.Resposta salvar(Agendamento agendamento) {
        try {
            Agendamento salvo = repository.saveAndFlush(agendamento);
            return new AgendamentoDto.Resposta(
                    salvo.getId(),
                    salvo.getHorario(),
                    salvo.getStatus().name()
            );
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
}