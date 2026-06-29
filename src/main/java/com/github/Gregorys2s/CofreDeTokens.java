package com.github.Gregorys2s;

import java.time.Duration;

/**
 * Token bucket simples e thread-safe: {@code capacidade} tokens que reabastecem de forma
 * contínua (greedy) ao longo da {@code janela}. Cada requisição consome 1 token; sem token,
 * é recusada. Reabastecimento gradual evita o burst de virada de janela fixa.
 *
 * <p>In-memory de propósito (single-instance — YAGNI); um bucket por chave (IP+endpoint),
 * guardados num cache com teto/TTL pelo {@link FiltroDeRateLimit}.
 */
final class CofreDeTokens {

    private final double capacidade;
    private final double tokensPorNano;

    private double tokens;
    private long ultimoNano;

    CofreDeTokens(long capacidade, Duration janela) {
        this.capacidade = capacidade;
        this.tokensPorNano = (double) capacidade / janela.toNanos();
        this.tokens = capacidade;
        this.ultimoNano = System.nanoTime();
    }

    /** Tenta consumir 1 token. {@code true} se havia; {@code false} se estourou o limite. */
    synchronized boolean tentarConsumir() {
        reabastecer();
        if (tokens >= 1.0) {
            tokens -= 1.0;
            return true;
        }
        return false;
    }

    /** Segundos até o próximo token ficar disponível (para o header {@code Retry-After}). */
    synchronized long segundosParaProximo() {
        reabastecer();
        if (tokens >= 1.0) {
            return 0;
        }
        double nanos = (1.0 - tokens) / tokensPorNano;
        return (long) Math.ceil(nanos / 1_000_000_000.0);
    }

    private void reabastecer() {
        long agora = System.nanoTime();
        tokens = Math.min(capacidade, tokens + (agora - ultimoNano) * tokensPorNano);
        ultimoNano = agora;
    }
}
