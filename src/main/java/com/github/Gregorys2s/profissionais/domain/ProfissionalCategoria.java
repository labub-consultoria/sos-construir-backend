package com.github.Gregorys2s.profissionais.domain;

import com.github.Gregorys2s.shared.profissao.Profissao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Liga profissional a profissão. Cada linha é um **vínculo real** ({@code profissao}
 * preenchida) OU uma **sugestão de texto livre** ({@code texto}) que o admin
 * classifica depois — nunca os dois (CHECK no banco). {@code principal} marca a
 * profissão principal do profissional (exatamente 1 por regra de validação).
 * PK surrogate porque a sugestão de texto não tem {@code id_profissao}.
 * Criado só pelo {@link Profissional} (ver {@code adicionarCategoria}/{@code adicionarCategoriaSugerida}).
 */
@Entity
@Table(name = "profissional_categoria")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfissionalCategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_profissional", nullable = false)
    private Profissional profissional;

    // Nulo quando a categoria é uma sugestão de texto livre.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_profissao")
    private Profissao profissao;

    // Nulo quando é um vínculo real; preenchido na sugestão de texto livre.
    @Column(name = "texto", length = 100)
    private String texto;

    @Column(name = "principal", nullable = false)
    private boolean principal;

    /** Vínculo real com uma profissão do catálogo. */
    ProfissionalCategoria(Profissional profissional, Profissao profissao, boolean principal) {
        this.profissional = profissional;
        this.profissao = profissao;
        this.principal = principal;
    }

    /** Sugestão de profissão fora do catálogo (admin classifica depois). */
    ProfissionalCategoria(Profissional profissional, String texto, boolean principal) {
        this.profissional = profissional;
        this.texto = texto;
        this.principal = principal;
    }
}
