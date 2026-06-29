package com.github.Gregorys2s.profissionais.validation;

import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO.CategoriaVinculo;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class UmaPrincipalValidator implements ConstraintValidator<UmaPrincipal, List<CategoriaVinculo>> {

    @Override
    public boolean isValid(List<CategoriaVinculo> categorias, ConstraintValidatorContext context) {
        if (categorias == null || categorias.isEmpty()) {
            return true; // emptiness é responsabilidade do @NotEmpty
        }
        long principais = categorias.stream()
                .filter(c -> c != null && c.principal())
                .count();
        return principais == 1;
    }
}
