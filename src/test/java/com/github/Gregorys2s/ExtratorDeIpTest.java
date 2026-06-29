package com.github.Gregorys2s;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Extração do IP — o coração da correção de segurança do rate-limit. Cada teste encoda
 * o porquê: ler o IP errado torna o limite contornável.
 */
class ExtratorDeIpTest {

    @Test
    void pegaORightmostDoXff_naoOLeftmostSpoofavel() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("X-Forwarded-For", "1.1.1.1, 9.9.9.9");   // 1.1.1.1 = forjado pelo cliente

        // o hop confiável (rightmost) é o IP real; o leftmost é descartado
        assertThat(ExtratorDeIp.chave(req, true)).isEqualTo("9.9.9.9");
    }

    @Test
    void leftmostForjadoDiferente_mesmoRightmost_daMesmaChave() {
        MockHttpServletRequest a = new MockHttpServletRequest();
        a.addHeader("X-Forwarded-For", "1.1.1.1, 9.9.9.9");
        MockHttpServletRequest b = new MockHttpServletRequest();
        b.addHeader("X-Forwarded-For", "2.2.2.2, 9.9.9.9");

        // trocar o leftmost não cria chave nova → não fura o limite
        assertThat(ExtratorDeIp.chave(a, true)).isEqualTo(ExtratorDeIp.chave(b, true));
    }

    @Test
    void ipv6_doMesmo64_colapsaNaMesmaChave() {
        MockHttpServletRequest a = new MockHttpServletRequest();
        a.addHeader("X-Forwarded-For", "2001:db8:0:0:aaaa::1");
        MockHttpServletRequest b = new MockHttpServletRequest();
        b.addHeader("X-Forwarded-For", "2001:db8:0:0:bbbb::2");

        // sufixos diferentes no mesmo /64 = mesma chave; senão IPv6 = limite ilimitado
        assertThat(ExtratorDeIp.chave(a, true)).isEqualTo(ExtratorDeIp.chave(b, true));
        assertThat(ExtratorDeIp.chave(a, true)).endsWith("/64");
    }

    @Test
    void semConfiarNoProxy_ignoraXffEusaRemoteAddr() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("5.5.5.5");
        req.addHeader("X-Forwarded-For", "9.9.9.9");

        assertThat(ExtratorDeIp.chave(req, false)).isEqualTo("5.5.5.5");
    }

    @Test
    void hostnameForjadoNoXff_viraChaveOpaca_semDns() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("X-Forwarded-For", "evil.example.com");

        // não passa pelo InetAddress (evita DNS); vira chave crua
        assertThat(ExtratorDeIp.chave(req, true)).isEqualTo("evil.example.com");
    }
}
