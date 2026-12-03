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

## Telas do Sistema (Total: 11)

### Todos os Usuários
* Tela inicial
* Tela de cadastro de usuário
* Tela de login para entrar no feed
* Tela do feed de notícias
* Tela de leitura da notícia
* Tela de perfil

### Admin
* Tela para editar usuários
* Tela para cadastrar categorias
* Tela para editar categorias
* Tela para publicar e cadastrar notícias
* Tela para editar notícias

### Editor
* Tela para publicar e cadastrar notícias
* Tela para editar notícias
