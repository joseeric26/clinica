package com.trabalho.controller;

import com.trabalho.dto.PacienteCadastroDto;
import com.trabalho.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    // O Spring injeta o serviço responsável pelo cadastro.
    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    // Valida os dados recebidos e devolve o ID do paciente criado.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteCadastroDto.Resposta cadastrar(
            @Valid @RequestBody PacienteCadastroDto.Entrada entrada
    ) {
        return pacienteService.cadastrar(entrada);
    }
}