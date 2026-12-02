package com.trabalho.service;

import com.trabalho.model.Paciente;
import com.trabalho.repository.PacienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AutenticacaoPacienteService {

    private final PacienteRepository repository;
    private final PasswordEncoder passwordEncoder;

    // Prepara um hash para verificar a senha mesmo quando o e-mail não existe.
    public AutenticacaoPacienteService(
            PacienteRepository repository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Busca o paciente pelo e-mail antes de conferir a senha.
    public Long autenticar(String email, String senha) {
        if (email == null || email.isBlank()) {
            throw credenciaisInvalidas();
        }

        String emailNormalizado = email.strip().toLowerCase(Locale.ROOT);
        Paciente paciente = repository.findByEmail(emailNormalizado)
                .orElseThrow(this::credenciaisInvalidas);

        if (senha == null || senha.isBlank()
                || senha.getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(senha, paciente.getSenhaHash())) {
            throw credenciaisInvalidas();
        }

        return paciente.getId();
    }

    // Usa a mesma resposta para e-mail desconhecido e senha incorreta.
    private ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos."
        );
    }
}