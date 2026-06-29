package com.github.Gregorys2s.armazenamento;

import org.springframework.http.HttpStatus;

/**
 * Falha tratável do fluxo de upload — carrega o status HTTP do contrato de erro.
 * Traduzida para {@code {"erro": "..."}} pelo {@link ArmazenamentoExceptionHandler}.
 */
public class UploadException extends RuntimeException {

    private final transient HttpStatus status;

    public UploadException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
