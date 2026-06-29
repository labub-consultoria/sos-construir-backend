package com.github.Gregorys2s.profissionais.service;

import lombok.Getter;

/**
 * Erro de regra de negócio ligado a um campo do payload (ex.: id_profissao
 * inexistente). Mapeado para {@code 422} pelo handler, no mesmo formato do Bean
 * Validation — para o front tratar inline.
 */
@Getter
public class CampoInvalidoException extends RuntimeException {

    private final String campo;

    public CampoInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }
}
