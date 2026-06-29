package com.github.Gregorys2s.profissionais.validation;

import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO.CategoriaVinculo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * "Um e só um" entre id_profissao e texto — pura lógica, sem banco.
 */
class CategoriaItemValidatorTest {

    private final CategoriaItemValidator validator = new CategoriaItemValidator();

    private boolean valida(Integer idProfissao, String texto) {
        return validator.isValid(new CategoriaVinculo(idProfissao, texto, false), null);
    }

    @Test
    void vinculoRealComIdProfissaoEhValido() {
        assertTrue(valida(14, null));
    }

    @Test
    void sugestaoComTextoEhValida() {
        assertTrue(valida(null, "Aplicador de epóxi"));
    }

    @Test
    void idEtextoJuntosNaoPodem() {
        assertFalse(valida(14, "Aplicador de epóxi"));
    }

    @Test
    void nemIdNemTextoNaoSignificaNada() {
        assertFalse(valida(null, null));
    }

    @Test
    void textoEmBrancoContaComoAusente() {
        assertFalse(valida(null, "   "));
    }

    @Test
    void itemNuloDelegaParaOutrasConstraints() {
        assertTrue(validator.isValid(null, null));
    }
}
