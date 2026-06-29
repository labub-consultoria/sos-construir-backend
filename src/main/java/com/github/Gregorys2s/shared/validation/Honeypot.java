package com.github.Gregorys2s.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Campo isca contra bots: tem que vir nulo ou em branco. O front renderiza o campo
 * escondido e nunca o preenche, então só um robô que varre e preenche todos os campos
 * o submete preenchido — e aí a requisição é recusada. A mensagem é genérica de
 * propósito (não revela que é uma isca).
 */
@Documented
@Constraint(validatedBy = HoneypotValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Honeypot {

    String message() default "campo inválido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
