- as permissões serão dadas pelo administrador, independente da sua função

- funções do admin: gerencia usuários (cadastro, edição e exclusão dos dados dos usuários e seus dados, ativação/desativação de usuários), categorias (cadastro, edição e exclusão), notícias (cadastra, publica, edição e exclusão), acompanha o feed
- funções do editor: cadastra, edita, publica e apaga notícias, acompanha o feed, edição dos seus dados de usuário
- funções do leitor: acompanha o feed, edição dos seus dados de usuário

- tipos de usuários:
- Equipe do Museu (para cadastro, edição e publicação das notícias) 
- Pesquisadores 
- Comunidade negra santa-mariense 

- banco de dados: 
- usuários (id, matricula, nome, e-mail, senha, perfil de acesso, ativação/desativação, data de cadastro)
- notícias (id, título, resumo, texto, imagem de capa, categoria_id, usuario_id, autor, data de publicação, situação da notícia (rascunho, publicada ou arquivada))
- categorias (id, nome da categoria, descrição)

- quantidade de telas: 11
- TODOS OS USUÁRIOS: tela inicial; tela de cadastro de usuário; tela de login para entrar no feed; tela do feed de notícias; tela de leitura da notícia; tela de perfil
- ADMIN: tela para editar usuários; tela para cadastrar categorias; tela para editar categorias; tela para publicar e cadastrar noticias; tela para editar noticias
- EDITOR: tela para publicar e cadastrar noticias; tela para editar noticias
