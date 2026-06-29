package com.github.Gregorys2s.profissionais.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Cada item de {@code categorias} deve trazer **um e só um** entre
 * {@code id_profissao} (vínculo real) e {@code texto} (sugestão livre).
 */
@Documented
@Constraint(validatedBy = CategoriaItemValidator.class)
@Target(TYPE)
@Retention(RUNTIME)
public @interface CategoriaItemValida {
    String message() default "informe id_profissao OU texto (exatamente um)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
