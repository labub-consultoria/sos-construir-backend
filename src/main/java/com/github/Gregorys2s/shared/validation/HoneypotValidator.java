package com.github.Gregorys2s.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Passa só quando o campo isca está vazio (nulo ou em branco). Preenchido = abuso.
 */
class HoneypotValidator implements ConstraintValidator<Honeypot, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        return valor == null || valor.isBlank();
    }
}
