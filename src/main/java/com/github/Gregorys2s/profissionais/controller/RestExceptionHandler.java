package com.github.Gregorys2s.profissionais.controller;

import com.github.Gregorys2s.profissionais.service.CampoInvalidoException;
import com.github.Gregorys2s.profissionais.service.ConflitoCadastroException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduz erros do cadastro para o contrato do front:
 * <ul>
 *   <li>{@code 422} (validação) — {@code {"erros": {"campo": "mensagem"}}}, para mapear inline.</li>
 *   <li>{@code 409} (duplicidade) — {@code {"erro": "cpf|email já cadastrado"}}.</li>
 * </ul>
 */
// HIGHEST_PRECEDENCE: vence o ManipuladorGlobalDeErros (LOWEST) nos tipos que este trata
// (ex.: MethodArgumentNotValidException), preservando o contrato 422 {"erros":{campo}}.
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class RestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    Map<String, Object> validacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> erros.putIfAbsent(e.getField(), e.getDefaultMessage()));
        // Constraints de classe (ex.: categoria "um-ou-outro", "uma principal")
        // chegam como erros globais, sem campo associado.
        ex.getBindingResult().getGlobalErrors()
                .forEach(e -> erros.putIfAbsent(e.getObjectName(), e.getDefaultMessage()));
        return Map.of("erros", erros);
    }

    @ExceptionHandler(CampoInvalidoException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    Map<String, Object> campoInvalido(CampoInvalidoException ex) {
        return Map.of("erros", Map.of(ex.getCampo(), ex.getMessage()));
    }

    @ExceptionHandler(ConflitoCadastroException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, Object> conflito(ConflitoCadastroException ex) {
        // getMessage() = nome do campo ("cpf"/"email"), não o valor → sem PII.
        log.warn("Cadastro duplicado: {}", ex.getMessage());
        return Map.of("erro", ex.getMessage());
    }

    // Rede de segurança: corrida que escapa do pré-check cai na constraint UNIQUE do banco.
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, Object> integridade(DataIntegrityViolationException ex) {
        // Loga só a CONSTRAINT/classe — nunca a mensagem da causa: no Postgres ela traz o
        // valor duplicado ("Key (cpf)=(...)"), que é PII. Se a violação NÃO for
        // de unicidade (FK, NOT NULL), este WARN é a única pista de que veio um 409 errado.
        log.warn("Violação de integridade ({})", nomeDaConstraint(ex));
        return Map.of("erro", "registro duplicado");
    }

    private static String nomeDaConstraint(DataIntegrityViolationException ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof org.hibernate.exception.ConstraintViolationException cve
                    && cve.getConstraintName() != null) {
                return cve.getConstraintName();
            }
        }
        return ex.getMostSpecificCause().getClass().getSimpleName();
    }
}
