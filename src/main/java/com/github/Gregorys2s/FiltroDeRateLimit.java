package com.github.Gregorys2s;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

/**
 * Rate-limit por IP nos endpoints públicos anônimos ({@code POST /profissionais} e
 * {@code POST /upload}). Um token bucket por chave IP+endpoint, num cache Caffeine com teto
 * de tamanho e TTL (sem teto, chaves únicas forjadas estouram a memória). Estourou o limite
 * → {@code 429} + {@code Retry-After}. Roda depois do {@link FiltroDeCorrelacao} para reusar
 * o {@code requestId} do MDC no corpo do erro.
 *
 * <p>Cross-cutting: mora no pacote raiz, não em módulo de domínio.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
final class FiltroDeRateLimit extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(FiltroDeRateLimit.class);

    private static final String PROFISSIONAIS = "/profissionais";
    private static final String UPLOAD = "/upload";

    private final AntiAbusoProperties props;
    private final Cache<String, CofreDeTokens> cofres;

    FiltroDeRateLimit(AntiAbusoProperties props) {
        this.props = props;
        this.cofres = Caffeine.newBuilder()
                .maximumSize(props.rateLimit().cacheMaximo())
                .expireAfterAccess(maiorJanela(props))
                .build();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !props.enabled() || pathAlvo(request) == null
                || !"POST".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        AntiAbusoProperties.RateLimit.Limite limite = limiteDe(request);
        String ip = ExtratorDeIp.chave(request, props.confiaNoProxy());
        String chave = request.getRequestURI() + "|" + ip;

        CofreDeTokens cofre = cofres.get(chave,
                k -> new CofreDeTokens(limite.capacidade(), limite.janela()));
        if (cofre.tentarConsumir()) {
            chain.doFilter(request, response);
            return;
        }
        recusar(response, cofre.segundosParaProximo());
    }

    private void recusar(HttpServletResponse response, long retryAfter) throws IOException {
        // method/path vêm do MDC (FiltroDeCorrelacao). Sem IP/PII no log (LGPD).
        log.warn("Rate-limit atingido em {} {}",
                MDC.get(FiltroDeCorrelacao.MDC_METHOD), MDC.get(FiltroDeCorrelacao.MDC_PATH));
        String requestId = MDC.get(FiltroDeCorrelacao.MDC_REQUEST_ID);
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"erro\":\"muitas requisições\",\"requestId\":\""
                + (requestId == null ? "" : requestId) + "\"}");
    }

    private AntiAbusoProperties.RateLimit.Limite limiteDe(HttpServletRequest request) {
        return UPLOAD.equals(pathAlvo(request))
                ? props.rateLimit().upload()
                : props.rateLimit().profissionais();
    }

    private static String pathAlvo(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (PROFISSIONAIS.equals(path)) {
            return PROFISSIONAIS;
        }
        if (UPLOAD.equals(path)) {
            return UPLOAD;
        }
        return null;
    }

    private static Duration maiorJanela(AntiAbusoProperties props) {
        Duration a = props.rateLimit().profissionais().janela();
        Duration b = props.rateLimit().upload().janela();
        return a.compareTo(b) >= 0 ? a : b;
    }
}
