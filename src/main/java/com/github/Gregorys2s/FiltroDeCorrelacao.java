package com.github.Gregorys2s;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Correlação por requisição. Põe {@code requestId} (+ método/path)
 * no MDC — assim toda linha de log da requisição carrega o id — e o devolve no header
 * {@code X-Request-Id}. O {@code MDC.clear()} no {@code finally} é obrigatório: a thread é
 * reusada pelo pool e o id vazaria para a próxima requisição.
 *
 * <p>Cross-cutting (não é bounded context): mora no pacote raiz, não em módulo de domínio.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
final class FiltroDeCorrelacao extends OncePerRequestFilter {

    static final String HEADER = "X-Request-Id";
    static final String MDC_REQUEST_ID = "requestId";
    static final String MDC_METHOD = "method";
    static final String MDC_PATH = "path";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String requestId = idDaRequisicao(request);
        MDC.put(MDC_REQUEST_ID, requestId);
        MDC.put(MDC_METHOD, request.getMethod());
        MDC.put(MDC_PATH, request.getRequestURI());
        response.setHeader(HEADER, requestId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    // Reusa o id do cliente se vier — mas sanitizado: o header é entrada não-confiável e
    // vai parar no log (anti log-injection). Senão, gera um UUID curto.
    private static String idDaRequisicao(HttpServletRequest request) {
        String fornecido = request.getHeader(HEADER);
        if (fornecido == null || fornecido.isBlank()) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
        String limpo = fornecido.replaceAll("[^A-Za-z0-9_-]", "");
        if (limpo.isBlank()) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
        return limpo.length() > 36 ? limpo.substring(0, 36) : limpo;
    }
}
