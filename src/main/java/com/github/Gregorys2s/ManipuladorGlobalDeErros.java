package com.github.Gregorys2s;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;

/**
 * Rede de segurança global: qualquer exceção <b>inesperada</b>
 * vira {@code 500 {"erro":"erro interno","requestId":...}} + um {@code ERROR} com stacktrace.
 *
 * <p><b>Estende {@link ResponseEntityExceptionHandler}</b> de propósito: assim as exceções
 * de framework do Spring MVC (400 JSON malformado, 404, 405, 415…) mantêm o status correto
 * pelos handlers herdados, e só o que <i>ninguém</i> trata cai no {@code Exception} abaixo.
 * Fica em {@code LOWEST_PRECEDENCE} para os advices de módulo (cadastro/upload) vencerem nos
 * tipos que eles tratam — ver {@code @Order(HIGHEST_PRECEDENCE)} lá.
 *
 * <p>Cross-cutting: mora no pacote raiz, não em módulo de domínio.
 */
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
class ManipuladorGlobalDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManipuladorGlobalDeErros.class);

    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, Object>> inesperado(Exception ex) {
        // Exceção como ÚLTIMO arg → stacktrace completo (nunca getMessage(), que o descarta).
        // method/path vêm do MDC (FiltroDeCorrelacao): o ERROR já diz em qual rota estourou.
        log.error("Erro inesperado em {} {}", MDC.get(FiltroDeCorrelacao.MDC_METHOD),
                MDC.get(FiltroDeCorrelacao.MDC_PATH), ex);

        String requestId = MDC.get(FiltroDeCorrelacao.MDC_REQUEST_ID);
        // Corpo genérico: NÃO vaza stacktrace nem mensagem interna (poderia conter dado).
        // O requestId (opaco, não-PII) fecha o elo: o usuário cola e a gente faz grep.
        Map<String, Object> corpo = Map.of(
                "erro", "erro interno",
                "requestId", requestId == null ? "" : requestId);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(corpo);
    }
}
