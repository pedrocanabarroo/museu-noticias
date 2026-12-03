# Planejamento do Projeto: Módulo de Notícias do Museu Treze de Maio

> Trabalho Final de **Laboratório de Desenvolvimento de Software (2026-2)**
> Stack: **Java + JavaFX + Maven + MySQL (JDBC)**
> Apresentação: **09/12** | Equipe: dupla

Este documento é o guia de execução da equipe: o que fazer, quem faz, como fazer e quando considerar cada tarefa pronta. Preencham os campos marcados com `[ ]` e `___` conforme o trabalho avança.

---

## 1. Visão geral

O Museu Treze de Maio precisa comunicar exposições, eventos, oficinas, novas aquisições e datas comemorativas. O módulo de notícias permite que a **equipe do museu** cadastre e publique notícias e que **usuários cadastrados** acompanhem tudo em um **feed**.

### Perfis de acesso

| Perfil | Quem é | Pode |
|---|---|---|
| **Administrador** | Gestão do sistema | Gerenciar usuários (ativar/desativar, mudar perfil) e categorias; tudo que o editor e o leitor fazem |
| **Editor** | Equipe do museu | Cadastrar, editar, publicar, arquivar notícias e marcar destaque; usar o feed |
| **Leitor** | Comunidade e pesquisadores | Ver o feed, filtrar, buscar, ler notícias, editar os próprios dados |

### Escopo mínimo (obrigatório)

- Cadastro de usuários, login/logout, senha com hash, perfis, edição do próprio cadastro, ativação/desativação pelo admin
- Cadastro de notícias (título, resumo, texto, capa, categoria, autor, data de publicação, situação)
- Cadastro de categorias
- Feed: somente publicadas, da mais recente para a mais antiga, filtro por categoria, busca por palavra-chave, visualização completa, destaques no topo

Funcionalidades extras (comentários, curtidas, notícias salvas etc.) **só depois** de todo o obrigatório estar funcionando e testado.

---

## 2. Regras do trabalho (não podem ser quebradas)

- [ ] Java exclusivamente; interface em **JavaFX** (Scene Builder recomendado)
- [ ] **Maven** como gerenciador de dependências
- [ ] **MySQL** via **JDBC** com `PreparedStatement` (nunca concatenar valores digitados no SQL)
- [ ] Senhas armazenadas com **hash**, nunca em texto puro
- [ ] Credenciais do banco **fora do código** (arquivo de configuração) + arquivo de exemplo no repositório
- [ ] POO aplicada: encapsulamento, herança (quando necessária), polimorfismo (quando aplicável), classes abstratas/interfaces (quando fizer sentido)
- [ ] Organização mínima em pacotes: `model`, `controller`, `view` (FXML), `dao`/`repository`
- [ ] Repositório **público** no GitHub com: código-fonte, `pom.xml`, telas `.fxml`, scripts SQL (criação + carga inicial), `README` com instruções de execução e preparação do banco
- [ ] **Uso de IA:** proibido para gerar classes de domínio, controllers, acesso a dados, regras de negócio e integração com o banco. Permitido **apenas** como apoio à interface gráfica (layout das telas, `.fxml`, estilos CSS)
- [ ] **Todos** os integrantes devem dominar **qualquer parte** do código na apresentação

### Pontuação (total 8,0)

| Entrega | Pontos |
|---|---|
| ERS, modelo do banco e protótipo | 1,0 |
| Módulo funcional e repositório | 4,5 |
| Relatório final | 0,5 |
| Apresentação | 2,0 |

---

## 3. Equipe e divisão de responsabilidades

| Integrante | Frente principal | Frente de revisão |
|---|---|---|
| Integrante A: ___ | Usuários, login, perfis, administração, segurança | Notícias/feed |
| Integrante B: ___ | Categorias, notícias, feed, imagem de capa | Usuários/login |

**Regra de ouro:** cada pessoa **revisa e explica em voz alta** o código da outra (no mínimo 1 sessão de 40 min no dia 5). Quem não entende o que foi escrito pela colega vai ter dificuldade na arguição.

Tarefas compartilhadas (fazer juntos): configuração inicial, modelo do banco, README, relatório, ensaio da apresentação.

---

## 4. Cronograma (03/12 a 09/12)

| Dia | Data | Meta do dia | Marco de saída |
|---|---|---|---|
| 1 | Qui 03/12 | Setup, repositório, banco, estrutura de pastas, conexão | Aplicação abre uma tela JavaFX e conecta no MySQL |
| 2 | Sex 04/12 | Usuários: models, DAO, service, cadastro, login/logout, perfis | Cadastro e login funcionando com hash |
| 3 | Sáb 05/12 | Categorias e notícias (CRUD completo, situação, destaque, capa) | Editor consegue criar e publicar uma notícia |
| 4 | Dom 06/12 | Feed (ordenação, filtro, busca, detalhe, destaque) e gestão de usuários pelo admin | Fluxo completo de ponta a ponta |
| 5 | Seg 07/12 | Validações, tratamento de erros, CSS, carga inicial, revisão cruzada | Sistema estável, sem erros óbvios |
| 6 | Ter 08/12 | README, relatório, teste do zero em outra máquina, ensaio | Tudo no GitHub, checklist final marcado |
| Apresentação | Qua 09/12 | Demonstração | |

> Se o dia 3 atrasar, **cortem extras e capricho visual**, nunca o obrigatório.

---

## 5. Preparação do ambiente (Dia 1, fazer juntos)

### 5.1 Ferramentas

- [ ] JDK 17 ou superior (mesma versão nas duas máquinas)
- [ ] Maven
- [ ] MySQL Server + cliente (MySQL Workbench ou DBeaver)
- [ ] Scene Builder
- [ ] IDE (IntelliJ, NetBeans ou Eclipse) com suporte a Maven
- [ ] Git

### 5.2 Repositório

1. Criar o repositório **público** no GitHub (ex.: `museu-noticias`).
2. Clonar nas duas máquinas.
3. Criar o `.gitignore` incluindo: `target/`, arquivos da IDE, **`config/db.properties`** (o arquivo real com a senha do banco) e a pasta de imagens enviadas pelo usuário, se for o caso.
4. Subir a estrutura inicial na branch `main`.

### 5.3 Fluxo de Git

- Branches por funcionalidade: `feature/login`, `feature/noticias`, `feature/feed` etc.
- Commits pequenos e frequentes, com mensagens claras (`Adiciona login com verificação de hash`).
- Integrar em `main` via Pull Request com revisão da colega (ajuda a cumprir a revisão cruzada).
- Nunca commitar senha do banco.

### 5.4 Projeto Maven

O `pom.xml` precisa de, no mínimo:

- Dependências JavaFX (`javafx-controls`, `javafx-fxml`)
- Driver JDBC do MySQL (`mysql-connector-j`)
- Biblioteca de hash de senha (por exemplo BCrypt; confirmem a versão atual no Maven Central)
- Plugin para executar JavaFX via Maven (`javafx-maven-plugin`), para que o README possa dizer apenas `mvn javafx:run`

**Como validar:** `mvn clean compile` passa e `mvn javafx:run` abre uma janela vazia.

### 5.5 Configuração do banco fora do código

- Criar `config/db.properties.example` com chaves de exemplo (url, usuário, senha) e **valores fictícios**.
- Cada integrante copia para `config/db.properties` e preenche com os dados da própria máquina.
- Uma classe utilitária de conexão lê esse arquivo e fornece a `Connection`. Se o arquivo não existir, mostrar mensagem clara (e não um erro enigmático).

---

## 6. Arquitetura

### 6.1 Camadas

```
View (FXML + CSS)  ->  Controller  ->  Service  ->  DAO  ->  MySQL
                         (tela)      (regras)    (SQL/JDBC)
```

| Camada | Responsabilidade | Não deve fazer |
|---|---|---|
| **view** | Telas `.fxml` e CSS | Lógica |
| **controller** | Ler campos, chamar service, exibir resultado e erros, navegar | SQL, regra de negócio |
| **service** | Regras (validar, checar permissão, impedir inativo de logar) | Mexer em componentes JavaFX |
| **dao** | SQL com `PreparedStatement`, mapear `ResultSet` para objetos | Regra de negócio |
| **model** | Classes de domínio e enums | Acesso a banco |
| **util** | Conexão, hash de senha, sessão, navegação entre telas | |

### 6.2 Estrutura de pastas sugerida

```
museu-noticias/
├── pom.xml
├── README.md
├── PLANEJAMENTO.md
├── .gitignore
├── config/
│   └── db.properties.example
├── sql/
│   ├── 01_criacao_tabelas.sql
│   └── 02_carga_inicial.sql
├── docs/                  (ERS, diagrama ER, modelo lógico, protótipos)
└── src/main/
    ├── java/br/.../museu/
    │   ├── Main.java
    │   ├── model/
    │   ├── dao/
    │   ├── service/
    │   ├── controller/
    │   └── util/
    └── resources/
        ├── view/          (.fxml)
        ├── css/
        └── img/
```

### 6.3 Onde mostrar cada conceito de POO

| Conceito | Onde aplicar (decidam e registrem aqui) |
|---|---|
| Encapsulamento | Todos os models: atributos privados, getters/setters, validação nos setters quando fizer sentido |
| Herança / classe abstrata | Ex.: classe abstrata para entidades com `id`, ou hierarquia de usuário por perfil. **Decisão:** ___ |
| Interface | Ex.: contrato genérico de DAO implementado por cada DAO. **Decisão:** ___ |
| Polimorfismo | Ex.: comportamento/menu diferente conforme o perfil. **Decisão:** ___ |
| Enum | Situação da notícia e perfil de acesso |

> Para cada decisão, anotem **por que** foi tomada. É exatamente o que costuma ser perguntado na arguição.

---

## 7. Modelagem do banco (conceitual)

Banco próprio do módulo. As tabelas abaixo são a base; ajustem nomes e tipos na Fase 1 e documentem no diagrama ER e no modelo lógico.

### Tabela `usuario`
Campos: identificador, nome, e-mail (**único**), senha (**hash**), perfil (administrador/editor/leitor), ativo (sim/não), data de cadastro.

### Tabela `categoria`
Campos: identificador, nome (**único**), descrição opcional, ativa (sim/não) opcional.

### Tabela `noticia`
Campos: identificador, título, resumo, texto, caminho da imagem de capa, **FK categoria**, **FK autor (usuário)**, situação (rascunho/publicada/arquivada), destaque (sim/não), data de criação, data de publicação (preenchida ao publicar).

### Relacionamentos

- Um usuário (editor/admin) **escreve** muitas notícias (1:N)
- Uma categoria **classifica** muitas notícias (1:N)

### Decisões a tomar e registrar

- Como guardar a capa: **caminho do arquivo** (recomendado, mais simples que BLOB)
- Excluir categoria que tem notícias: bloquear ou desativar? **Decisão:** ___
- Excluir usuário que tem notícias: preferir **desativar** em vez de excluir
- Perfil como coluna de texto/enum ou tabela própria? **Decisão:** ___

### Scripts SQL (entregável 4)

- `01_criacao_tabelas.sql`: criação do banco e das tabelas, com chaves, `UNIQUE` e `NOT NULL` coerentes
- `02_carga_inicial.sql`: usuários de teste (um por perfil), todas as categorias exemplo (exposições, eventos, acervo, comunidade, oficinas), e algumas notícias de exemplo em situações variadas (publicadas, rascunho, arquivada, ao menos uma em destaque)
- As senhas dos usuários de teste precisam estar **já em hash** na carga. Gerem o hash com um pequeno trecho de código do próprio projeto e usem o resultado no script. Documentem no README as credenciais de teste.

---

## 8. Requisitos

### 8.1 Requisitos funcionais

| ID | Requisito | Perfil |
|---|---|---|
| RF01 | Cadastrar usuário (nome, e-mail, senha, perfil de acesso); autocadastro cria perfil **leitor** | Visitante |
| RF02 | Realizar login com e-mail e senha | Todos |
| RF03 | Realizar logout | Todos |
| RF04 | Editar os próprios dados (nome, e-mail, senha) | Todos |
| RF05 | Listar usuários | Admin |
| RF06 | Alterar perfil de um usuário | Admin |
| RF07 | Ativar/desativar usuário | Admin |
| RF08 | Cadastrar, editar e listar categorias | Admin |
| RF09 | Cadastrar notícia (título, resumo, texto, capa, categoria) como rascunho | Editor |
| RF10 | Editar notícia | Editor |
| RF11 | Publicar notícia (registra data de publicação) | Editor |
| RF12 | Arquivar notícia | Editor |
| RF13 | Marcar/desmarcar notícia como destaque | Editor |
| RF14 | Listar o feed (somente publicadas, da mais recente para a mais antiga) | Todos logados |
| RF15 | Filtrar o feed por categoria | Todos logados |
| RF16 | Buscar no feed por palavra-chave | Todos logados |
| RF17 | Visualizar notícia completa | Todos logados |
| RF18 | Exibir destaques no topo do feed | Todos logados |
| RF19 | Criar administrador inicial via código/carga | Sistema |

### 8.2 Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | Senhas com hash |
| RNF02 | Acesso ao banco só com `PreparedStatement` |
| RNF03 | Credenciais fora do código-fonte |
| RNF04 | Arquitetura em camadas (manutenção e escalabilidade) |
| RNF05 | Interface intuitiva e consistente, com mensagens de erro compreensíveis |
| RNF06 | Execução multiplataforma com Java e Maven |
| RNF07 | Controle de acesso por perfil em **todas** as telas e ações |
| RNF08 | Documentação (README) suficiente para outra pessoa rodar do zero |

### 8.3 Casos de uso (para o diagrama e a ERS)

UC01 Cadastrar-se · UC02 Fazer login · UC03 Fazer logout · UC04 Editar meus dados · UC05 Gerenciar usuários · UC06 Gerenciar categorias · UC07 Cadastrar/editar notícia · UC08 Publicar/arquivar notícia · UC09 Marcar destaque · UC10 Consultar feed · UC11 Filtrar e buscar · UC12 Ler notícia completa

Para cada caso de uso, descrever: ator, pré-condição, fluxo principal, fluxos alternativos e pós-condição.

---

## 9. Detalhamento das tarefas

Formato: **Responsável · O que fazer · Como fazer · Pronto quando**.

### T1. Infraestrutura e conexão (A + B, Dia 1)

- **O que:** projeto Maven rodando, conexão com o banco, scripts iniciais executados.
- **Como:**
  1. Criar o projeto com a estrutura de pacotes da seção 6.2.
  2. Configurar o `pom.xml` (seção 5.4).
  3. Criar a classe `Main` que abre uma janela simples.
  4. Criar `db.properties.example` e a classe utilitária de conexão que lê o arquivo.
  5. Escrever `01_criacao_tabelas.sql` e executar no MySQL.
- **Pronto quando:** `mvn javafx:run` abre a janela e um teste simples de conexão retorna sucesso nas duas máquinas.

### T2. Models e enums (A + B, Dia 1)

- **O que:** classes de domínio `Usuario`, `Categoria`, `Noticia` e enums de perfil e situação.
- **Como:** atributos privados, construtores, getters/setters, `toString`/`equals` quando úteis. Pensar em hierarquia/abstração conforme a decisão da seção 6.3.
- **Pronto quando:** as classes compilam e refletem exatamente as tabelas.

### T3. Segurança e sessão (A, Dia 2)

- **O que:** hash de senha, verificação, sessão do usuário logado.
- **Como:**
  1. Classe utilitária de hash usando a biblioteca escolhida: um método para gerar hash e outro para verificar uma senha contra o hash.
  2. Classe de sessão (guarda o usuário logado enquanto o app está aberto), com métodos para iniciar, encerrar e consultar o usuário atual e seu perfil.
  3. Nunca registrar senha em log.
- **Pronto quando:** a senha no banco é ilegível e a verificação aceita a correta e rejeita a errada.

### T4. Usuário: DAO e service (A, Dia 2)

- **O que:** persistência e regras de usuário.
- **Como:**
  - **DAO:** inserir, atualizar, buscar por e-mail, buscar por id, listar, ativar/desativar, tudo com `PreparedStatement`.
  - **Service:** validar campos (nome obrigatório, e-mail em formato válido e não duplicado, senha com tamanho mínimo); no login, rejeitar usuário inexistente, senha errada **e usuário inativo**; usar mensagem genérica para credenciais inválidas (não dizer qual campo errou).
  - Regras do admin: não pode desativar a si mesmo; sempre deve existir ao menos um admin ativo.
- **Pronto quando:** cadastro e login funcionam via código de teste, inclusive os casos de erro.

### T5. Telas de login, cadastro e meus dados (A, Dia 2)

- **O que:** telas e controllers.
- **Como:** desenhar no Scene Builder, ligar `fx:id` e métodos de ação no controller; o controller só chama o service e exibe o resultado. Após o login, navegar para a tela principal conforme o perfil.
- **Pronto quando:** dá para se cadastrar, logar, deslogar e editar os próprios dados pela interface.

### T6. Navegação e controle de acesso por perfil (A, Dia 2–3)

- **O que:** menu/telas exibidos de acordo com o perfil e proteção contra acesso indevido.
- **Como:** uma classe utilitária de navegação que troca a cena/conteúdo; ao abrir cada tela, o controller (ou o service) confere o perfil da sessão. **Não basta esconder botão**: a ação também deve ser bloqueada na camada de service.
- **Pronto quando:** leitor não consegue chegar a telas de editor/admin e uma tentativa direta é recusada.

### T7. Gestão de usuários pelo administrador (A, Dia 4)

- **O que:** tela com tabela de usuários, alterar perfil, ativar/desativar.
- **Como:** `TableView` alimentado pelo DAO via service; botões que chamam as regras da T4.
- **Pronto quando:** admin cria um editor, desativa e reativa usuários e o usuário desativado não consegue logar.

### T8. Categorias (B, Dia 3)

- **O que:** CRUD de categorias (admin).
- **Como:** DAO + service (nome obrigatório e único) + tela com tabela e formulário. Definir o que ocorre ao remover categoria em uso (decisão da seção 7).
- **Pronto quando:** admin cria, edita e lista categorias; carga inicial já traz as padrão.

### T9. Notícias: DAO e service (B, Dia 3)

- **O que:** persistência e regras de notícia.
- **Como:**
  - **DAO:** inserir, atualizar, buscar por id, listar por situação, listar publicadas (ordenadas por data de publicação decrescente), filtrar por categoria, buscar por palavra-chave (título, resumo e texto), marcar destaque.
  - **Busca por palavra-chave:** usar `LIKE` com o termo passado **como parâmetro** do `PreparedStatement` (o `%` entra no valor do parâmetro, nunca concatenado no SQL).
  - **Service:** campos obrigatórios; ao publicar, registrar a data de publicação; só o editor/admin pode criar, editar, publicar, arquivar ou destacar; o autor vem da sessão (não do formulário).
  - Definir a regra para edição de notícia já publicada (pode editar? volta a rascunho?) e documentar.
- **Pronto quando:** todas as operações funcionam e o feed retorna só as publicadas, na ordem certa.

### T10. Imagem de capa (B, Dia 3)

- **O que:** escolher uma imagem e exibi-la.
- **Como:**
  1. Usar o seletor de arquivos do JavaFX (`FileChooser`) restrito a formatos de imagem.
  2. Copiar o arquivo escolhido para uma pasta do projeto (ex.: `uploads/`) com um nome único, evitando colisão.
  3. Guardar no banco apenas o **caminho relativo**.
  4. Exibir com `ImageView`, tratando o caso de capa ausente ou arquivo faltando (imagem padrão).
- **Pronto quando:** a capa aparece no cadastro, no card do feed e no detalhe.

### T11. Telas de notícias do editor (B, Dia 3)

- **O que:** lista das minhas notícias (com situação) e formulário de cadastro/edição.
- **Como:** combo de categoria alimentado pelo banco, campo de texto longo (`TextArea`), seletor de capa, botões "Salvar rascunho", "Publicar", "Arquivar", e opção de destaque.
- **Pronto quando:** o editor faz o ciclo rascunho → publicada → arquivada.

### T12. Feed (B, Dia 4)

- **O que:** tela principal de leitura.
- **Como:**
  - Cards com capa, título, resumo, categoria e data; destaques em uma área no topo.
  - Filtro por categoria (combo, com opção "Todas") e campo de busca; ao filtrar/buscar, recarregar via DAO.
  - Ao clicar em um card, abrir o **detalhe** com texto completo.
  - Tratar lista vazia ("Nenhuma notícia encontrada").
  - Pensar em como evitar carregar tudo de uma vez se a lista crescer (paginação ou limite) e, se não der tempo, registrar como melhoria futura no relatório.
- **Pronto quando:** feed correto para qualquer perfil, com filtro, busca, destaque e detalhe.

### T13. Validações e tratamento de erros (A + B, Dia 5)

- Campos vazios, e-mail inválido, e-mail duplicado, senha curta, banco indisponível.
- Mensagens ao usuário via `Alert` ou rótulo de erro; **nunca** mostrar stack trace na tela.
- Fechar corretamente conexões/recursos (`try-with-resources`).

### T14. Interface e estilo (A + B, Dia 5)

- Aqui o uso de IA é **permitido** para layout, `.fxml` e CSS.
- Consistência de cores, fontes e espaçamento; identidade visual coerente com um museu de cultura afro-brasileira.
- Conferir se todas as telas cabem em resoluções comuns e se os campos têm rótulos claros.

### T15. Revisão cruzada (A + B, Dia 5)

- Cada um apresenta ao outro o próprio código linha por linha: fluxo de uma tela até o banco e de volta.
- Lista de perguntas para treinar: ver seção 12.

### T16. README, relatório e entrega (A + B, Dia 6)

- Ver seções 10 e 11.

---

## 10. README (obrigatório)

O README deve permitir que um desconhecido rode o projeto sozinho. Conteúdo:

1. Nome e descrição do projeto
2. Equipe
3. Tecnologias e versões (Java, Maven, MySQL, JavaFX)
4. **Pré-requisitos**
5. **Preparação do banco:** como criar o banco, executar `01_criacao_tabelas.sql` e `02_carga_inicial.sql`
6. **Configuração:** copiar `config/db.properties.example` para `config/db.properties` e preencher
7. **Como executar:** comando Maven
8. **Usuários de teste** (e-mail e senha de cada perfil)
9. Estrutura do projeto (resumo das pastas/pacotes)
10. Funcionalidades implementadas
11. Prints das telas (opcional, mas ajuda)

**Teste final:** clonar o repositório em uma pasta nova (ou outra máquina) e seguir **somente** o README. Se algo falhar, o README está incompleto.

---

## 11. Relatório final (0,5 ponto)

- [ ] Identificação do grupo (nomes, disciplina, professor, semestre)
- [ ] Atividades de cada integrante (específicas, não genéricas)
- [ ] Link do repositório GitHub
- [ ] Conclusões (o que foi entregue, o que aprenderam, melhorias futuras)
- [ ] Dificuldades encontradas e como foram superadas

Dica: vão anotando dificuldades e decisões em um arquivo ao longo dos dias; o relatório sai quase pronto.

---

## 12. Apresentação (2,0 pontos)

### Roteiro sugerido (ajustar ao tempo disponível)

1. Contextualização rápida do museu e do problema (30 s)
2. Arquitetura em camadas e decisões de POO (1–2 min)
3. **Demonstração de ponta a ponta:**
   1. Visitante se cadastra como leitor
   2. Admin faz login, cria um editor, gerencia uma categoria
   3. Editor faz login, cria rascunho com capa, publica e marca destaque
   4. Leitor faz login e vê a notícia no feed (destaque no topo), filtra por categoria, busca por palavra e abre o detalhe
   5. Admin desativa um usuário e a tentativa de login é recusada
4. Banco de dados: tabelas, relacionamentos, hash da senha no banco
5. Conclusões e dificuldades

Os dois devem falar e **alternar** a demonstração.

### Perguntas para treinar (cada um responde sobre o código do outro)

- Onde e como a senha é protegida? Por que hash e não criptografia?
- O que é `PreparedStatement` e que ataque ele evita? Mostre um exemplo no seu código.
- Como funciona a busca por palavra-chave sem concatenar no SQL?
- Por que o controller não contém SQL? O que acontece se eu mover a regra para o controller?
- Onde estão encapsulamento, herança/interface e polimorfismo no projeto? Por que essas escolhas?
- Como a aplicação garante que um leitor não publique notícia?
- O que impede um usuário inativo de entrar?
- Como a imagem de capa é guardada e exibida?
- Como o feed ordena e como os destaques aparecem no topo?
- Como as credenciais do banco ficam fora do código?
- O que mudaria para escalar (paginação, índices, etc.)?

### Plano B para a demonstração

- [ ] Banco já populado com a carga inicial e testado no computador que será usado
- [ ] Projeto aberto e executando antes da vez do grupo
- [ ] Usuários de teste anotados
- [ ] Cópia do projeto e do dump do banco em pen drive/nuvem
- [ ] Prints das telas caso algo falhe

---

## 13. Roteiro de testes manuais (rodar no Dia 5 e de novo no Dia 6)

| # | Teste | Resultado esperado |
|---|---|---|
| 1 | Cadastro com e-mail novo | Cria usuário leitor |
| 2 | Cadastro com e-mail já usado | Mensagem de erro, nada gravado |
| 3 | Login com senha errada | Recusado com mensagem genérica |
| 4 | Login de usuário inativo | Recusado |
| 5 | Conferir tabela de usuários no banco | Senha em hash |
| 6 | Leitor tenta acessar telas de editor/admin | Bloqueado |
| 7 | Editor cria notícia em rascunho | Não aparece no feed |
| 8 | Editor publica | Aparece no feed, com data de publicação |
| 9 | Editor arquiva | Some do feed |
| 10 | Marcar destaque | Aparece no topo do feed |
| 11 | Duas notícias publicadas em datas diferentes | Mais recente primeiro |
| 12 | Filtro por categoria | Só da categoria escolhida |
| 13 | Busca por palavra do título, do resumo e do texto | Encontra |
| 14 | Busca com aspas/`'` e `%` no termo | Não quebra, não retorna lixo (prova do `PreparedStatement`) |
| 15 | Feed sem resultados | Mensagem amigável |
| 16 | Notícia sem capa | Imagem padrão |
| 17 | Admin tenta desativar a si mesmo | Bloqueado |
| 18 | Banco desligado | Mensagem amigável, sem travar |
| 19 | Clonar repo limpo e seguir o README | Funciona |

---

## 14. Checklist final de entrega

### Repositório
- [ ] Público e acessível sem login
- [ ] Código-fonte, `pom.xml`, `.fxml`, scripts SQL, README
- [ ] `config/db.properties.example` presente e `config/db.properties` **fora** do repositório
- [ ] Nenhuma senha real em lugar nenhum do histórico
- [ ] Commits dos dois integrantes visíveis

### Funcional
- [ ] Cadastro, login, logout, edição dos dados, perfis
- [ ] Admin gerencia usuários e categorias
- [ ] Editor cria, edita, publica, arquiva e destaca
- [ ] Feed completo (ordem, filtro, busca, detalhe, destaque)

### Documentos (Fase 1)
- [ ] ERS com requisitos funcionais, não funcionais e casos de uso
- [ ] Diagrama entidade-relacionamento e modelo lógico
- [ ] Protótipo das telas

### Apresentação
- [ ] Demonstração ensaiada (cronometrada)
- [ ] Os dois sabem explicar **todo** o código
- [ ] Relatório pronto

---

## 15. Riscos e como evitar

| Risco | Prevenção |
|---|---|
| Configuração do JavaFX/Maven não rodar em uma das máquinas | Resolver no Dia 1; mesmas versões de JDK |
| Atraso em notícias/feed | Priorizar obrigatório; cortar extras |
| Banco diferente entre as máquinas | Sempre recriar pelos scripts SQL |
| Conflitos de Git | Branches por funcionalidade; PRs pequenos |
| Um integrante não dominar o código do outro | Revisão cruzada no Dia 5 |
| Falha na demonstração | Plano B (seção 12) |
| Uso indevido de IA | Código de Java/JDBC escrito pela dupla; IA só em layout, FXML e CSS |

---

## 16. Registro de decisões

Preencham ao longo do projeto (útil para o relatório e para a arguição).

| Data | Decisão | Motivo | Quem |
|---|---|---|---|
| | | | |
| | | | |
