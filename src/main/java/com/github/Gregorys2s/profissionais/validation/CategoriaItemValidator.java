package com.github.Gregorys2s.profissionais.validation;

import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO.CategoriaVinculo;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CategoriaItemValidator implements ConstraintValidator<CategoriaItemValida, CategoriaVinculo> {

    @Override
    public boolean isValid(CategoriaVinculo categoria, ConstraintValidatorContext context) {
        if (categoria == null) {
            return true;
        }
        boolean temProfissao = categoria.idProfissao() != null;
        boolean temTexto = categoria.texto() != null && !categoria.texto().isBlank();
        // XOR: exatamente um dos dois.
        return temProfissao ^ temTexto;
    }
}
