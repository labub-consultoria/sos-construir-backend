package com.github.Gregorys2s.empresas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@EqualsAndHashCode
public class EmpresaParceiraCategoriaId implements Serializable {

    @Column(name = "id_empresa")
    private Integer idEmpresa;

    @Column(name = "id_profissao")
    private Integer idProfissao;
}
