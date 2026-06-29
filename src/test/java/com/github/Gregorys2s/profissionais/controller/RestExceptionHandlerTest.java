package com.github.Gregorys2s.profissionais.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Erro de integridade engolido: tem que ser diagnosticável SEM vazar PII.
 */
@ExtendWith(OutputCaptureExtension.class)
class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void integridade_logaWarnComCausa_semVazarOValorDuplicado(CapturedOutput saida) {
        // Imita o Postgres: a mensagem da causa carrega o VALOR duplicado (= PII).
        SQLException causaComPii = new SQLException(
                "duplicate key value violates unique constraint; Key (cpf)=(12345678900) already exists");
        DataIntegrityViolationException ex =
                new DataIntegrityViolationException("violação de integridade", causaComPii);

        Map<String, Object> corpo = handler.integridade(ex);

        assertThat(corpo).containsEntry("erro", "registro duplicado");
        assertThat(saida).contains("WARN").contains("Violação de integridade");
        // A regra dura: logar a constraint/classe, NUNCA o valor — o CPF da causa
        // não pode aparecer no log. Este teste quebra se alguém logar getMessage() da causa.
        assertThat(saida).doesNotContain("12345678900");
    }
}
