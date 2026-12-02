package com.trabalho.service;

import com.trabalho.dto.PacienteCadastroDto;
import com.trabalho.model.Paciente;
import com.trabalho.repository.PacienteRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class PacienteService {

    private final PacienteRepository repository;
    private final PasswordEncoder passwordEncoder;

    // O Spring injeta o repositório e o BCrypt configurado em SenhaConfig.
    public PacienteService(
            PacienteRepository repository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Converte os dados recebidos em um paciente e salva apenas o hash da senha.
    public PacienteCadastroDto.Resposta cadastrar(PacienteCadastroDto.Entrada entrada) {
        if (entrada.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A senha deve ter até 72 bytes."
            );
        }

        String email = entrada.email().strip().toLowerCase(Locale.ROOT);
        if (email.length() > 254) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O e-mail deve ter até 254 caracteres."
            );
        }

        Paciente paciente = new Paciente();
        paciente.setNome(entrada.nome());
        paciente.setNomeSocial(entrada.nomeSocial());
        paciente.setEmail(email);
        paciente.setSenhaHash(passwordEncoder.encode(entrada.senha()));
        paciente.setCpf(entrada.cpf());
        paciente.setNomeMae(entrada.nomeMae());
        paciente.setCep(entrada.cep());
        paciente.setPaisNascimento(entrada.paisNascimento());
        paciente.setSexo(entrada.sexo());

        try {
            Paciente salvo = repository.saveAndFlush(paciente);
            return new PacienteCadastroDto.Resposta(salvo.getId());
        } catch (DataIntegrityViolationException erro) {
            // A restrição do banco também protege contra cadastros simultâneos.
            if (erro.getCause() instanceof ConstraintViolationException violacao
                    && "uk_pacientes_email".equalsIgnoreCase(violacao.getConstraintName())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "E-mail já cadastrado."
                );
            }

            throw erro;
        }
    }
}