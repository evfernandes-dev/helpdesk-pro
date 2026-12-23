-- Roda a cada inicialização e só age se a tabela não existir.
-- As colunas são as mesmas que o Hibernate criava com ddl-auto=update, então bancos antigos continuam valendo.
CREATE TABLE IF NOT EXISTS chamados (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    titulo          VARCHAR(255) NOT NULL,
    descricao       TEXT         NOT NULL,
    status          ENUM('ABERTO', 'EM_ANDAMENTO', 'FECHADO') NOT NULL,
    data_criacao    DATETIME(6)  NOT NULL,
    data_fechamento DATETIME(6)  NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;
