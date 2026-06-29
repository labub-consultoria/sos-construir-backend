package com.github.Gregorys2s.armazenamento;

import org.springframework.http.HttpStatus;

/**
 * Tipos de upload aceitos — enum fechado no servidor, nunca o bucket/caminho do
 * cliente. Cada tipo fixa o prefixo do caminho, o teto de redimensionamento e se o
 * WebP sai lossless (logo, para preservar transparência e bordas nítidas).
 */
public enum TipoUpload {

    FOTO_PERFIL("foto-perfil", "perfil/", 800, false),
    PORTFOLIO("portfolio", "portfolio/", 1600, false),
    LOGO_EMPRESA("logo-empresa", "logo/", 512, true);

    private final String valor;
    private final String prefixo;
    private final int teto;
    private final boolean lossless;

    TipoUpload(String valor, String prefixo, int teto, boolean lossless) {
        this.valor = valor;
        this.prefixo = prefixo;
        this.teto = teto;
        this.lossless = lossless;
    }

    public String prefixo() {
        return prefixo;
    }

    public int teto() {
        return teto;
    }

    public boolean lossless() {
        return lossless;
    }

    /** Converte o valor do form; desconhecido/ausente → {@code 400}. */
    public static TipoUpload from(String valor) {
        for (TipoUpload tipo : values()) {
            if (tipo.valor.equals(valor)) {
                return tipo;
            }
        }
        throw new UploadException(HttpStatus.BAD_REQUEST, "tipo inválido");
    }
}
