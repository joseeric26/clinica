package com.trabalho.controller;

import com.trabalho.dto.AgendamentoDto;
import com.trabalho.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.trabalho.service.DisponibilidadeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;
    private final DisponibilidadeService disponibilidade;

    public AgendamentoController(
            AgendamentoService service,
            DisponibilidadeService disponibilidade) {
        this.service = service;
        this.disponibilidade = disponibilidade;
    }

    // Valida o horário recebido e pede ao serviço para criar a reserva.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoDto.Resposta agendar(@Valid @RequestBody AgendamentoDto.Agendar entrada) {
        return service.agendar(entrada);
    }
    // Mostra os horários livres dos sete dias da semana solicitada.
    @GetMapping("/disponibilidade/{semana}")
    public List<DisponibilidadeService.DiaDisponivel> listarDisponibilidade(@PathVariable("semana") int semana) {
        return disponibilidade.listarSemana(semana);
    }
    // Recebe o novo horário e pede ao serviço para atualizar a reserva do paciente.
    @PostMapping("/reagendar")
    public AgendamentoDto.Resposta reagendar(@Valid @RequestBody AgendamentoDto.Reagendar entrada) {
        return service.reagendar(entrada);
    }

    // Recebe o ID da reserva e as credenciais de quem pede o cancelamento.
    @PostMapping("/cancelar")
    public AgendamentoDto.Resposta cancelar(
            @Valid @RequestBody AgendamentoDto.Cancelar entrada) {
        return service.cancelar(entrada);
    }
    // Devolve as reservas do paciente e impede o armazenamento em cache HTTP.
    @PostMapping("/meus")
    public ResponseEntity<List<AgendamentoDto.Resposta>> listarMeus(
            @RequestBody AgendamentoDto.Consultar entrada
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(service.listarMeus(entrada));
    }
}