package com.github.Gregorys2s.armazenamento.internal;

/**
 * Porta de saída do módulo: sobe os bytes (já em WebP) e devolve a URL pública.
 * Isola o controller/processador do detalhe de Storage — e deixa testar o fluxo
 * sem rede (impl mockada).
 */
public interface ArmazenadorDeObjetos {

    /**
     * @param conteudoWebp bytes já validados e re-encodados para WebP
     * @param caminho      caminho relativo no bucket (ex.: {@code "perfil/<uuid>.webp"})
     * @return URL pública e direta do objeto
     */
    String enviar(byte[] conteudoWebp, String caminho);
}
