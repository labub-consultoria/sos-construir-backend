package com.github.Gregorys2s;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS para a topologia {@code browser → Spring direto}: como não há BFF na frente, o
 * browser fala direto com a API e sofre preflight. Allowlist fechada (a origem do front,
 * por ambiente) — nunca {@code *}. Sem credenciais: os endpoints são anônimos.
 *
 * <p>Também habilita o binding de {@link AntiAbusoProperties}. Cross-cutting: pacote raiz.
 */
@Configuration
@EnableConfigurationProperties(AntiAbusoProperties.class)
class ConfiguracaoWeb implements WebMvcConfigurer {

    private final AntiAbusoProperties props;

    ConfiguracaoWeb(AntiAbusoProperties props) {
        this.props = props;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(props.cors().origins().toArray(String[]::new))
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("Content-Type", "X-Request-Id")
                .allowCredentials(false);
    }
}
