package com.github.Gregorys2s.armazenamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.Map;

/**
 * Traduz os erros do upload para o contrato {@code {"erro": "mensagem"}},
 * espelhando o padrão do módulo {@code profissionais} (cada módulo traduz os seus).
 */
// HIGHEST_PRECEDENCE: vence o ManipuladorGlobalDeErros (LOWEST) nos tipos que este trata.
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class ArmazenamentoExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ArmazenamentoExceptionHandler.class);

    @ExceptionHandler(UploadException.class)
    ResponseEntity<Map<String, Object>> upload(UploadException ex) {
        // 5xx (ex.: 502 do Supabase) = falha de servidor → ERROR; 4xx = erro do cliente → DEBUG.
        // O 502 do SupabaseStorage já loga a causa do upstream; aqui não duplicamos stacktrace.
        if (ex.status().is5xxServerError()) {
            log.error("Falha no upload ({}): {}", ex.status().value(), ex.getMessage());
        } else {
            log.debug("Upload recusado ({}): {}", ex.status().value(), ex.getMessage());
        }
        return ResponseEntity.status(ex.status()).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    Map<String, Object> grande(MaxUploadSizeExceededException ex) {
        return Map.of("erro", "arquivo excede o limite de 5 MB");
    }

    // @RequestParam ausente (arquivo/tipo não enviados no multipart).
    @ExceptionHandler({MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, Object> faltando(Exception ex) {
        return Map.of("erro", "arquivo e tipo são obrigatórios");
    }
}
