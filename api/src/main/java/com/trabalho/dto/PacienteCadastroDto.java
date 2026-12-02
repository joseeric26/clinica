package com.trabalho.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class PacienteCadastroDto {

    private PacienteCadastroDto() {
    }

    // Recebe e valida os campos enviados no cadastro.
    public record Entrada(
            @NotBlank @Size(max = 120) String nome,
            @Size(max = 120) String nomeSocial,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 15, max = 72) String senha,
            @NotBlank @Pattern(regexp = "[0-9]{11}") String cpf,
            @NotBlank @Size(max = 120) String nomeMae,
            @NotBlank @Pattern(regexp = "[0-9]{8}") String cep,
            @NotBlank @Size(max = 100) String paisNascimento,
            @NotBlank @Size(max = 30) String sexo
    ) {
        // Evita expor os valores preenchidos ao imprimir o objeto.
        @Override
        public String toString() {
            return "PacienteCadastroDto.Entrada";
        }
    }

    // Confirma o cadastro devolvendo apenas o ID criado.
    public record Resposta(Long id) {
    }
}