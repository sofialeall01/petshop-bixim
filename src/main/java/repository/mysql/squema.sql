
CREATE DATABASE IF NOT EXISTS petshop;

USE petshop;

-- =====================================
-- 1. TABELA CLIENTE
-- =====================================

CREATE TABLE cliente (
                         id INT PRIMARY KEY,
                         nome VARCHAR(100) NOT NULL,
                         telefone VARCHAR(20) NOT NULL
) ENGINE = InnoDB;


-- =====================================
-- 2. TABELA SERVICO
-- Classe pai abstrata
-- =====================================

CREATE TABLE servico (
                         id INT PRIMARY KEY,
                         descricao VARCHAR(150) NOT NULL,
                         valor DECIMAL(10,2) NOT NULL
) ENGINE = InnoDB;


-- =====================================
-- 3. TABELA SERVICO_EXTERNO
-- Subclasse de Servico
-- =====================================

CREATE TABLE servico_externo (
                                 id INT PRIMARY KEY,
                                 valor_terceirizado DECIMAL(10,2) NOT NULL,

                                 CONSTRAINT fk_servico_externo
                                     FOREIGN KEY (id)
                                         REFERENCES servico(id)
) ENGINE = InnoDB;


-- =====================================
-- 4. TABELA SERVICO_INTERNO
-- Subclasse de Servico
-- =====================================

CREATE TABLE servico_interno (
                                 id INT PRIMARY KEY,
                                 crmv VARCHAR(30) NOT NULL,

                                 CONSTRAINT fk_servico_interno
                                     FOREIGN KEY (id)
                                         REFERENCES servico(id)
) ENGINE = InnoDB;


-- =====================================
-- 5. TABELA PET
-- =====================================

CREATE TABLE pet (
                     id INT PRIMARY KEY,
                     nome VARCHAR(100) NOT NULL,
                     especie VARCHAR(30) NOT NULL,
                     raca VARCHAR(100) NOT NULL,
                     nascimento DATE NOT NULL,
                     id_cliente INT NOT NULL,

                     CONSTRAINT fk_pet_cliente
                         FOREIGN KEY (id_cliente)
                             REFERENCES cliente(id)
) ENGINE = InnoDB;


-- =====================================
-- 6. TABELA SERVICO_PRESTADO
-- =====================================

CREATE TABLE servico_prestado (
                                  id INT PRIMARY KEY,
                                  data DATE NOT NULL,
                                  valor_cobrado DECIMAL(10,2) NOT NULL,
                                  id_pet INT NOT NULL,
                                  id_servico INT NOT NULL,

                                  CONSTRAINT fk_servico_prestado_pet
                                      FOREIGN KEY (id_pet)
                                          REFERENCES pet(id),

                                  CONSTRAINT fk_servico_prestado_servico
                                      FOREIGN KEY (id_servico)
                                          REFERENCES servico(id)
) ENGINE = InnoDB;
