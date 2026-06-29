package com.github.Gregorys2s.profissionais;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Curso auto-declarado (passo "sobre o trabalho"). Anos com 4 dígitos;
 * {@code conclusao} ausente = em andamento.
 */
public record CursoDTO(
        @NotBlank String nome,
        String instituicao,
        @Min(1950) @Max(2100) Integer inicio,
        @Min(1950) @Max(2100) Integer conclusao
) {
}
