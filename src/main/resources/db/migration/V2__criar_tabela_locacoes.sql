-- ============================================================================
-- V2 - evolução: LOCAÇÕES + relacionamento com VEÍCULOS
--      (na base: V2__criar_tabela_solicitacoes.sql)
-- ============================================================================
-- Relacionamento: 1 veículo -> N locações (a FK veiculo_id fica no lado "N").
--
-- O QUE MUDOU EM RELAÇÃO À BASE:
--   - datas são DATE (dia inteiro), não TIMESTAMP
--   - quantidade_diarias, valor_diaria e valor_total são CALCULADOS pelo
--     service e GUARDADOS aqui. valor_diaria é uma "foto" do preço do veículo
--     no dia da locação: se o preço do carro mudar depois, a locação antiga
--     continua com o valor combinado.
-- ============================================================================

CREATE TABLE locacoes (
    id                  BIGSERIAL     PRIMARY KEY,
    cliente             VARCHAR(150)  NOT NULL,
    cpf_cliente         VARCHAR(11)   NOT NULL,
    data_inicio         DATE          NOT NULL,
    data_fim            DATE          NOT NULL,
    quantidade_diarias  INTEGER       NOT NULL,
    valor_diaria        NUMERIC(10,2) NOT NULL,
    valor_total         NUMERIC(10,2) NOT NULL,
    status              VARCHAR(20)   NOT NULL,
    veiculo_id          BIGINT        NOT NULL,

    CONSTRAINT fk_locacoes_veiculo FOREIGN KEY (veiculo_id) REFERENCES veiculos (id),
    CONSTRAINT ck_locacoes_status CHECK (status IN ('ATIVA', 'FINALIZADA', 'CANCELADA')),
    CONSTRAINT ck_locacoes_periodo CHECK (data_fim >= data_inicio),   -- mesmo dia = 1 diária
    CONSTRAINT ck_locacoes_diarias CHECK (quantidade_diarias > 0)
);

-- Índice: a consulta de conflito sempre filtra por veiculo_id
CREATE INDEX idx_locacoes_veiculo ON locacoes (veiculo_id);
