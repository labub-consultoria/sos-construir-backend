package com.github.Gregorys2s;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Falha o build se algum módulo violar as fronteiras
 * (ex.: importar um sub-pacote encapsulado de outro módulo).
 */
class ModularidadeTest {

    static final ApplicationModules modules =
            ApplicationModules.of(SosConstrutoraApplication.class);

    @Test
    void respeitaFronteirasDeModulo() {
        modules.verify();
    }

    @Test
    void geraDocumentacaoDosModulos() {
        new Documenter(modules).writeDocumentation();
    }
}
