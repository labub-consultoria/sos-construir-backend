package com.github.Gregorys2s.shared.profissao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Categoria de serviço (Pintor, Eletricista...). O {@code slug} vincula a
 * empresa/profissional à URL da página de serviço no site ({@code /pintor}).
 * Registros gerenciados por migration (seed) — sem escrita via API por ora.
 */
@Entity
@Table(name = "profissao")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Profissao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profissao")
    private Integer id;

    @Column(name = "nome_profissao", nullable = false, unique = true, length = 100)
    private String nome;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "icone_nome", length = 100)
    private String iconeNome;

    @Column(name = "threshold_disponibilidade", nullable = false)
    private Integer thresholdDisponibilidade;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;
}
