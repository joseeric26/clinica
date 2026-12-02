package com.trabalho.repository;

import com.trabalho.model.PacienteModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

// Usuario é a entidade que o repositório salva. Long é o tipo do seu ID.
public interface UsuarioRepository extends JpaRepository<PacienteModel, Long> {

    // Abre uma transação para executar a gravação.
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO paciente (nome, email)
            VALUES (:nome, :email)
            ON CONFLICT ON CONSTRAINT uk_paciente_email DO NOTHING
            """, nativeQuery = true)
    int inserirUsuario(@Param("nome") String nome, @Param("email") String email);

    // Grava o usuário com o hash da senha em uma transação.
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO paciente (nome, email, senha_hash)
            VALUES (:nome, :email, :senhaHash)
            ON CONFLICT ON CONSTRAINT uk_paciente_email DO NOTHING
            """, nativeQuery = true)
    int registrarUsuario(
            @Param("nome") String nome,
            @Param("email") String email,
            @Param("senhaHash") String senhaHash
    );

    // Busca uma página de usuários aplicando os filtros de nome, e-mail e ID.
    Page<PacienteModel> findByNomeContainingIgnoreCaseAndEmailContainingIgnoreCaseAndIdBetween(
            String nome,
            String email,
            Long minId,
            Long maxId,
            Pageable paginacao
    );

    // Busca o usuário pelo e-mail informado no login.
    Optional<PacienteModel> findByEmail(String email);
}