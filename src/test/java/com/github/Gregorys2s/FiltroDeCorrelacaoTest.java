package com.github.Gregorys2s;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Correlação por requisição. Cada teste encoda o porquê do comportamento.
 */
class FiltroDeCorrelacaoTest {

    private final FiltroDeCorrelacao filtro = new FiltroDeCorrelacao();

    @AfterEach
    void limparMdc() {
        MDC.clear();
    }

    @Test
    void semHeader_geraRequestIdNaResposta() throws Exception {
        MockHttpServletResponse resp = new MockHttpServletResponse();

        filtro.doFilter(new MockHttpServletRequest("POST", "/profissionais"), resp,
                captura(new String[1]));

        // Todo request é rastreável, mesmo sem o front mandar id.
        assertThat(resp.getHeader("X-Request-Id")).isNotBlank();
    }

    @Test
    void comHeader_reusaIdNoMdcDuranteAChainEdevolveNaResposta() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/profissionais");
        req.addHeader("X-Request-Id", "abc123");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        String[] idVistoNoLog = new String[1];

        filtro.doFilter(req, resp, captura(idVistoNoLog));

        // O id do front aparece no MDC (logo, em toda linha de log) e volta pro front:
        // é assim que o fluxo upload→cadastro se correlaciona ponta a ponta.
        assertThat(idVistoNoLog[0]).isEqualTo("abc123");
        assertThat(resp.getHeader("X-Request-Id")).isEqualTo("abc123");
    }

    @Test
    void aposAChain_mdcLimpo_naoVazaParaProximaRequest() throws Exception {
        filtro.doFilter(new MockHttpServletRequest("GET", "/profissionais"),
                new MockHttpServletResponse(), captura(new String[1]));

        // Sem o clear() no finally, a próxima request na mesma thread do pool herdaria
        // este id — e o log passaria a mentir.
        assertThat(MDC.get("requestId")).isNull();
    }

    // FilterChain que captura o requestId visível no MDC durante o processamento.
    private static FilterChain captura(String[] destino) {
        return (request, response) -> destino[0] = MDC.get("requestId");
    }
}
