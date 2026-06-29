package com.github.Gregorys2s.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Value;

/**
 * Deriva o prefixo público do Storage de {@code url + bucket} (mesmo padrão fixo
 * do {@code SupabaseProperties}; fronteiras impedem reusar o record de outro módulo).
 * Spring injeta os {@code @Value} no construtor (via SpringConstraintValidatorFactory).
 * Sem {@code url} configurada = prefixo vazio = validação desligada.
 */
class UrlDeNossoStorageValidator implements ConstraintValidator<UrlDeNossoStorage, String> {

    private final String prefixo;

    UrlDeNossoStorageValidator(
            @Value("${supabase.url:}") String url,
            @Value("${supabase.storage.bucket:midia}") String bucket) {
        this.prefixo = (url == null || url.isBlank())
                ? ""
                : url + "/storage/v1/object/public/" + bucket + "/";
    }

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        if (prefixo == null || prefixo.isBlank()) {
            return true;
        }
        if (valor == null || valor.isBlank()) {
            return true;
        }
        return valor.startsWith(prefixo);
    }
}
