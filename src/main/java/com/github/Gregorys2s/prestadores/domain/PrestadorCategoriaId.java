package com.github.Gregorys2s.prestadores.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@EqualsAndHashCode
public class PrestadorCategoriaId implements Serializable {

    @Column(name = "id_prestador")
    private Integer idPrestador;

    @Column(name = "id_profissao")
    private Integer idProfissao;
}
