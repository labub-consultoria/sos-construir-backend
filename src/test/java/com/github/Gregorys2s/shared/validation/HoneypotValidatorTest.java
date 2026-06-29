package com.github.Gregorys2s.shared.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * O campo isca: vazio passa, preenchido reprova. Encoda o porquê — humano nunca
 * preenche, então preenchido é sinal de bot e a requisição tem que ser barrada.
 */
class HoneypotValidatorTest {

    private final HoneypotValidator validator = new HoneypotValidator();

    @Test
    void nuloOuEmBranco_passa() {
        assertThat(validator.isValid(null, null)).isTrue();
        assertThat(validator.isValid("", null)).isTrue();
        assertThat(validator.isValid("   ", null)).isTrue();
    }

    @Test
    void preenchido_reprova() {
        assertThat(validator.isValid("http://spam.com", null)).isFalse();
        assertThat(validator.isValid("qualquer coisa", null)).isFalse();
    }
}
