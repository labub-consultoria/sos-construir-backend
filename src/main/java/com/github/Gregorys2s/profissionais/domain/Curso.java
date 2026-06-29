package com.github.Gregorys2s.profissionais.domain;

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
 * Curso auto-declarado pelo profissional (passo "sobre o trabalho").
 * {@code conclusao} nula = em andamento. Criado só pelo {@link Profissional}.
 */
@Entity
@Table(name = "curso")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curso")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_profissional", nullable = false)
    private Profissional profissional;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "instituicao", length = 150)
    private String instituicao;

    @Column(name = "inicio")
    private Short inicio;

    @Column(name = "conclusao")
    private Short conclusao;

    Curso(Profissional profissional, String nome, String instituicao, Short inicio, Short conclusao) {
        this.profissional = profissional;
        this.nome = nome;
        this.instituicao = instituicao;
        this.inicio = inicio;
        this.conclusao = conclusao;
    }
}
