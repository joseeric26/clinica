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

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    // Valida o horário recebido e pede ao serviço para criar a reserva.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoDto.Resposta agendar(
            @Valid @RequestBody AgendamentoDto.Agendar entrada
    ) {
        return service.agendar(entrada);
    }
}