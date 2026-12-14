-- ============================================================================
-- V1 - estrutura inicial: tabela de VEÍCULOS
--      (na base: V1__criar_tabela_itens.sql)
-- ============================================================================
-- REGRAS DO FLYWAY (decore):
--   - nome: V<versão>__<descrição>.sql  (DOIS underlines depois do número)
--   - pasta: src/main/resources/db/migration
--   - NUNCA edite uma migration que já rodou: crie uma V3, V4...
--     (se editar, o Flyway acusa erro de checksum ao subir)
--
-- O QUE MUDOU EM RELAÇÃO À BASE:
--   - codigo -> placa (UNIQUE)
--   - NOVIDADE: categoria é um ENUM guardado como texto + CHECK
--   - NOVIDADE: valor_diaria é dinheiro -> NUMERIC(10,2) (nunca use REAL/FLOAT
--     para dinheiro: eles têm erro de arredondamento)
-- ============================================================================

CREATE TABLE veiculos (
    id            BIGSERIAL     PRIMARY KEY,     -- id gerado pelo banco (IDENTITY na entidade)
    placa         VARCHAR(7)    NOT NULL,
    marca         VARCHAR(60)   NOT NULL,
    modelo        VARCHAR(80)   NOT NULL,
    ano           INTEGER       NOT NULL,
    categoria     VARCHAR(20)   NOT NULL,
    valor_diaria  NUMERIC(10,2) NOT NULL,
    ativo         BOOLEAN       NOT NULL DEFAULT TRUE,

    CONSTRAINT uk_veiculos_placa UNIQUE (placa),
    CONSTRAINT ck_veiculos_categoria CHECK (categoria IN ('ECONOMICO', 'INTERMEDIARIO', 'SUV', 'EXECUTIVO')),
    CONSTRAINT ck_veiculos_valor_diaria CHECK (valor_diaria > 0),
    CONSTRAINT ck_veiculos_ano CHECK (ano >= 1990)
);
