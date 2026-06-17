package com.github.Gregorys2s.empresas.domain;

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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "empresa_parceira")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmpresaParceira {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Integer id;

    // Cidade/franquia dona do registro. TODO: multi-tenant de verdade;
    // por ora todo mundo nasce na unidade 1.
    @Column(name = "id_unidade", nullable = false)
    private Integer idUnidade = 1;

    // Coluna CHAR no banco (CNPJ tem 14 dígitos fixos). O @JdbcTypeCode é
    // obrigatório: sem ele o String vira VARCHAR e o Hibernate acusa erro ao
    // validar o schema (CHAR != VARCHAR).
    @Column(name = "cnpj", columnDefinition = "char(14)")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 200)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 200)
    private String nomeFantasia;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "site_url")
    private String siteUrl;

    @Column(name = "telefone", nullable = false, length = 15)
    private String telefone;

    @Column(name = "email", length = 150)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_endereco", nullable = false)
    private Endereco endereco;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusEmpresa status;

    @Column(name = "cadastrado_por", nullable = false, length = 100)
    private String cadastradoPor;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Column(name = "data_aprovacao")
    private LocalDateTime dataAprovacao;

    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmpresaParceiraCategoria> categorias = new ArrayList<>();

    private EmpresaParceira(String cnpj, String razaoSocial, String nomeFantasia,
                            String logoUrl, String siteUrl, String telefone, String email,
                            Endereco endereco, String cadastradoPor) {
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
        this.logoUrl = logoUrl;
        this.siteUrl = siteUrl;
        this.telefone = telefone;
        this.email = email;
        this.endereco = endereco;
        this.cadastradoPor = cadastradoPor;
        this.status = StatusEmpresa.PENDENTE;
    }

    /** Toda empresa nasce PENDENTE. TODO: fluxo de aprovação. */
    public static EmpresaParceira cadastrar(String cnpj, String razaoSocial, String nomeFantasia,
                                            String logoUrl, String siteUrl, String telefone,
                                            String email, Endereco endereco, String cadastradoPor) {
        return new EmpresaParceira(cnpj, razaoSocial, nomeFantasia, logoUrl, siteUrl,
                telefone, email, endereco, cadastradoPor);
    }

    public void adicionarCategoria(Profissao profissao, boolean destaque, Integer ordemExibicao) {
        categorias.add(new EmpresaParceiraCategoria(this, profissao, destaque, ordemExibicao));
    }

    @PrePersist
    void aoPersistir() {
        this.dataCadastro = LocalDateTime.now();
    }
}
