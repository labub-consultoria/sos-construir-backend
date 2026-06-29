package com.github.Gregorys2s.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A URL (ex.: {@code foto_url}, item de {@code portfolio}, {@code logo_url}) tem que
 * apontar para o nosso Storage — impede o cliente apontar imagem externa qualquer.
 * Confere o prefixo público derivado de {@code supabase.url + bucket}. {@code null}
 * ou em branco passa (campo opcional / {@code @NotBlank} cuida do resto). Sem
 * {@code supabase.url} configurada, a validação fica desligada.
 */
@Documented
@Constraint(validatedBy = UrlDeNossoStorageValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UrlDeNossoStorage {

    String message() default "URL deve ser do nosso Storage";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
