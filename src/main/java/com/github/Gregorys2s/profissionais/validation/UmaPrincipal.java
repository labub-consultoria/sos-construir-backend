package com.github.Gregorys2s.profissionais.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * A lista de categorias deve ter **exatamente uma** marcada como principal.
 * Lista vazia/nula é considerada válida aqui (cabe ao {@code @NotEmpty}).
 */
@Documented
@Constraint(validatedBy = UmaPrincipalValidator.class)
@Target({FIELD, RECORD_COMPONENT})
@Retention(RUNTIME)
public @interface UmaPrincipal {
    String message() default "deve haver exatamente uma categoria principal";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
