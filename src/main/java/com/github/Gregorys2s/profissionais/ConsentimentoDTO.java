package com.github.Gregorys2s.profissionais;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

/**
 * Aceite LGPD dos Termos de Uso / Política de Privacidade. {@code aceite} precisa
 * ser {@code true} (sem aceite não cadastra); {@code data} e {@code versao} são
 * persistidos para auditoria.
 */
public record ConsentimentoDTO(
        @AssertTrue(message = "é necessário aceitar os termos de uso") boolean aceite,
        @NotNull OffsetDateTime data,
        @NotNull @Size(max = 10) String versao
) {
}
