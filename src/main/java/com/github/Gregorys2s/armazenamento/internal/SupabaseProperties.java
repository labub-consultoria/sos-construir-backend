package com.github.Gregorys2s.armazenamento.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Config do Supabase Storage (prefixo {@code supabase}). A {@code secretKey}
 * (sb_secret_) bypassa RLS — só existe no servidor, nunca no front.
 */
@ConfigurationProperties("supabase")
record SupabaseProperties(String url, Storage storage) {

    record Storage(String secretKey, String bucket) {
    }

    /**
     * URL pública derivada de {@code url + bucket} (padrão fixo do Storage público).
     * Vazia quando o Storage não está configurado (sem {@code url}) → o
     * {@code @UrlDeNossoStorage} fica desligado.
     */
    String publicBase() {
        return (url == null || url.isBlank())
                ? ""
                : url + "/storage/v1/object/public/" + storage.bucket() + "/";
    }
}
