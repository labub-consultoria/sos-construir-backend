package com.github.Gregorys2s;

import jakarta.servlet.http.HttpServletRequest;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.regex.Pattern;

/**
 * Deriva a chave de rate-limit a partir do IP do cliente.
 *
 * <p><b>X-Forwarded-For:</b> é uma lista onde cada proxy <i>acrescenta</i> o IP de quem
 * lhe falou. O primeiro (leftmost) é mandado pelo cliente — spoofável. Com um único proxy
 * confiável na frente (a plataforma), o IP real é o <b>último</b> elemento (o que o proxy
 * acrescentou). Por isso pegamos o rightmost, nunca o leftmost.
 *
 * <p><b>IPv6:</b> um cliente tem um /64 inteiro; chavear pelo endereço cheio deixaria o
 * limite contornável trocando o sufixo. Reduzimos ao /64 (zera os 64 bits finais).
 */
final class ExtratorDeIp {

    // Literais IP. Só parseamos quando casa — InetAddress.getByName faria DNS para um
    // hostname (ex.: "evil.com" forjado no XFF → lookup), então o que não é literal vira
    // chave opaca, sem rede.
    private static final Pattern IPV4 = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}");
    private static final Pattern IPV6 = Pattern.compile("[0-9a-fA-F:]+(%[0-9a-zA-Z]+)?");

    private ExtratorDeIp() {
    }

    static String chave(HttpServletRequest request, boolean confiaNoProxy) {
        return normalizar(ipBruto(request, confiaNoProxy));
    }

    private static String ipBruto(HttpServletRequest request, boolean confiaNoProxy) {
        if (confiaNoProxy) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                String[] hops = xff.split(",");
                return hops[hops.length - 1].trim();   // rightmost = hop do proxy confiável
            }
        }
        return request.getRemoteAddr();
    }

    // IPv4 → endereço cheio; IPv6 → prefixo /64. O que não é literal IP vira chave opaca
    // (truncada), nunca passa pelo InetAddress (evita DNS).
    private static String normalizar(String ip) {
        boolean ehV6 = ip.indexOf(':') >= 0;
        boolean literal = ehV6 ? IPV6.matcher(ip).matches() : IPV4.matcher(ip).matches();
        if (!literal) {
            return ip.length() > 45 ? ip.substring(0, 45) : ip;
        }
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet6Address) {
                byte[] bytes = addr.getAddress();
                for (int i = 8; i < bytes.length; i++) {
                    bytes[i] = 0;
                }
                return InetAddress.getByAddress(bytes).getHostAddress() + "/64";
            }
            return addr.getHostAddress();
        } catch (Exception e) {
            return ip.length() > 45 ? ip.substring(0, 45) : ip;
        }
    }
}
