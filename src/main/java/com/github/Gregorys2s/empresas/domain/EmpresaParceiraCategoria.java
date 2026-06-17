package com.github.Gregorys2s.empresas.domain;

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
 * Liga empresa a profissão guardando dados do vínculo (destaque, ordem).
 * Como tem colunas próprias, é entidade com PK composta, não @ManyToMany.
 * Criado só pela EmpresaParceira (ver {@link EmpresaParceira#adicionarCategoria}).
 */
@Entity
@Table(name = "empresa_parceira_categoria")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmpresaParceiraCategoria {

    @EmbeddedId
    private EmpresaParceiraCategoriaId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEmpresa")
    @JoinColumn(name = "id_empresa")
    private EmpresaParceira empresa;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idProfissao")
    @JoinColumn(name = "id_profissao")
    private Profissao profissao;

    @Column(name = "destaque", nullable = false)
    private boolean destaque;

    @Column(name = "ordem_exibicao", nullable = false)
    private Integer ordemExibicao;

    EmpresaParceiraCategoria(EmpresaParceira empresa, Profissao profissao,
                             boolean destaque, Integer ordemExibicao) {
        this.id = new EmpresaParceiraCategoriaId();
        this.empresa = empresa;
        this.profissao = profissao;
        this.destaque = destaque;
        this.ordemExibicao = ordemExibicao != null ? ordemExibicao : 0;
    }
}
