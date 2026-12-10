CREATE TABLE servico (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome         VARCHAR(100)  NOT NULL,
    duracao_min  INTEGER       NOT NULL CHECK (duracao_min > 0),
    preco        NUMERIC(10,2) NOT NULL CHECK (preco >= 0),
    ativo        BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE administrador (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    senha_hash  VARCHAR(255) NOT NULL
);

CREATE TABLE horario_trabalho (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dia_semana   SMALLINT NOT NULL CHECK (dia_semana BETWEEN 1 AND 7),
    hora_inicio  TIME     NOT NULL,
    hora_fim     TIME     NOT NULL,
    CHECK (hora_fim > hora_inicio)
);

CREATE TABLE bloqueio (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inicio  TIMESTAMP    NOT NULL,
    fim     TIMESTAMP    NOT NULL,
    motivo  VARCHAR(150),
    CHECK (fim > inicio)
);

CREATE TABLE agendamento (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_nome      VARCHAR(100)  NOT NULL,
    cliente_telefone  VARCHAR(20)   NOT NULL,
    servico_id        BIGINT        NOT NULL REFERENCES servico (id),
    inicio            TIMESTAMP     NOT NULL,
    fim               TIMESTAMP     NOT NULL,
    preco             NUMERIC(10,2) NOT NULL CHECK (preco >= 0),
    status            VARCHAR(20)   NOT NULL DEFAULT 'AGENDADO'
                      CHECK (status IN ('AGENDADO', 'CONCLUIDO', 'CANCELADO', 'FALTOU')),
    token             UUID          NOT NULL UNIQUE,
    criado_em         TIMESTAMP     NOT NULL DEFAULT now(),
    CHECK (fim > inicio),
    CONSTRAINT agendamento_sem_conflito
        EXCLUDE USING gist (tsrange(inicio, fim) WITH &&)
        WHERE (status <> 'CANCELADO')
);

CREATE INDEX idx_agendamento_inicio   ON agendamento (inicio);
CREATE INDEX idx_agendamento_telefone ON agendamento (cliente_telefone);