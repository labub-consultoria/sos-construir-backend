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

-- Endereço de empresas e prestadores.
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
-- Prestadores de serviço (Sistema A)
-- =====================================================================

-- Mesma estrutura da empresa parceira. CPF é obrigatório e único por unidade.
CREATE TABLE prestador (
    id_prestador        SERIAL PRIMARY KEY,
    id_unidade          INTEGER      NOT NULL DEFAULT 1 REFERENCES unidade (id_unidade),
    nome                VARCHAR(100) NOT NULL,
    cpf                 CHAR(11)     NOT NULL,
    data_de_nascimento  DATE         NOT NULL,
    telefone            VARCHAR(15)  NOT NULL,
    foto_url            VARCHAR(255),
    id_endereco         INTEGER      NOT NULL REFERENCES endereco (id_endereco),
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    cadastrado_por      VARCHAR(100) NOT NULL,
    data_cadastro       TIMESTAMP    NOT NULL DEFAULT NOW(),
    data_aprovacao      TIMESTAMP,
    CONSTRAINT chk_prestador_status
        CHECK (status IN ('PENDENTE', 'APROVADO', 'REJEITADO', 'INATIVO')),
    CONSTRAINT uq_prestador_unidade_cpf UNIQUE (id_unidade, cpf)
);

CREATE INDEX idx_prestador_unidade ON prestador (id_unidade);
CREATE INDEX idx_prestador_status  ON prestador (status);

-- Liga prestador a profissão guardando dados do vínculo (destaque/ordem).
CREATE TABLE prestador_categoria (
    id_prestador    INTEGER NOT NULL REFERENCES prestador (id_prestador),
    id_profissao    INTEGER NOT NULL REFERENCES profissao (id_profissao),
    destaque        BOOLEAN NOT NULL DEFAULT FALSE,
    ordem_exibicao  INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (id_prestador, id_profissao)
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
