package com.trabalho.erro;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    // Informa quais campos falharam na validação sem devolver os valores digitados.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException erro) {
        Map<String, String> campos = new LinkedHashMap<>();

        erro.getBindingResult().getFieldErrors().forEach(campo ->
                campos.putIfAbsent(campo.getField(), campo.getDefaultMessage())
        );

        ProblemDetail resposta = ProblemDetail.forStatusAndDetail(
                erro.getStatusCode(), "Confira os campos informados."
        );
        resposta.setProperty("campos", campos);

        return resposta;
    }

    // Preserva o status e a mensagem dos erros definidos no serviço.
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail tratarErroDoServico(ResponseStatusException erro) {
        return erro.getBody();
    }
}