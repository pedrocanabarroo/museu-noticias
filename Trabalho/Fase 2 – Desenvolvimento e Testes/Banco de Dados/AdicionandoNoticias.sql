-- =====================================================================
-- Museu Treze de Maio - Modulo de Noticias
-- Script 02: carga inicial (usuarios de teste, categorias e noticias)
-- Execute DEPOIS do script 01_criacao_tabelas.sql
--
-- USUARIOS DE TESTE (senhas ja armazenadas em hash BCrypt):
--   admin@museu.com   | admin123   | ADMINISTRADOR
--   editor@museu.com  | editor123  | EDITOR
--   leitor@museu.com  | leitor123  | LEITOR
-- =====================================================================

-- Garante acentos corretos independentemente do cliente usado para executar o script
SET NAMES utf8mb4;

USE museu_noticias;

-- ---------------------------------------------------------------------
-- Usuarios
-- ---------------------------------------------------------------------
INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES
('Administrador do Museu', 'admin@museu.com',
 '$2a$10$oATQ3jr42hIHut.k/Ot7COqkJx.3dWhiU1GT2Tx4dfe3UA1WbicVi', 'ADMINISTRADOR', TRUE),
('Equipe Editorial', 'editor@museu.com',
 '$2a$10$z/31CfmU.VxgzuM7WhqiXO7LVKq3T6oN068MwCo/v/J1nNHbISiMW', 'EDITOR', TRUE),
('Leitor de Teste', 'leitor@museu.com',
 '$2a$10$98PUJpwmhF5xdevaxMzFaO.XZj0Mu4lcXtE51oK8hsCHfESlJw8O2', 'LEITOR', TRUE);

-- ---------------------------------------------------------------------
-- Categorias
-- ---------------------------------------------------------------------
INSERT INTO categoria (nome, descricao) VALUES
('Exposições', 'Mostras temporárias e permanentes do museu'),
('Eventos', 'Eventos, palestras e encontros'),
('Acervo', 'Novas aquisições e destaques do acervo'),
('Comunidade', 'Atividades e ações com a comunidade'),
('Oficinas', 'Oficinas e cursos oferecidos pelo museu');

-- ---------------------------------------------------------------------
-- Noticias de exemplo (autor_id 2 = editor; categorias 1..5 na ordem acima)
-- Mistura de situacoes para testar o feed: so PUBLICADA aparece nele
-- ---------------------------------------------------------------------
INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id,
                     situacao, destaque, data_criacao, data_publicacao) VALUES
('Nova exposição celebra a cultura afro-brasileira',
 'Mostra reúne objetos, fotografias e relatos sobre a história da comunidade negra de Santa Maria.',
 'O Museu Treze de Maio inaugura uma nova exposição dedicada à memória e à cultura afro-brasileira. A mostra reúne objetos do acervo, fotografias históricas e depoimentos de moradores. A visitação é gratuita e acontece de terça a domingo.',
 NULL, 1, 2, 'PUBLICADA', TRUE, '2026-11-20 09:00:00', '2026-11-25 10:00:00'),

('Roda de conversa marca o Mês da Consciência Negra',
 'Evento aberto ao público discute memória, identidade e resistência.',
 'Pesquisadores e representantes da comunidade participam de uma roda de conversa sobre memória, identidade e resistência. A atividade é aberta ao público e não exige inscrição prévia.',
 NULL, 2, 2, 'PUBLICADA', FALSE, '2026-11-15 14:00:00', '2026-11-18 08:30:00'),

('Museu recebe novas peças para o acervo',
 'Doações de famílias da região ampliam a coleção permanente.',
 'Famílias de Santa Maria doaram objetos pessoais, documentos e fotografias que passam a integrar o acervo do museu. As peças serão catalogadas e, em breve, expostas ao público.',
 NULL, 3, 2, 'PUBLICADA', FALSE, '2026-11-28 11:00:00', '2026-12-01 09:15:00'),

('Oficina de tambores abre inscrições',
 'Atividade gratuita para jovens e adultos da comunidade.',
 'A oficina apresenta a história e a técnica dos tambores afro-brasileiros. As vagas são limitadas e as inscrições podem ser feitas na recepção do museu.',
 NULL, 5, 2, 'PUBLICADA', FALSE, '2026-11-30 16:00:00', '2026-12-02 15:00:00'),

('Ação comunitária reúne moradores do bairro',
 'Encontro propõe a construção coletiva de projetos culturais.',
 'Em parceria com associações locais, o museu promove um encontro para discutir projetos culturais construídos coletivamente. (Rascunho: ainda em revisão.)',
 NULL, 4, 2, 'RASCUNHO', FALSE, '2026-12-03 10:00:00', NULL),

('Exposição de 2025 encerra visitação',
 'Mostra do ano passado chega ao fim e passa a integrar o arquivo.',
 'A exposição de 2025 foi encerrada após meses de visitação. O material segue preservado no acervo do museu. (Arquivada: não aparece no feed.)',
 NULL, 1, 2, 'ARQUIVADA', FALSE, '2025-10-10 09:00:00', '2025-10-15 09:00:00');
