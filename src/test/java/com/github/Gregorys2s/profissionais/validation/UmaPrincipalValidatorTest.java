package com.github.Gregorys2s.profissionais.validation;

import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO.CategoriaVinculo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * "Exatamente uma categoria principal" — pura lógica, sem banco.
 */
class UmaPrincipalValidatorTest {

    private final UmaPrincipalValidator validator = new UmaPrincipalValidator();

    private static CategoriaVinculo categoria(boolean principal) {
        return new CategoriaVinculo(1, null, principal);
    }

    @Test
    void exatamenteUmaPrincipalEhValido() {
        assertTrue(validator.isValid(List.of(categoria(true), categoria(false)), null));
    }

    @Test
    void nenhumaPrincipalEhInvalido() {
        assertFalse(validator.isValid(List.of(categoria(false), categoria(false)), null));
    }

    @Test
    void duasPrincipaisEhInvalido() {
        assertFalse(validator.isValid(List.of(categoria(true), categoria(true)), null));
    }

    @Test
    void listaVaziaOuNulaDelegaParaNotEmpty() {
        assertTrue(validator.isValid(List.of(), null));
        assertTrue(validator.isValid(null, null));
    }
}
