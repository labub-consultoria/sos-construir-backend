package com.github.Gregorys2s;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Rate-limit por IP. Cada teste encoda o porquê: o limite tem que fechar, isolar por IP e
 * por endpoint, e não ser contornável trocando o IP forjado no header.
 */
class FiltroDeRateLimitTest {

    @AfterEach
    void limparMdc() {
        MDC.clear();
    }

    // capacidade pequena p/ testes rápidos e determinísticos; confiaNoProxy conforme o caso.
    private FiltroDeRateLimit filtro(long capacidade, boolean confiaNoProxy) {
        var limite = new AntiAbusoProperties.RateLimit.Limite(capacidade, Duration.ofMinutes(10));
        var props = new AntiAbusoProperties(
                true, confiaNoProxy,
                new AntiAbusoProperties.Cors(List.of()),
                new AntiAbusoProperties.RateLimit(1000, limite, limite));
        return new FiltroDeRateLimit(props);
    }

    private MockHttpServletRequest post(String path, String remoteAddr) {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", path);
        req.setRemoteAddr(remoteAddr);
        return req;
    }

    private MockHttpServletResponse passar(FiltroDeRateLimit filtro, HttpServletRequest req) throws Exception {
        MockHttpServletResponse resp = new MockHttpServletResponse();
        filtro.doFilter(req, resp, new ChainQueConta());
        return resp;
    }

    @Test
    void aRequisicaoAlemDoLimite_recebe429ComRetryAfter() throws Exception {
        FiltroDeRateLimit filtro = filtro(2, false);

        assertThat(passar(filtro, post("/profissionais", "5.5.5.5")).getStatus()).isEqualTo(200);
        assertThat(passar(filtro, post("/profissionais", "5.5.5.5")).getStatus()).isEqualTo(200);
        MockHttpServletResponse terceira = passar(filtro, post("/profissionais", "5.5.5.5"));

        assertThat(terceira.getStatus()).isEqualTo(429);
        assertThat(terceira.getHeader("Retry-After")).isNotBlank();
        assertThat(terceira.getContentAsString()).contains("muitas requisições");
    }

    @Test
    void ipsDiferentes_naoCompartilhamOLimite() throws Exception {
        FiltroDeRateLimit filtro = filtro(1, false);

        assertThat(passar(filtro, post("/profissionais", "1.1.1.1")).getStatus()).isEqualTo(200);
        // outro IP tem o próprio bucket — 1 abusador não trava todo mundo
        assertThat(passar(filtro, post("/profissionais", "2.2.2.2")).getStatus()).isEqualTo(200);
        // mas o primeiro IP já estourou
        assertThat(passar(filtro, post("/profissionais", "1.1.1.1")).getStatus()).isEqualTo(429);
    }

    @Test
    void corpoDo429_trazORequestIdDoMdc() throws Exception {
        FiltroDeRateLimit filtro = filtro(1, false);
        MDC.put(FiltroDeCorrelacao.MDC_REQUEST_ID, "rid-123");

        passar(filtro, post("/profissionais", "5.5.5.5"));
        MockHttpServletResponse bloqueada = passar(filtro, post("/profissionais", "5.5.5.5"));

        assertThat(bloqueada.getContentAsString()).contains("rid-123");
    }

    @Test
    void endpointsTemBucketsSeparados() throws Exception {
        FiltroDeRateLimit filtro = filtro(1, false);

        passar(filtro, post("/upload", "5.5.5.5"));
        // estourar /upload não bloqueia /profissionais (mesmo IP)
        assertThat(passar(filtro, post("/upload", "5.5.5.5")).getStatus()).isEqualTo(429);
        assertThat(passar(filtro, post("/profissionais", "5.5.5.5")).getStatus()).isEqualTo(200);
    }

    @Test
    void xffForjadoNoLeftmost_naoFuraOLimite() throws Exception {
        FiltroDeRateLimit filtro = filtro(1, true);

        MockHttpServletRequest primeira = post("/profissionais", "10.0.0.1");
        primeira.addHeader("X-Forwarded-For", "1.1.1.1, 9.9.9.9");
        MockHttpServletRequest segunda = post("/profissionais", "10.0.0.1");
        segunda.addHeader("X-Forwarded-For", "2.2.2.2, 9.9.9.9");   // leftmost diferente, mesmo IP real

        assertThat(passar(filtro, primeira).getStatus()).isEqualTo(200);
        assertThat(passar(filtro, segunda).getStatus()).isEqualTo(429);   // não furou
    }

    @Test
    void ipv6DoMesmo64_naoFuraOLimite() throws Exception {
        FiltroDeRateLimit filtro = filtro(1, true);

        MockHttpServletRequest primeira = post("/profissionais", "10.0.0.1");
        primeira.addHeader("X-Forwarded-For", "2001:db8::1");
        MockHttpServletRequest segunda = post("/profissionais", "10.0.0.1");
        segunda.addHeader("X-Forwarded-For", "2001:db8::2");   // mesmo /64

        assertThat(passar(filtro, primeira).getStatus()).isEqualTo(200);
        assertThat(passar(filtro, segunda).getStatus()).isEqualTo(429);
    }

    /** Conta se a chain foi chamada (passou) — útil pra distinguir passagem de bloqueio. */
    private static final class ChainQueConta implements FilterChain {
        @Override
        public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse resp) {
            // no-op: a passagem é evidenciada pelo status 200 (default) na resposta
        }
    }
}
