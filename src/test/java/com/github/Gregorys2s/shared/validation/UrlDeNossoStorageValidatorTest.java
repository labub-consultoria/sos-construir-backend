package com.github.Gregorys2s.shared.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Domínio do Storage no consumidor: só aceita URL do nosso prefixo;
 * sem prefixo configurado, a validação fica desligada.
 */
class UrlDeNossoStorageValidatorTest {

    private static final String BASE = "https://proj.supabase.co/storage/v1/object/public/midia/";

    // prefixo derivado de url + bucket = BASE
    private final UrlDeNossoStorageValidator validator =
            new UrlDeNossoStorageValidator("https://proj.supabase.co", "midia");

    @Test
    void urlDoNossoStorage_valida() {
        assertThat(validator.isValid(BASE + "perfil/a.webp", null)).isTrue();
    }

    @Test
    void urlExterna_invalida() {
        assertThat(validator.isValid("https://evil.com/a.webp", null)).isFalse();
    }

    @Test
    void nulaOuEmBranco_valida() {
        assertThat(validator.isValid(null, null)).isTrue();
        assertThat(validator.isValid("   ", null)).isTrue();
    }

    @Test
    void semUrlConfigurada_validacaoDesligada() {
        UrlDeNossoStorageValidator desligado = new UrlDeNossoStorageValidator("", "midia");
        assertThat(desligado.isValid("https://qualquer-coisa.com/x", null)).isTrue();
    }
}
