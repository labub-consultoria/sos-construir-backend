/**
 * Tipos usados por vários módulos: Endereco e Profissao.
 * Módulo OPEN: os domínios usam as entidades JPA daqui diretamente
 * (ex.: EmpresaParceira tem @ManyToOne Endereco), por isso não esconde
 * os sub-pacotes como os outros módulos.
 * TODO: Unidade, validadores de documento, storage.
 */
@org.springframework.modulith.ApplicationModule(
        type = org.springframework.modulith.ApplicationModule.Type.OPEN
)
package com.github.Gregorys2s.shared;
