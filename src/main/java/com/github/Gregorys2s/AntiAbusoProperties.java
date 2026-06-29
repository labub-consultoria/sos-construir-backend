package com.github.Gregorys2s;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;

/**
 * Config do anti-abuso (prefixo {@code anti-abuso}). {@code enabled} desliga o rate-limit
 * (dev/teste); {@code confiaNoProxy} liga a leitura do IP via X-Forwarded-For (ligado em
 * prod, atrás do proxy da plataforma; desligado local, onde o header é spoofável). O
 * honeypot não depende disto — é validação de campo, sempre ativa.
 */
@ConfigurationProperties("anti-abuso")
record AntiAbusoProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("true") boolean confiaNoProxy,
        @DefaultValue Cors cors,
        @DefaultValue RateLimit rateLimit
) {

    record Cors(@DefaultValue List<String> origins) {
    }

    record RateLimit(
            @DefaultValue("100000") long cacheMaximo,
            @DefaultValue Limite profissionais,
            @DefaultValue Limite upload
    ) {
        record Limite(
                @DefaultValue("5") long capacidade,
                @DefaultValue("1h") Duration janela
        ) {
        }
    }
}
