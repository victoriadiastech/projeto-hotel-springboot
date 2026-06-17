-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 17/06/2026 às 03:31
-- Versão do servidor: 10.4.32-MariaDB
-- Versão do PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `hotel_springboot`
--

-- --------------------------------------------------------

--
-- Estrutura para tabela `categorias`
--

CREATE TABLE `categorias` (
  `id` bigint(20) NOT NULL,
  `descricao` varchar(100) NOT NULL,
  `valor_diaria` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `categorias`
--

INSERT INTO `categorias` (`id`, `descricao`, `valor_diaria`) VALUES
(1, 'Standard', 160.00),
(2, 'Executivo', 220.00),
(3, 'Luxo', 320.00),
(4, 'Suíte', 360.00),
(5, 'Família', 250.00);

-- --------------------------------------------------------

--
-- Estrutura para tabela `formas_pagamento`
--

CREATE TABLE `formas_pagamento` (
  `id` bigint(20) NOT NULL,
  `nome` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `formas_pagamento`
--

INSERT INTO `formas_pagamento` (`id`, `nome`) VALUES
(3, 'Cartão de Crédito'),
(4, 'Cartão de Débito'),
(1, 'Dinheiro'),
(5, 'Mercado Pago'),
(2, 'PIX');

-- --------------------------------------------------------

--
-- Estrutura para tabela `hospedes`
--

CREATE TABLE `hospedes` (
  `id` bigint(20) NOT NULL,
  `ativo` bit(1) NOT NULL,
  `celular` varchar(20) DEFAULT NULL,
  `cpf` varchar(14) DEFAULT NULL,
  `email` varchar(120) DEFAULT NULL,
  `endereco` varchar(200) DEFAULT NULL,
  `nome` varchar(120) NOT NULL,
  `sobrenome` varchar(120) DEFAULT NULL,
  `cep` varchar(10) DEFAULT NULL,
  `bairro` varchar(100) DEFAULT NULL,
  `cidade` varchar(100) DEFAULT NULL,
  `estado` varchar(2) DEFAULT NULL,
  `data_nascimento` date DEFAULT NULL,
  `numero` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `hospedes`
--

INSERT INTO `hospedes` (`id`, `ativo`, `celular`, `cpf`, `email`, `endereco`, `nome`, `sobrenome`, `cep`, `bairro`, `cidade`, `estado`, `data_nascimento`, `numero`) VALUES
(1, b'1', '(61) 99821-4576', '104.332.181-00', '[marina.almeida@emailteste.com](mailto:marina.almeida@emailteste.com)', 'Quadra 102 Conjunto A', 'Marina', 'Almeida', '71925-000', 'Águas Claras', 'Brasília', 'DF', '1996-04-12', '15'),
(2, b'1', '(61) 98734-1209', '960.013.389-14', '[beatriz.souza@emailteste.com](mailto:beatriz.souza@emailteste.com)', 'QNM 18 Conjunto B', 'Beatriz', 'Souza', '72215-180', 'Ceilândia Sul', 'Brasília', 'DF', '1998-09-25', '22'),
(3, b'1', '(61) 99145-7832', '083.863.794-99', '[artur.martins@emailteste.com](mailto:artur.martins@emailteste.com)', 'QS 408 Conjunto C', 'Artur', 'Martins', '72318-530', 'Samambaia Norte', 'Brasília', 'DF', '1994-01-18', '08'),
(4, b'1', '(61) 98456-9012', '026.542.351-14', '[camila.rocha@emailteste.com](mailto:camila.rocha@emailteste.com)', 'QSD 32 Lote 10', 'Camila', 'Rocha', '72020-320', 'Taguatinga Sul', 'Brasília', 'DF', '1999-07-03', '10'),
(5, b'1', '(61) 99678-3421', '161.559.407-89', '[renan.oliveira@emailteste.com](mailto:renan.oliveira@emailteste.com)', 'Quadra 203 Conjunto D', 'Renan', 'Oliveira', '72610-300', 'Recanto das Emas', 'Brasília', 'DF', '1992-11-14', '34'),
(6, b'1', '(61) 98567-1123', '816.184.959-50', '[larissa.fernandes@emailteste.com](mailto:larissa.fernandes@emailteste.com)', 'QE 38 Conjunto E', 'Larissa', 'Fernandes', '71070-050', 'Guará II', 'Brasília', 'DF', '1997-02-20', '19'),
(7, b'1', '(61) 99721-5568', '310.341.316-56', '[gustavo.lima@emailteste.com](mailto:gustavo.lima@emailteste.com)', 'CLN 305 Bloco B', 'Gustavo', 'Lima', '70735-520', 'Asa Norte', 'Brasília', 'DF', '1990-06-08', '204'),
(8, b'1', '(61) 98234-7745', '475.255.341-44', '[juliana.cardoso@emailteste.com](mailto:juliana.cardoso@emailteste.com)', 'SQS 207 Bloco C', 'Juliana', 'Cardoso', '70253-030', 'Asa Sul', 'Brasília', 'DF', '1995-12-01', '302'),
(9, b'1', '(61) 99345-8890', '928.327.648-51', '[rafael.castro@emailteste.com](mailto:rafael.castro@emailteste.com)', 'Quadra 05 Conjunto F', 'Rafael', 'Castro', '73015-132', 'Sobradinho', 'Brasília', 'DF', '1993-03-29', '11'),
(10, b'1', '(61) 98123-6677', '350.305.641-60', '[patricia.monteiro@emailteste.com](mailto:patricia.monteiro@emailteste.com)', 'Avenida Central Lote 18', 'Patrícia', 'Monteiro', '73340-000', 'Planaltina', 'Brasília', 'DF', '1989-10-17', '18');

-- --------------------------------------------------------

--
-- Estrutura para tabela `quartos`
--

CREATE TABLE `quartos` (
  `id` bigint(20) NOT NULL,
  `descricao` varchar(150) DEFAULT NULL,
  `numero` varchar(80) NOT NULL,
  `status` enum('DISPONIVEL','MANUTENCAO','OCUPADO','RESERVADO') NOT NULL,
  `categoria_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `quartos`
--

INSERT INTO `quartos` (`id`, `descricao`, `numero`, `status`, `categoria_id`) VALUES
(1, '1 cama de casal, TV, Wi-Fi, ar-condicionado e banheiro privativo', '101', 'RESERVADO', 1),
(2, '2 camas de solteiro, TV, Wi-Fi, ar-condicionado e banheiro privativo', '102', 'DISPONIVEL', 1),
(3, 'Cama queen, mesa de trabalho, frigobar, TV Smart e Wi-Fi', '201', 'OCUPADO', 2),
(4, 'Cama queen, estação de trabalho, ar-condicionado, frigobar e TV Smart', '202', 'OCUPADO', 2),
(5, 'Cama king size, varanda, cafeteira, frigobar e TV Smart', '301', 'OCUPADO', 3),
(6, 'Cama king size, vista privilegiada, minibar, ar-condicionado e Wi-Fi', '302', 'RESERVADO', 3),
(7, 'Cama king size, sala de estar, banheira, minibar e TV Smart', '401', 'RESERVADO', 4),
(8, 'Suíte master com cama king size, sala privativa e hidromassagem', '402', 'MANUTENCAO', 4),
(9, '1 cama de casal e 2 camas de solteiro, acomodação para até 4 hóspedes', '501', 'RESERVADO', 5),
(10, 'Acomodação para até 5 hóspedes, frigobar e ambiente amplo', '502', 'DISPONIVEL', 5);

-- --------------------------------------------------------

--
-- Estrutura para tabela `reservas`
--

CREATE TABLE `reservas` (
  `id` bigint(20) NOT NULL,
  `data_checkin` datetime(6) DEFAULT NULL,
  `data_checkout` datetime(6) DEFAULT NULL,
  `data_entrada` date NOT NULL,
  `data_saida` date NOT NULL,
  `parcelas` int(11) DEFAULT NULL,
  `status` enum('CANCELADA','CHECKIN','CHECKOUT','CONFIRMADA','PENDENTE') NOT NULL,
  `forma_pagamento_id` bigint(20) NOT NULL,
  `hospede_id` bigint(20) NOT NULL,
  `quarto_id` bigint(20) NOT NULL,
  `valor_total` decimal(10,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `reservas`
--

INSERT INTO `reservas` (`id`, `data_checkin`, `data_checkout`, `data_entrada`, `data_saida`, `parcelas`, `status`, `forma_pagamento_id`, `hospede_id`, `quarto_id`, `valor_total`) VALUES
(1, '2026-06-08 14:10:00.000000', '2026-06-10 11:05:00.000000', '2026-06-08', '2026-06-10', 1, 'CHECKOUT', 2, 4, 1, 320.00),
(2, '2026-06-11 15:00:00.000000', '2026-06-13 10:40:00.000000', '2026-06-11', '2026-06-13', 1, 'CHECKOUT', 1, 5, 2, 320.00),
(3, '2026-06-04 13:50:00.000000', '2026-06-07 11:20:00.000000', '2026-06-04', '2026-06-07', 2, 'CHECKOUT', 3, 9, 10, 750.00),
(4, '2026-06-15 14:30:00.000000', NULL, '2026-06-15', '2026-06-18', 2, 'CHECKIN', 3, 1, 3, 660.00),
(5, '2026-06-16 13:45:00.000000', NULL, '2026-06-16', '2026-06-19', 1, 'CHECKIN', 2, 2, 4, 660.00),
(6, '2026-06-14 16:10:00.000000', NULL, '2026-06-14', '2026-06-17', 3, 'CHECKIN', 3, 3, 5, 960.00),
(7, NULL, NULL, '2026-06-18', '2026-06-20', 1, 'CONFIRMADA', 3, 10, 1, 320.00),
(8, NULL, NULL, '2026-06-20', '2026-06-23', 2, 'CONFIRMADA', 4, 6, 6, 960.00),
(9, NULL, NULL, '2026-06-22', '2026-06-24', 1, 'CONFIRMADA', 2, 7, 7, 720.00),
(10, NULL, NULL, '2026-06-25', '2026-06-28', 1, 'PENDENTE', 2, 8, 9, 750.00);

-- --------------------------------------------------------

--
-- Estrutura para tabela `usuarios`
--

CREATE TABLE `usuarios` (
  `id` bigint(20) NOT NULL,
  `email` varchar(120) NOT NULL,
  `nome` varchar(120) NOT NULL,
  `perfil` varchar(30) NOT NULL,
  `senha_hash` varchar(64) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `usuarios`
--

INSERT INTO `usuarios` (`id`, `email`, `nome`, `perfil`, `senha_hash`) VALUES
(1, 'admin@hotel.com', 'Administrador', 'ADMIN', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92');

--
-- Índices para tabelas despejadas
--

--
-- Índices de tabela `categorias`
--
ALTER TABLE `categorias`
  ADD PRIMARY KEY (`id`);

--
-- Índices de tabela `formas_pagamento`
--
ALTER TABLE `formas_pagamento`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK222n9qelpsfic8kglpr01rym6` (`nome`);

--
-- Índices de tabela `hospedes`
--
ALTER TABLE `hospedes`
  ADD PRIMARY KEY (`id`);

--
-- Índices de tabela `quartos`
--
ALTER TABLE `quartos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKfqfulcyx7mskomop26d64cgs3` (`categoria_id`);

--
-- Índices de tabela `reservas`
--
ALTER TABLE `reservas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK2xvxr67pxvd6pxrscf2tx7kit` (`forma_pagamento_id`),
  ADD KEY `FKrnvfqbs7qjljsxl9hy0u7nth5` (`hospede_id`),
  ADD KEY `FKduf9fypt3rybsat8qaec5tkq1` (`quarto_id`);

--
-- Índices de tabela `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkfsp0s1tflm1cwlj8idhqsad0` (`email`);

--
-- AUTO_INCREMENT para tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `categorias`
--
ALTER TABLE `categorias`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de tabela `formas_pagamento`
--
ALTER TABLE `formas_pagamento`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de tabela `hospedes`
--
ALTER TABLE `hospedes`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT de tabela `quartos`
--
ALTER TABLE `quartos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT de tabela `reservas`
--
ALTER TABLE `reservas`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT de tabela `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Restrições para tabelas despejadas
--

--
-- Restrições para tabelas `quartos`
--
ALTER TABLE `quartos`
  ADD CONSTRAINT `FKfqfulcyx7mskomop26d64cgs3` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`);

--
-- Restrições para tabelas `reservas`
--
ALTER TABLE `reservas`
  ADD CONSTRAINT `FK2xvxr67pxvd6pxrscf2tx7kit` FOREIGN KEY (`forma_pagamento_id`) REFERENCES `formas_pagamento` (`id`),
  ADD CONSTRAINT `FKduf9fypt3rybsat8qaec5tkq1` FOREIGN KEY (`quarto_id`) REFERENCES `quartos` (`id`),
  ADD CONSTRAINT `FKrnvfqbs7qjljsxl9hy0u7nth5` FOREIGN KEY (`hospede_id`) REFERENCES `hospedes` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
