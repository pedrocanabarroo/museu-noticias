# Museu Treze de Maio — Módulo de Notícias

Trabalho final da disciplina de **Laboratório de Desenvolvimento de Software (2026/2)** — Sistemas de Informação (UFN).

- **Equipe:** Camille da Silva Rodrigues e Pedro Canabarro
- **Professor:** Ricardo Frohlich da Silva
- **Stack:** Java 21+ (JDK 25) · JavaFX 25 · Maven · MySQL 8+ (JDBC com `PreparedStatement`) · BCrypt

Módulo de notícias desenvolvido para o **Museu Treze de Maio** (Santa Maria/RS), permitindo que a equipe do museu cadastre, edite, publique, destaque e arquive notícias sobre exposições, eventos, acervo, oficinas e atividades comunitárias, enquanto os usuários cadastrados acompanham tudo por meio de um feed com filtro por categoria e busca por palavra-chave.

---

## Funcionalidades Implementadas

- **Usuários e Segurança:** autocadastro público como Leitor, login/logout, senhas armazenadas com hash **BCrypt**, edição dos próprios dados e controle de acesso por perfil tanto nas telas quanto na camada de serviço (`service`).
- **Perfis de Acesso:**
  - **Administrador:** gerencia usuários (criar com qualquer perfil, alterar perfil, ativar/desativar) e categorias (criar, editar, ativar/desativar), além de tudo que o Editor e o Leitor fazem.
  - **Editor:** cadastra, edita, publica, arquiva e destaca notícias (com imagem de capa e fallback automático para a logo oficial do museu).
  - **Leitor:** acompanha o feed de notícias publicadas, filtra por categoria, busca por palavra-chave, lê a notícia completa e edita os próprios dados.
- **Feed de Notícias:** exibe somente notícias `PUBLICADA`, da mais recente para a mais antiga, com notícias em destaque no topo, filtro por categoria, busca com `PreparedStatement` e visualização completa.
- **Interface Responsiva:** abre maximizada em tela cheia e suporta alternar modo tela cheia sem bordas pressionando **`F11`**.

---

## Pré-requisitos

- **JDK 23 ou superior** (recomendado **JDK 25**, compatível com JavaFX 25)
- **Maven 3.9+** (ou Maven embutido do IntelliJ IDEA)
- **MySQL Server 8+**

---

## Como Executar do Zero

### 1. Preparar o banco de dados MySQL
1. Abra o MySQL Workbench, DBeaver ou terminal do MySQL.
2. Execute o script de criação das tabelas:  
   `museu-noticias/sql/01_criacao_tabelas.sql`
3. Execute o script de carga inicial (usuários de teste com hash BCrypt, categorias e notícias de exemplo):  
   `museu-noticias/sql/02_carga_inicial.sql`

### 2. Configurar as credenciais do banco
1. Copie `museu-noticias/config/db.properties.example` para `museu-noticias/config/db.properties`.
2. Preencha `db.url`, `db.usuario` e `db.senha` com os dados do seu MySQL local.
   > O arquivo `config/db.properties` está listado no `.gitignore` e **não** é versionado no repositório.

### 3. Rodar a aplicação
Entre na pasta do projeto Maven (`museu-noticias/`) e execute:

```bash
cd museu-noticias
mvn clean javafx:run
```

---

## Usuários de Teste (Carga Inicial)

| Perfil | E-mail | Senha |
|---|---|---|
| **Administrador** | `admin@museu.com` | `admin123` |
| **Editor** | `editor@museu.com` | `editor123` |
| **Leitor** | `leitor@museu.com` | `leitor123` |

---

## Estrutura do Repositório

```text
museu-noticias/
├── README.md                          # Instruções gerais do repositório
├── Trabalho/
│   └── Fase 1 - Análise e Prototipagem/   # ERS (PDF), DER e Modelo Lógico
└── museu-noticias/                    # Aplicação Java/JavaFX/Maven
    ├── pom.xml
    ├── config/db.properties.example   # Modelo de configuração do banco
    ├── sql/
    │   ├── 01_criacao_tabelas.sql
    │   └── 02_carga_inicial.sql
    ├── docs/ERS.md                    # Especificação de Requisitos (Markdown)
    └── src/main/
        ├── java/br/museu/noticias/
        │   ├── Main.java
        │   ├── model/                 # Entidade (abstrata), Usuario, Categoria, Noticia, Perfil, Situacao
        │   ├── dao/                   # Interface CrudDao<T>, UsuarioDao, CategoriaDao, NoticiaDao
        │   ├── service/               # Regras de negócio e validação de permissões
        │   ├── controller/            # Controllers das 12 telas JavaFX
        │   └── util/                  # ConexaoFactory, HashSenha, Sessao, Navegador, ImagemUtil, Alerta
        └── resources/
            ├── view/                  # 12 arquivos .fxml
            └── img/logo-museu.png     # Logo oficial do Museu Treze de Maio
```

---

## Uso de Inteligência Artificial

Utilizada conforme autorização do professor da disciplina, como apoio na construção e responsividade da interface gráfica (`.fxml`), revisão de documentação e ajustes pontuais, com domínio integral do código-fonte e da arquitetura pela equipe.
