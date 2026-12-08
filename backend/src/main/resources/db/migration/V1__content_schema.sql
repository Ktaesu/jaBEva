CREATE TABLE category (
    id         VARCHAR(100) PRIMARY KEY,
    name       VARCHAR(200) NOT NULL,
    sort_order INT          NOT NULL
);

CREATE TABLE keyword (
    id          VARCHAR(100) PRIMARY KEY,
    category_id VARCHAR(100) NOT NULL REFERENCES category (id),
    name        VARCHAR(200) NOT NULL,
    concept_md  TEXT         NOT NULL,
    sort_order  INT          NOT NULL
);

CREATE INDEX idx_keyword_category ON keyword (category_id);

CREATE TABLE question (
    id               VARCHAR(100) PRIMARY KEY,
    keyword_id       VARCHAR(100) NOT NULL REFERENCES keyword (id),
    level            VARCHAR(20)  NOT NULL CHECK (level IN ('BASIC', 'INTERMEDIATE', 'ADVANCED')),
    type             VARCHAR(20)  NOT NULL CHECK (type IN ('CHOICE', 'SHORT', 'ESSAY')),
    body             TEXT         NOT NULL,
    explanation      TEXT         NOT NULL,
    choices          JSONB,
    correct_choice   VARCHAR(100),
    accepted_answers JSONB,
    rubric           JSONB,
    model_answer     TEXT,
    content_hash     VARCHAR(64)  NOT NULL,
    active           BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_question_keyword_level ON question (keyword_id, level) WHERE active;

CREATE TABLE question_stat (
    question_id VARCHAR(100) PRIMARY KEY REFERENCES question (id),
    attempts    BIGINT NOT NULL DEFAULT 0,
    corrects    BIGINT NOT NULL DEFAULT 0
);
