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
 * Referência a uma foto de trabalho do profissional. A imagem sobe via {@code /upload};
 * aqui guardamos só a URL e a ordem. Criado só pelo {@link Profissional}.
 */
@Entity
@Table(name = "profissional_portfolio")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfissionalPortfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_portfolio")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_profissional", nullable = false)
    private Profissional profissional;

    @Column(name = "url", nullable = false, length = 255)
    private String url;

    @Column(name = "ordem", nullable = false)
    private Short ordem;

    ProfissionalPortfolio(Profissional profissional, String url, short ordem) {
        this.profissional = profissional;
        this.url = url;
        this.ordem = ordem;
    }
}
