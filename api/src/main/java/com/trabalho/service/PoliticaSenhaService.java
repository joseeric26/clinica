package com.trabalho.service;

import com.trabalho.dto.PacienteCadastroDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class PoliticaSenhaService {

    private static final Pattern PADRAO_PREVISIVEL = Pattern.compile(
            "(.)\\1{2,}|1234|4321|abcd|dcba|qwerty|qazwsx"
    );

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    // Aplica as regras adicionais antes de gerar o hash BCrypt.
    public void validar(PacienteCadastroDto.Entrada entrada, String emailNormalizado) {
        String senha = entrada.senha();
        String senhaMinuscula = senha.toLowerCase(Locale.ROOT);
        String usuarioEmail = emailNormalizado.substring(0, emailNormalizado.indexOf('@'));

        boolean contemDadoPessoal =
                senhaMinuscula.contains(emailNormalizado)
                        || (usuarioEmail.length() >= 5 && senhaMinuscula.contains(usuarioEmail))
                        || senha.replaceAll("[^0-9]", "").contains(entrada.cpf());

        if (contemDadoPessoal || PADRAO_PREVISIVEL.matcher(senhaMinuscula).find()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Escolha uma senha sem dados pessoais, repetições ou sequências previsíveis."
            );
        }

        if (constaEmVazamento(senha)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Essa senha já apareceu em vazamentos. Escolha outra."
            );
        }
    }

    // Envia só o prefixo do hash e compara o restante dentro da API da clínica.
    private boolean constaEmVazamento(String senha) {
        String hash = calcularHashDeConsulta(senha);
        String prefixo = hash.substring(0, 5);
        String sufixo = hash.substring(5);

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create("https://api.pwnedpasswords.com/range/" + prefixo))
                .timeout(Duration.ofSeconds(5))
                .header("User-Agent", "clinica-api")
                .header("Add-Padding", "true")
                .GET()
                .build();

        try {
            HttpResponse<String> resposta = cliente.send(
                    requisicao, HttpResponse.BodyHandlers.ofString()
            );

            if (resposta.statusCode() != 200 || resposta.body().isBlank()) {
                throw consultaIndisponivel();
            }

            return resposta.body().lines().anyMatch(linha -> {
                String[] partes = linha.strip().split(":", 2);
                return partes.length == 2
                        && sufixo.equalsIgnoreCase(partes[0])
                        && partes[1].matches("[0-9]*[1-9][0-9]*");
            });
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            throw consultaIndisponivel();
        } catch (IOException erro) {
            throw consultaIndisponivel();
        }
    }

    // Usa SHA-1 no formato exigido pela consulta pública de vazamentos.
    private String calcularHashDeConsulta(String senha) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-1")
                    .digest(senha.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withUpperCase().formatHex(hash);
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("SHA-1 indisponível na JVM.", erro);
        }
    }

    // Interrompe o cadastro se a checagem de vazamentos estiver indisponível.
    private ResponseStatusException consultaIndisponivel() {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "A verificação de senha está indisponível. Tente novamente mais tarde."
        );
    }
}