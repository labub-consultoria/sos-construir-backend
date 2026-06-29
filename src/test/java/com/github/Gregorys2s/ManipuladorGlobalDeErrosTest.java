package com.github.Gregorys2s;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Rede de segurança global: 500 com requestId no corpo e ERROR com stacktrace no log.
 */
@ExtendWith(OutputCaptureExtension.class)
class ManipuladorGlobalDeErrosTest {

    private final ManipuladorGlobalDeErros handler = new ManipuladorGlobalDeErros();

    @AfterEach
    void limpar() {
        MDC.clear();
    }

    @Test
    void inesperado_retorna500ComRequestIdNoCorpo_semVazarDetalhe() {
        MDC.put("requestId", "req-123");
        MDC.put("method", "POST");
        MDC.put("path", "/profissionais");

        ResponseEntity<Map<String, Object>> resp =
                handler.inesperado(new RuntimeException("detalhe interno secreto"));

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(resp.getBody()).containsEntry("erro", "erro interno");
        // O elo de correlação: o id volta no CORPO (não só no header) → "deu erro" vira grep.
        assertThat(resp.getBody()).containsEntry("requestId", "req-123");
        // O corpo NÃO vaza a mensagem interna (poderia conter dado).
        assertThat(resp.getBody().toString()).doesNotContain("detalhe interno secreto");
    }

    @Test
    void inesperado_logaErrorComStacktrace(CapturedOutput saida) {
        MDC.put("requestId", "req-xyz");

        handler.inesperado(new IllegalStateException("boom"));

        assertThat(saida).contains("ERROR").contains("Erro inesperado");
        // Stacktrace presente prova que a exceção foi passada como ARG (não getMessage(),
        // que descartaria o trace e mataria a diagnose).
        assertThat(saida).contains("at com.github.Gregorys2s");
    }
}
