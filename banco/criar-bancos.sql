-- =====================================================================
-- Restaurante SOA - criação dos bancos (rodar no phpMyAdmin > aba SQL,
-- logado como root). Cria 2 bancos separados: um para o SOAP e outro
-- para o REST, com as mesmas tabelas e alguns dados de exemplo.
-- =====================================================================

-- Garante que os acentos sejam gravados corretamente
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS restaurante_soap CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS restaurante_rest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Usuário usado pelas aplicações (não usar root no código).
-- Se der "usuário já existe", pode ignorar.
CREATE USER IF NOT EXISTS 'restaurante'@'localhost' IDENTIFIED BY 'restaurante123';
GRANT SELECT, INSERT, UPDATE, DELETE ON restaurante_soap.* TO 'restaurante'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON restaurante_rest.* TO 'restaurante'@'localhost';

-- ---------------------------------------------------------------------
-- Banco restaurante_soap (mesmas tabelas, dados separados)
-- ---------------------------------------------------------------------
USE restaurante_soap;

CREATE TABLE IF NOT EXISTS mesa (
  id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero   INT NOT NULL UNIQUE,
  situacao VARCHAR(20) NOT NULL DEFAULT 'LIVRE'   -- LIVRE / OCUPADA
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categoria (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome      VARCHAR(120) NOT NULL,
  descricao VARCHAR(500) NOT NULL DEFAULT '',
  ativo     BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produto (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  categoria_id BIGINT NOT NULL,
  nome         VARCHAR(160) NOT NULL,
  descricao    VARCHAR(500) NOT NULL DEFAULT '',
  imagem       VARCHAR(500) NOT NULL DEFAULT '',
  preco        DECIMAL(9,2) NOT NULL,
  porcao       VARCHAR(100) NOT NULL DEFAULT '',
  disponivel   BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (categoria_id) REFERENCES categoria(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedido (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  mesa_id   BIGINT NOT NULL,
  data_hora DATETIME NOT NULL,
  situacao  VARCHAR(20) NOT NULL,                -- ABERTO / FECHADO / CANCELADO
  FOREIGN KEY (mesa_id) REFERENCES mesa(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS item_pedido (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  pedido_id      BIGINT NOT NULL,
  produto_id     BIGINT NOT NULL,
  nome_produto   VARCHAR(160) NOT NULL,          -- cópia do nome na hora da venda
  quantidade     INT NOT NULL,
  preco_unitario DECIMAL(9,2) NOT NULL,          -- cópia do preço na hora da venda
  FOREIGN KEY (pedido_id)  REFERENCES pedido(id),
  FOREIGN KEY (produto_id) REFERENCES produto(id)
) ENGINE=InnoDB;

-- Dados de exemplo
INSERT INTO mesa (numero) VALUES (1), (2), (3), (4);
INSERT INTO categoria (nome, descricao) VALUES
  ('Massas', 'Massas da casa'),
  ('Pizzas', 'Pizzas tradicionais'),
  ('Bebidas', 'Refrigerantes, águas e cervejas'),
  ('Sobremesas', 'Doces da casa');
INSERT INTO produto (categoria_id, nome, descricao, imagem, preco, porcao) VALUES
  (1, 'Lasanha', 'Lasanha à bolonhesa', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/lasanha.jpg', 42.90, '1 pessoa'),
  (1, 'Espaguete', 'Espaguete ao molho de tomate', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/macarrao_espaguete.jpg', 34.50, '1 pessoa'),
  (2, 'Pizza Marguerita', 'Molho, mussarela, tomate e manjericão', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/pizza_marguerita.jpg', 59.90, '8 pedaços'),
  (2, 'Pizza Portuguesa', 'Presunto, ovo, cebola e azeitona', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/pizza_portuguesa.jpg', 62.90, '8 pedaços'),
  (3, 'Coca-Cola', 'Lata 350 ml', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/coca-cola.jpg', 7.00, '350 ml'),
  (3, 'Água sem gás', 'Garrafa 600 ml', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/agua-600.jpg', 5.00, '600 ml'),
  (4, 'Pudim de leite', 'Pudim caseiro', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/pudim-de-leite.jpg', 14.00, '1 fatia');


-- ---------------------------------------------------------------------
-- Banco restaurante_rest (mesmas tabelas, dados separados)
-- ---------------------------------------------------------------------
USE restaurante_rest;

CREATE TABLE IF NOT EXISTS mesa (
  id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero   INT NOT NULL UNIQUE,
  situacao VARCHAR(20) NOT NULL DEFAULT 'LIVRE'   -- LIVRE / OCUPADA
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categoria (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome      VARCHAR(120) NOT NULL,
  descricao VARCHAR(500) NOT NULL DEFAULT '',
  ativo     BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produto (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  categoria_id BIGINT NOT NULL,
  nome         VARCHAR(160) NOT NULL,
  descricao    VARCHAR(500) NOT NULL DEFAULT '',
  imagem       VARCHAR(500) NOT NULL DEFAULT '',
  preco        DECIMAL(9,2) NOT NULL,
  porcao       VARCHAR(100) NOT NULL DEFAULT '',
  disponivel   BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (categoria_id) REFERENCES categoria(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedido (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  mesa_id   BIGINT NOT NULL,
  data_hora DATETIME NOT NULL,
  situacao  VARCHAR(20) NOT NULL,                -- ABERTO / FECHADO / CANCELADO
  FOREIGN KEY (mesa_id) REFERENCES mesa(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS item_pedido (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  pedido_id      BIGINT NOT NULL,
  produto_id     BIGINT NOT NULL,
  nome_produto   VARCHAR(160) NOT NULL,          -- cópia do nome na hora da venda
  quantidade     INT NOT NULL,
  preco_unitario DECIMAL(9,2) NOT NULL,          -- cópia do preço na hora da venda
  FOREIGN KEY (pedido_id)  REFERENCES pedido(id),
  FOREIGN KEY (produto_id) REFERENCES produto(id)
) ENGINE=InnoDB;

-- Dados de exemplo
INSERT INTO mesa (numero) VALUES (1), (2), (3), (4);
INSERT INTO categoria (nome, descricao) VALUES
  ('Massas', 'Massas da casa'),
  ('Pizzas', 'Pizzas tradicionais'),
  ('Bebidas', 'Refrigerantes, águas e cervejas'),
  ('Sobremesas', 'Doces da casa');
INSERT INTO produto (categoria_id, nome, descricao, imagem, preco, porcao) VALUES
  (1, 'Lasanha', 'Lasanha à bolonhesa', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/lasanha.jpg', 42.90, '1 pessoa'),
  (1, 'Espaguete', 'Espaguete ao molho de tomate', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/macarrao_espaguete.jpg', 34.50, '1 pessoa'),
  (2, 'Pizza Marguerita', 'Molho, mussarela, tomate e manjericão', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/pizza_marguerita.jpg', 59.90, '8 pedaços'),
  (2, 'Pizza Portuguesa', 'Presunto, ovo, cebola e azeitona', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/pizza_portuguesa.jpg', 62.90, '8 pedaços'),
  (3, 'Coca-Cola', 'Lata 350 ml', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/coca-cola.jpg', 7.00, '350 ml'),
  (3, 'Água sem gás', 'Garrafa 600 ml', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/agua-600.jpg', 5.00, '600 ml'),
  (4, 'Pudim de leite', 'Pudim caseiro', 'https://raw.githubusercontent.com/Prof-Sandro/restaurante-imagens/main/produtos/pudim-de-leite.jpg', 14.00, '1 fatia');
