package com.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;


// Diz ao JPA que esta classe representa dados armazenados no banco.
@Data
@Entity
@Table(
        name = "paciente",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_pacientes_email",
                columnNames = "email"
        )
)
public class PacienteModel {

    // Identifica cada usuário. O banco gera o ID ao inserir o registro.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // As colunas sexo, nome da mãe, país de nascimento, CPF, nome e email são obrigatórias no banco.
    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String CPF;

    @Column(nullable = false)
    private String CEP;

    @Column(nullable = false)
    private String paísNascimento;

    @Column(nullable = false)
    private String nomeMae;

    @Column(nullable = false)
    private String sexo;

    // As coluna nome social não é obrigatórias no banco.
    @Column(nullable = true)
    private String nomeSocial;

    // Guarda o hash da senha. Os cadastros antigos podem ter este campo nulo.
    @JsonIgnore
    @Column(name = "senha_hash")
    private String senhaHash;

    // Usa cliente como perfil inicial, assim como a tabela no PostgreSQL.
    @Column(name = "perfil", nullable = false)
    private String perfil = "paciente";

    // O JPA usa este construtor para carregar usuários do banco.
    protected PacienteModel() {    }

    // A API usa este construtor para preparar um novo cadastro.
    public PacienteModel(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }
}