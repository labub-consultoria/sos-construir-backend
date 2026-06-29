-- Schema inicial do banco. Cria todas as tabelas e os dados de catálogo (seed).
-- Tipos CHAR(n) são para códigos de tamanho fixo (CEP, UF, CNPJ, CPF).

-- =====================================================================
-- Tabelas compartilhadas (usadas por vários módulos)
-- =====================================================================

-- Cidade/franquia dona dos registros. Hoje só existe Foz do Iguaçu;
-- serve de base para o multi-tenant no futuro.
CREATE TABLE unidade (
    id_unidade  SERIAL PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    cidade      VARCHAR(100) NOT NULL,
    estado      CHAR(2)      NOT NULL,
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO unidade (nome, cidade, estado)
VALUES ('SOS Construir Foz do Iguaçu', 'Foz do Iguaçu', 'PR');

-- Endereço de empresas e profissionais.
CREATE TABLE endereco (
    id_endereco  SERIAL PRIMARY KEY,
    cep          CHAR(8)      NOT NULL,
    rua          VARCHAR(200) NOT NULL,
    numero       VARCHAR(10),
    complemento  VARCHAR(100),
    bairro       VARCHAR(100) NOT NULL,
    cidade       VARCHAR(100) NOT NULL,
    estado       CHAR(2)      NOT NULL
);

-- Catálogo de profissões/serviços (Pintor, Eletricista, Energia Solar...).
-- O slug é o que liga a profissão à URL da página no site (ex.: /pintor).
CREATE TABLE profissao (
    id_profissao               SERIAL PRIMARY KEY,
    nome_profissao             VARCHAR(100) NOT NULL UNIQUE,
    slug                       VARCHAR(100) NOT NULL UNIQUE,
    icone_nome                 VARCHAR(100),
    threshold_disponibilidade  INTEGER      NOT NULL DEFAULT 3,
    ativo                      BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO profissao (nome_profissao, slug, icone_nome) VALUES
    ('Pintor',                 'pintor',                 'mdi:format-paint'),
    ('Eletricista',            'eletricista',            'mdi:flash'),
    ('Encanador',              'encanador',              'mdi:pipe-wrench'),
    ('Pedreiro',               'pedreiro',               'mdi:wall'),
    ('Gesseiro',               'gesseiro',               'mdi:texture-box'),
    ('Vidraceiro',             'vidraceiro',             'mdi:mirror-rectangle'),
    ('Serralheiro',            'serralheiro',            'mdi:anvil'),
    ('Marceneiro',             'marceneiro',             'mdi:hand-saw'),
    ('Jardineiro',             'jardineiro',             'mdi:flower'),
    ('Piscineiro',             'piscineiro',             'mdi:pool'),
    ('Energia Solar',          'energia-solar',          'mdi:solar-power'),
    ('Cerâmica e Porcelanato', 'ceramica-e-porcelanato', 'mdi:view-grid'),
    ('Reforma e Construção',   'reforma-e-construcao',   'mdi:hammer-wrench'),
    ('Reforma de Telhado',     'reforma-de-telhado',     'mdi:home-roof'),
    ('Terraplanagem e Locação','terraplanagem-e-locacao','mdi:bulldozer'),
    ('Paver',                  'paver',                  'mdi:dots-grid'),
    ('Instalação de Gás',      'instalacao-de-gas',      'mdi:gas-cylinder'),
    ('Poço Artesiano',         'poco-artesiano',         'mdi:water-well'),
    ('Metalúrgica',            'metalurgica',            'mdi:factory'),
    ('Concreto Polido',        'concreto-polido',        'mdi:layers'),
    ('Pedras Decorativas',     'pedras-decorativas',     'mdi:diamond-stone'),
    ('Portas',                 'portas',                 'mdi:door'),
    ('Sofá Sob Medida',        'sofa-sob-medida',        'mdi:sofa'),
    ('Lago Artificial',        'lago-artificial',        'mdi:waves'),
    ('Playground',             'playground',             'mdi:slide');

-- =====================================================================
-- Empresas parceiras (Sistema B)
-- =====================================================================

-- status começa em PENDENTE (aprovação é fluxo futuro).
-- cadastrado_por/data_cadastro = auditoria preenchida pelo backend.
CREATE TABLE empresa_parceira (
    id_empresa      SERIAL PRIMARY KEY,
    id_unidade      INTEGER      NOT NULL DEFAULT 1 REFERENCES unidade (id_unidade),
    cnpj            CHAR(14),
    razao_social    VARCHAR(200) NOT NULL,
    nome_fantasia   VARCHAR(200),
    logo_url        VARCHAR(255),
    site_url        VARCHAR(255),
    telefone        VARCHAR(15)  NOT NULL,
    email           VARCHAR(150),
    id_endereco     INTEGER      NOT NULL REFERENCES endereco (id_endereco),
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    cadastrado_por  VARCHAR(100) NOT NULL,
    data_cadastro   TIMESTAMP    NOT NULL DEFAULT NOW(),
    data_aprovacao  TIMESTAMP,
    CONSTRAINT chk_empresa_status
        CHECK (status IN ('PENDENTE', 'APROVADO', 'REJEITADO', 'INATIVO')),
    -- CNPJ é opcional (MEI/informal pode não ter) e único dentro da unidade.
    CONSTRAINT uq_empresa_unidade_cnpj UNIQUE (id_unidade, cnpj)
);

CREATE INDEX idx_empresa_parceira_unidade ON empresa_parceira (id_unidade);
CREATE INDEX idx_empresa_parceira_status  ON empresa_parceira (status);

-- Liga empresa a profissão guardando dados do vínculo (destaque/ordem).
CREATE TABLE empresa_parceira_categoria (
    id_empresa      INTEGER NOT NULL REFERENCES empresa_parceira (id_empresa),
    id_profissao    INTEGER NOT NULL REFERENCES profissao (id_profissao),
    destaque        BOOLEAN NOT NULL DEFAULT FALSE,
    ordem_exibicao  INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (id_empresa, id_profissao)
);

-- =====================================================================
-- Profissionais autônomos (Sistema A)
-- =====================================================================

-- CPF é obrigatório e único por unidade.
-- Atenção: id_profissional (PK deste profissional) != id_profissao (FK da
-- categoria de serviço, tabela profissao).
-- Sem "cadastrado_por": diferente da empresa parceira (cadastro interno por
-- funcionário autenticado), o profissional é autocadastro via form público —
-- não há ator a registrar. A própria data_cadastro basta de auditoria.
CREATE TABLE profissional (
    id_profissional     SERIAL PRIMARY KEY,
    id_unidade          INTEGER      NOT NULL DEFAULT 1 REFERENCES unidade (id_unidade),
    nome                VARCHAR(100) NOT NULL,
    cpf                 CHAR(11)     NOT NULL,
    data_de_nascimento  DATE         NOT NULL,
    telefone            VARCHAR(15)  NOT NULL,
    email               VARCHAR(150),
    foto_url            VARCHAR(255),
    id_endereco         INTEGER      NOT NULL REFERENCES endereco (id_endereco),
    bio                 VARCHAR(400),         -- "sobre o trabalho"; obrigatória via validação (DTO)
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    data_cadastro       TIMESTAMP    NOT NULL DEFAULT NOW(),
    data_aprovacao      TIMESTAMP,
    -- Consentimento LGPD: guardamos quando o aceite ocorreu e a versão dos termos.
    -- aceite=true é regra de entrada (se há registro, foi aceito), não vira coluna.
    data_consentimento   TIMESTAMPTZ NOT NULL,
    versao_consentimento VARCHAR(10) NOT NULL,
    CONSTRAINT chk_profissional_status
        CHECK (status IN ('PENDENTE', 'APROVADO', 'REJEITADO', 'INATIVO')),
    CONSTRAINT uq_profissional_unidade_cpf UNIQUE (id_unidade, cpf),
    CONSTRAINT uq_profissional_email UNIQUE (email)
);

CREATE INDEX idx_profissional_unidade ON profissional (id_unidade);
CREATE INDEX idx_profissional_status  ON profissional (status);

-- Liga profissional a profissão. Cada linha é um vínculo real (id_profissao) OU
-- uma sugestão de texto livre (texto) que o admin classifica depois — nunca os dois
-- (chk). `principal` marca a profissão principal do profissional (exatamente 1 por
-- regra de validação). PK surrogate porque a sugestão de texto não tem id_profissao.
CREATE TABLE profissional_categoria (
    id_categoria    SERIAL PRIMARY KEY,
    id_profissional INTEGER      NOT NULL REFERENCES profissional (id_profissional),
    id_profissao    INTEGER          NULL REFERENCES profissao (id_profissao),
    texto           VARCHAR(100)     NULL,
    principal       BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT chk_categoria_um_ou_outro
        CHECK ((id_profissao IS NOT NULL) <> (texto IS NOT NULL))
);

-- Impede o mesmo profissional vincular a mesma profissão duas vezes (só vínculos reais).
CREATE UNIQUE INDEX uq_profissional_categoria_profissao
    ON profissional_categoria (id_profissional, id_profissao)
    WHERE id_profissao IS NOT NULL;

-- Cursos auto-declarados (passo "sobre o trabalho"). conclusao NULL = em andamento.
CREATE TABLE curso (
    id_curso        SERIAL PRIMARY KEY,
    id_profissional INTEGER      NOT NULL REFERENCES profissional (id_profissional),
    nome            VARCHAR(150) NOT NULL,
    instituicao     VARCHAR(150),
    inicio          SMALLINT CHECK (inicio    BETWEEN 1950 AND 2100),
    conclusao       SMALLINT CHECK (conclusao BETWEEN 1950 AND 2100)
);

-- URLs das fotos de trabalho (sobem via /upload; aqui só a referência).
CREATE TABLE profissional_portfolio (
    id_portfolio    SERIAL PRIMARY KEY,
    id_profissional INTEGER      NOT NULL REFERENCES profissional (id_profissional),
    url             VARCHAR(255) NOT NULL,
    ordem           SMALLINT     NOT NULL DEFAULT 0
);

-- =====================================================================
-- Infra do Spring Modulith
-- =====================================================================

-- Tabela interna do Spring Modulith para entrega confiável de eventos entre
-- módulos. Precisa existir desde já porque a app valida o schema no boot
-- (ddl-auto=validate) e essa entidade já está no classpath. Colunas/tipos vêm
-- do que o Hibernate espera para a entidade JpaEventPublication.
CREATE TABLE event_publication (
    id                      UUID        NOT NULL,
    listener_id             TEXT        NOT NULL,
    event_type              TEXT        NOT NULL,
    serialized_event        TEXT        NOT NULL,
    publication_date        TIMESTAMPTZ NOT NULL,
    completion_date         TIMESTAMPTZ,
    status                  TEXT,
    completion_attempts     INTEGER     NOT NULL DEFAULT 0,
    last_resubmission_date  TIMESTAMPTZ,
    PRIMARY KEY (id),
    CONSTRAINT chk_event_publication_status
        CHECK (status IN ('PUBLISHED', 'PROCESSING', 'COMPLETED', 'FAILED', 'RESUBMITTED'))
);

CREATE INDEX idx_event_publication_completion_date
    ON event_publication (completion_date);
