# Museu Treze de Maio — Módulo de Notícias

Trabalho final de Laboratório de Desenvolvimento de Software (2026-2).
Java · JavaFX · Maven · MySQL (JDBC).

**Equipe:** Camille da Silva Rodrigues e Pedro Canabarro  
**Disciplina:** Laboratório de Desenvolvimento de Software — Sistemas de Informação (UFN)  
**Professor:** Ricardo Frohlich da Silva

Módulo de notícias do sistema do museu: a equipe cadastra e publica notícias e os usuários
cadastrados acompanham tudo por um feed, com filtro por categoria, busca por palavra-chave e destaques.

## Funcionalidades
- Cadastro de usuários, login/logout (senha com hash BCrypt), edição dos próprios dados
- Perfis de acesso: **Administrador** (usuários e categorias), **Editor** (notícias) e **Leitor** (feed)
- Administrador: cria usuários com qualquer perfil, altera perfil, ativa/desativa
- Categorias: cadastro, edição, ativação/desativação
- Notícias: título, resumo, texto, capa, categoria, autor, situação (rascunho/publicada/arquivada), destaque
- Feed: somente publicadas, mais recentes primeiro, destaques no topo, filtro, busca e leitura completa

## Pré-requisitos
- **JDK 25** (mínimo 23, por causa do JavaFX 25)
- Maven 3.9+
- MySQL 8+

## Preparação do banco
1. Abra o MySQL (Workbench, DBeaver ou terminal).
2. Execute `sql/01_criacao_tabelas.sql` (cria o banco `museu_noticias` e as tabelas).
3. Execute `sql/02_carga_inicial.sql` (usuários de teste, categorias e notícias de exemplo).

## Configuração
Copie `config/db.properties.example` para `config/db.properties` e preencha a URL, o usuário e a senha do seu MySQL.
O arquivo `config/db.properties` não é versionado.

## Executar
Na raiz do projeto (a pasta que contém `pom.xml` e `config/`):
```
mvn clean javafx:run
```

## Usuários de teste
| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | admin@museu.com | admin123 |
| Editor | editor@museu.com | editor123 |
| Leitor | leitor@museu.com | leitor123 |

## Estrutura
- `model` — classes de domínio e enums (`Entidade` abstrata, `Usuario`, `Categoria`, `Noticia`, `Perfil`, `Situacao`)
- `dao` — acesso ao banco (interface `CrudDao<T>`, JDBC + PreparedStatement)
- `service` — regras de negócio e permissões
- `controller` — controllers das telas JavaFX
- `util` — conexão, hash de senha, sessão, navegação, imagens
- `src/main/resources/view` — telas `.fxml`
- `sql` — scripts de criação e carga inicial
- `uploads` — imagens de capa enviadas (criada automaticamente)

## Uso de IA
Utilizada conforme autorização do professor da disciplina, como apoio na construção/responsividade das telas JavaFX (`.fxml`), revisão de documentação e ajustes pontuais; toda a arquitetura, regras de negócio e integração JDBC são dominadas pela equipe para demonstração e arguição.
