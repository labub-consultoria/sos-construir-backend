package com.github.Gregorys2s.profissionais.service;

import lombok.Getter;

/**
 * Duplicidade de um campo único (CPF ou email já cadastrado). Mapeado para {@code 409}.
 */
@Getter
public class ConflitoCadastroException extends RuntimeException {

    private final String campo;

    public ConflitoCadastroException(String campo) {
        super(campo + " já cadastrado");
        this.campo = campo;
    }
}
