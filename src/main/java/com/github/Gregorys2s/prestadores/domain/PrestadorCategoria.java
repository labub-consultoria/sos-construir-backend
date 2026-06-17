package com.github.Gregorys2s.prestadores.domain;

import com.github.Gregorys2s.shared.profissao.Profissao;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Liga prestador a profissão guardando dados do vínculo (destaque, ordem).
 * Como tem colunas próprias, é entidade com PK composta, não @ManyToMany.
 * Criado só pelo Prestador (ver {@link Prestador#adicionarCategoria}).
 */
@Entity
@Table(name = "prestador_categoria")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PrestadorCategoria {

    @EmbeddedId
    private PrestadorCategoriaId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idPrestador")
    @JoinColumn(name = "id_prestador")
    private Prestador prestador;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idProfissao")
    @JoinColumn(name = "id_profissao")
    private Profissao profissao;

    @Column(name = "destaque", nullable = false)
    private boolean destaque;

    @Column(name = "ordem_exibicao", nullable = false)
    private Integer ordemExibicao;

    PrestadorCategoria(Prestador prestador, Profissao profissao,
                       boolean destaque, Integer ordemExibicao) {
        this.id = new PrestadorCategoriaId();
        this.prestador = prestador;
        this.profissao = profissao;
        this.destaque = destaque;
        this.ordemExibicao = ordemExibicao != null ? ordemExibicao : 0;
    }
}
