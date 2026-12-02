package com.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "pacientes")
@Data
@ToString(onlyExplicitlyIncluded = true)
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 60)
    private String senhaHash;

    @Column(name = "nome_social", length = 120)
    private String nomeSocial;

    @Column(nullable = false, length = 11)
    private String cpf;

    @Column(name = "nome_mae", nullable = false, length = 120)
    private String nomeMae;

    @Column(nullable = false, length = 8)
    private String cep;

    @Column(name = "pais_nascimento", nullable = false, length = 100)
    private String paisNascimento;

    @Column(nullable = false, length = 30)
    private String sexo;

    // O JPA usa este construtor para carregar pacientes do banco.
    protected Paciente() {
    }
}