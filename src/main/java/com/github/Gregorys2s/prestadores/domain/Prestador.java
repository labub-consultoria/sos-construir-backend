package com.github.Gregorys2s.prestadores.domain;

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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prestador")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Prestador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prestador")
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

    @Column(name = "foto_url")
    private String fotoUrl;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "id_endereco", nullable = false)
    private Endereco endereco;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPrestador status;

    @Column(name = "cadastrado_por", nullable = false, length = 100)
    private String cadastradoPor;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Column(name = "data_aprovacao")
    private LocalDateTime dataAprovacao;

    @OneToMany(mappedBy = "prestador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PrestadorCategoria> categorias = new ArrayList<>();

    private Prestador(String nome, String cpf, LocalDate dataDeNascimento, String telefone,
                      String fotoUrl, Endereco endereco, String cadastradoPor) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataDeNascimento = dataDeNascimento;
        this.telefone = telefone;
        this.fotoUrl = fotoUrl;
        this.endereco = endereco;
        this.cadastradoPor = cadastradoPor;
        this.status = StatusPrestador.PENDENTE;
    }

    /** Todo prestador nasce PENDENTE. TODO: fluxo de aprovação. */
    public static Prestador cadastrar(String nome, String cpf, LocalDate dataDeNascimento,
                                      String telefone, String fotoUrl, Endereco endereco,
                                      String cadastradoPor) {
        return new Prestador(nome, cpf, dataDeNascimento, telefone, fotoUrl,
                endereco, cadastradoPor);
    }

    public void adicionarCategoria(Profissao profissao, boolean destaque, Integer ordemExibicao) {
        categorias.add(new PrestadorCategoria(this, profissao, destaque, ordemExibicao));
    }

    @PrePersist
    void aoPersistir() {
        this.dataCadastro = LocalDateTime.now();
    }
}
