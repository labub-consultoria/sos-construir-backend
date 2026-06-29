package com.github.Gregorys2s.profissionais.domain;

import com.github.Gregorys2s.shared.endereco.Endereco;
import com.github.Gregorys2s.shared.profissao.Profissao;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profissional")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profissional")
    private Integer id;

    // Cidade/franquia dona do registro. TODO: multi-tenant de verdade;
    // por ora todo mundo nasce na unidade 1.
    @Column(name = "id_unidade", nullable = false)
    private Integer idUnidade = 1;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    // Coluna CHAR no banco (CPF tem 11 dígitos fixos). O @JdbcTypeCode é
    // obrigatório: sem ele o String vira VARCHAR e o Hibernate acusa erro ao
    // validar o schema (CHAR != VARCHAR).
    @Column(name = "cpf", nullable = false, columnDefinition = "char(11)")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String cpf;

    @Column(name = "data_de_nascimento", nullable = false)
    private LocalDate dataDeNascimento;

    @Column(name = "telefone", nullable = false, length = 15)
    private String telefone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "foto_url")
    private String fotoUrl;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_endereco", nullable = false)
    private Endereco endereco;

    // "Sobre o trabalho" — obrigatória via validação no DTO; coluna aceita NULL.
    @Column(name = "bio", length = 400)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusProfissional status;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Column(name = "data_aprovacao")
    private LocalDateTime dataAprovacao;

    // Consentimento LGPD: quando o aceite ocorreu + versão dos termos aceitos.
    @Column(name = "data_consentimento", nullable = false)
    private OffsetDateTime dataConsentimento;

    @Column(name = "versao_consentimento", nullable = false, length = 10)
    private String versaoConsentimento;

    @OneToMany(mappedBy = "profissional", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProfissionalCategoria> categorias = new ArrayList<>();

    @OneToMany(mappedBy = "profissional", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Curso> cursos = new ArrayList<>();

    @OneToMany(mappedBy = "profissional", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProfissionalPortfolio> portfolio = new ArrayList<>();

    private Profissional(String nome, String cpf, LocalDate dataDeNascimento, String telefone,
                         String email, String fotoUrl, Endereco endereco, String bio,
                         OffsetDateTime dataConsentimento, String versaoConsentimento) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataDeNascimento = dataDeNascimento;
        this.telefone = telefone;
        this.email = email;
        this.fotoUrl = fotoUrl;
        this.endereco = endereco;
        this.bio = bio;
        this.dataConsentimento = dataConsentimento;
        this.versaoConsentimento = versaoConsentimento;
        this.status = StatusProfissional.PENDENTE;
    }

    /** Todo profissional nasce PENDENTE. TODO: fluxo de aprovação. */
    public static Profissional cadastrar(String nome, String cpf, LocalDate dataDeNascimento,
                                         String telefone, String email, String fotoUrl,
                                         Endereco endereco, String bio,
                                         OffsetDateTime dataConsentimento, String versaoConsentimento) {
        return new Profissional(nome, cpf, dataDeNascimento, telefone, email, fotoUrl,
                endereco, bio, dataConsentimento, versaoConsentimento);
    }

    /** Vínculo com uma profissão do catálogo. */
    public void adicionarCategoria(Profissao profissao, boolean principal) {
        categorias.add(new ProfissionalCategoria(this, profissao, principal));
    }

    /** Sugestão de profissão fora do catálogo (admin classifica depois). */
    public void adicionarCategoriaSugerida(String texto, boolean principal) {
        categorias.add(new ProfissionalCategoria(this, texto, principal));
    }

    public void adicionarCurso(String nome, String instituicao, Short inicio, Short conclusao) {
        cursos.add(new Curso(this, nome, instituicao, inicio, conclusao));
    }

    public void adicionarPortfolio(String url, short ordem) {
        portfolio.add(new ProfissionalPortfolio(this, url, ordem));
    }

    @PrePersist
    void aoPersistir() {
        this.dataCadastro = LocalDateTime.now();
    }
}
