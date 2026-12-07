# Especificação do Sistema

## Permissões e Perfis de Acesso
* As permissões serão dadas pelo administrador, independentemente da sua função.
* **Funções do Admin:** gerencia usuários (cadastro, edição e exclusão de usuários e seus dados, ativação/desativação de usuários), categorias (cadastro, edição e exclusão), notícias (cadastra, publica, edita e exclui) e acompanha o feed.
* **Funções do Editor:** cadastra, edita, publica e apaga notícias, acompanha o feed e realiza a edição dos seus dados de usuário.
* **Funções do Leitor:** acompanha o feed e realiza a edição dos seus dados de usuário.

## Tipos de Usuários
* Equipe do Museu (para cadastro, edição e publicação das notícias)
* Pesquisadores
* Comunidade negra santa-mariense

## Banco de Dados
* **Usuários:** `id`, `matricula`, `nome`, `e-mail`, `senha`, `perfil de acesso`, `ativação/desativação`, `data de cadastro`
* **Notícias:** `id`, `título`, `resumo`, `texto`, `imagem de capa`, `categoria_id`, `usuario_id`, `autor`, `data de publicação`, `situação da notícia` (rascunho, publicada ou arquivada)
* **Categorias:** `id`, `nome da categoria`, `descrição`

## Telas do Sistema (Total: 12)

### Todos os Usuários
* Tela inicial (OK)
  * Elementos: Botão para se cadastrar; Botão para fazer o login 
* Tela de cadastro de usuário (OK)
  * Elementos: Campo para o nome; Campo para o e-mail; Campo para a senha; ComboBox de perfil de acesso (oculto para visitantes e visível apenas quando o Administrador abre a tela para cadastrar alguém); Botão para confirmar o cadastro; Botão para voltar. 
* Tela de login para entrar no feed (OK)
  * Elementos: Campo para o e-mail; Campo para a senha; Botão para entrar; Link ou botão para ir ao cadastro (caso ainda não tenha conta); Botão para voltar à tela inicial.   
* Tela do feed de notícias (OK)
  * Elementos: Campo de busca por palavra-chave; ComboBox para filtrar por categoria; Área de destaque no topo (para notícias marcadas como destaque); Lista de notícias publicadas em ordem cronológica (exibindo imagem de capa em miniatura, título, resumo, categoria e data); Botão para abrir e ler a notícia completa; Botão para acessar o próprio perfil; Botões condicionais de gestão (visíveis apenas se o usuário for Editor ou Administrador).
* Tela de leitura da notícia (OK)
  * Elementos: Título completo; Imagem de capa em tamanho maior; Metadados da publicação (nome do autor, data de publicação e categoria); Área de texto completo (com barra de rolagem); Botão para voltar ao feed de notícias.  
* Tela de perfil (OK)
  * Elementos: Campo para editar o nome; Campo para editar o e-mail; Campo para informar nova senha (opcional, caso queira alterar); Exibição informativa do perfil de acesso (Leitor, Editor ou Administrador); Botão para salvar alterações; Botão de logout (sair da conta); Botão para voltar ao feed.
* Tela de Menu Principal (OK)

### Admin
* Tela para editar usuários (OK)
  * Elementos: TableView listando os usuários cadastrados (nome, e-mail, perfil e status); Botão para abrir o cadastro de novo usuário; ComboBox para alterar o perfil de acesso (Leitor, Editor, Administrador); CheckBox para ativar/desativar o usuário; Botão para salvar alterações; Botão para voltar ao feed.   
* Tela para cadastrar categorias (OK)
  * Elementos: Campo para o nome da categoria; Campo opcional para descrição; Botão para salvar categoria; Botão para voltar. 
* Tela para editar categorias (OK)
  * Elementos: Tabela ou lista das categorias existentes; Campo para editar o nome da categoria; Campo para editar a descrição; Botão para salvar alterações; Botão para excluir categoria (caso não possua notícias vinculadas); Botão para voltar. 

### Admin e Editor
* Tela para publicar e cadastrar notícias (OK)
  * Elementos: Campo para o título; Campo para o resumo; TextArea para o conteúdo completo; Botão/seletor de arquivo (FileChooser) para a imagem de capa; ComboBox de categoria; Campo para o nome do autor (pré-preenchido com o usuário logado, mas editável); Seletor de data de publicação (DatePicker); Seletor de situação (Rascunho ou Publicada); Caixa de seleção (CheckBox) para marcar como destaque; Botão para salvar/publicar; Botão para voltar. 
* Tela para editar notícias (OK)
  * Elementos: Tabela (TableView) listando todas as notícias (incluindo rascunhos e arquivadas) com filtro por situação; Os mesmos campos da tela de cadastro preenchidos com os dados da notícia selecionada (título, resumo, texto, imagem, categoria, autor, data e destaque); Seletor de situação permitindo alterar entre Rascunho, Publicada e Arquivada; Botão para salvar alterações; Botão para voltar
