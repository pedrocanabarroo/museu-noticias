# Documento de Especificação de Requisitos de Software (ERS)

**Instituição:** Universidade Franciscana (UFN) — Área de Ciências Tecnológicas  
**Curso:** Sistemas de Informação  
**Disciplina:** Laboratório de Desenvolvimento de Software (2026/2)  
**Equipe:** Camille da Silva Rodrigues e Pedro Canabarro  
**Professor:** Ricardo Frohlich da Silva  
**Projeto:** Módulo de Notícias do Museu Treze de Maio  

---

## 1. Visão Geral e Perfis de Acesso

O módulo de gerenciamento e publicação de notícias do **Museu Treze de Maio** tem como objetivo permitir que a equipe do museu cadastre, edite e publique notícias sobre exposições, eventos, oficinas, novas aquisições do acervo e atividades com a comunidade, enquanto os usuários cadastrados acompanham as publicações por meio de um feed organizado e filtrável.

O sistema conta com banco de dados MySQL próprio (`museu_noticias`) e possui três perfis de acesso controlados pela coluna `perfil` da tabela `usuario` (e aplicados tanto na interface gráfica quanto na camada de regras de negócio):

- **Administrador:** possui acesso irrestrito ao sistema, podendo gerenciar usuários (cadastrar com qualquer perfil, alterar perfis de outros usuários e ativar/desativar contas), gerenciar categorias (cadastrar, editar e ativar/desativar) e executar todo o fluxo editorial de notícias, além de acessar o feed e editar os próprios dados.
- **Editor:** integrante da equipe do museu responsável por cadastrar, editar, publicar, arquivar e marcar/desmarcar notícias publicadas como destaque, além de acompanhar o feed e editar os próprios dados. Não possui acesso à gestão de usuários nem à gestão de categorias.
- **Leitor:** membro da comunidade ou pesquisador com permissão de leitura das notícias com situação `PUBLICADA` no feed, podendo filtrar por categoria, pesquisar por palavra-chave, visualizar destaques, ler a notícia completa e editar os próprios dados cadastrais.

---

## 2. Requisitos Funcionais (RF)

| ID | Requisito | Perfil |
|---|---|---|
| **RF 01** | Cadastrar usuário (nome, e-mail, senha e perfil de acesso). O autocadastro público cria automaticamente o perfil `Leitor`; o Administrador pode cadastrar usuários com qualquer perfil. | Visitante e Administrador |
| **RF 02** | Realizar login com e-mail e senha. | Administrador, Editor e Leitor |
| **RF 03** | Realizar logout, encerrando a sessão atual. | Administrador, Editor e Leitor |
| **RF 04** | Editar os próprios dados cadastrais (nome, e-mail e senha opcional com confirmação). | Administrador, Editor e Leitor |
| **RF 05** | Listar todos os usuários cadastrados. | Administrador |
| **RF 06** | Alterar o perfil de acesso de outros usuários. | Administrador |
| **RF 07** | Ativar ou desativar outros usuários. | Administrador |
| **RF 08** | Cadastrar, editar, listar e ativar/desativar categorias. | Administrador |
| **RF 09** | Cadastrar notícia (título, resumo, texto, imagem de capa opcional, categoria, data de publicação e situação, iniciando por padrão como rascunho). | Administrador e Editor |
| **RF 10** | Editar notícia existente. | Administrador e Editor |
| **RF 11** | Publicar notícia, registrando a data de publicação. | Administrador e Editor |
| **RF 12** | Arquivar notícia, retirando-a do feed e removendo o status de destaque, caso ativo. | Administrador e Editor |
| **RF 13** | Marcar/desmarcar notícia publicada como destaque. | Administrador e Editor |
| **RF 14** | Listar o feed contendo somente notícias publicadas, da mais recente para a mais antiga. | Administrador, Editor e Leitor |
| **RF 15** | Filtrar o feed por categoria. | Administrador, Editor e Leitor |
| **RF 16** | Buscar no feed por palavra-chave (no título, resumo e texto). | Administrador, Editor e Leitor |
| **RF 17** | Visualizar notícia completa (capa, categoria, data/hora, autor, título, resumo e texto integral). | Administrador, Editor e Leitor |
| **RF 18** | Exibir notícias marcadas como destaque no topo do feed. | Administrador, Editor e Leitor |
| **RF 19** | Disponibilizar administrador inicial via script de carga inicial do banco de dados (`02_carga_inicial.sql`). | Sistema |

---

## 3. Requisitos Não Funcionais (RNF)

| ID | Categoria | Requisito |
|---|---|---|
| **RNF 01** | Segurança | Senhas armazenadas exclusivamente com hash seguro (BCrypt com salt aleatório), nunca em texto puro. |
| **RNF 02** | Banco de Dados / Segurança | Acesso ao MySQL realizado exclusivamente via JDBC com `PreparedStatement`, prevenindo SQL Injection (inclusive nas buscas com `LIKE`). |
| **RNF 03** | Segurança / Configuração | Credenciais de acesso ao banco mantidas fora do código-fonte em `config/db.properties` (ignorado pelo Git), acompanhado de `config/db.properties.example`. |
| **RNF 04** | Arquitetura | Arquitetura em camadas (`view`, `controller`, `service`, `dao`, `model`, `util`) aplicando POO (encapsulamento, herança com `Entidade` abstrata, interface genérica `CrudDao<T>` e enums com comportamento). |
| **RNF 05** | Usabilidade | Interface gráfica em JavaFX intuitiva, responsiva (abertura maximizada e suporte à tela cheia via `F11`) e com mensagens de validação e erro compreensíveis. |
| **RNF 06** | Portabilidade | Sistema desenvolvido exclusivamente em Java com gerenciamento de dependências via Maven (`pom.xml`). |
| **RNF 07** | Segurança / Autorização | Controle de acesso por perfil aplicado em todas as telas e validado na camada de regras de negócio (`service`). |
| **RNF 08** | Documentação | Repositório público no GitHub com código-fonte, `pom.xml`, telas `.fxml`, scripts SQL e `README.md` suficiente para configuração e execução do zero. |

---

## 4. Casos de Uso

### UC 01 – Cadastrar-se
- **Ator:** Visitante
- **Pré-condição:** O visitante não possui conta cadastrada e acessa a tela de cadastro a partir da tela inicial.
- **Fluxo Principal:** O visitante informa nome, e-mail e senha. O sistema valida os campos obrigatórios, verifica o formato do e-mail e o tamanho mínimo da senha (6 caracteres), confirma que o e-mail ainda não está cadastrado, gera o hash BCrypt da senha, atribui automaticamente o perfil `Leitor`, a situação ativa e a data de cadastro atual. Em seguida, grava o usuário no banco de dados, exibe uma mensagem de confirmação e retorna à tela inicial.
- **Fluxos Alternativos:** Caso algum campo obrigatório esteja vazio, o e-mail tenha formato inválido ou a senha tenha menos de 6 caracteres, o sistema bloqueia o envio e exibe um aviso orientando a correção. Se o e-mail já estiver em uso, o sistema impede o cadastro e informa que já existe um usuário com aquele endereço.
- **Pós-condição:** Um novo usuário com perfil `Leitor` e situação ativa é registrado no banco de dados, apto a realizar login.

### UC 02 – Fazer login
- **Ator:** Administrador, Editor e Leitor
- **Pré-condição:** O usuário possui uma conta previamente cadastrada no sistema.
- **Fluxo Principal:** O usuário informa e-mail e senha na tela de login. O sistema busca o usuário pelo e-mail informado, compara a senha digitada com o hash BCrypt armazenado no banco de dados, verifica se a conta está ativa, inicia a sessão do usuário e redireciona para o menu principal exibindo apenas as opções permitidas ao seu perfil.
- **Fluxos Alternativos:** Caso o e-mail não exista ou a senha esteja incorreta, o sistema exibe a mensagem genérica *"E-mail ou senha inválidos."*. Se a conta estiver desativada, o sistema bloqueia o acesso e informa que o usuário está desativado.
- **Pós-condição:** O usuário é autenticado e tem acesso às funcionalidades autorizadas ao seu perfil.

### UC 03 – Fazer logout
- **Ator:** Administrador, Editor e Leitor
- **Pré-condição:** O usuário está autenticado em uma sessão ativa no sistema.
- **Fluxo Principal:** O usuário aciona o botão **"Sair (Logout)"** no menu principal. O sistema encerra a sessão atual, remove a referência do usuário logado em memória e retorna à tela inicial.
- **Fluxos Alternativos:** Não se aplica (o encerramento é imediato; caso o usuário deseje voltar ao sistema, pode realizar um novo login pela tela inicial).
- **Pós-condição:** A sessão é encerrada e nenhuma tela restrita pode ser acessada sem nova autenticação.

### UC 04 – Editar meus dados
- **Ator:** Administrador, Editor e Leitor
- **Pré-condição:** O usuário está autenticado no sistema.
- **Fluxo Principal:** O usuário acessa a tela **"Meu Perfil"** pelo menu principal. O sistema exibe seu perfil de acesso (somente leitura) e carrega seu nome e e-mail atuais. O usuário altera nome, e-mail e/ou informa uma nova senha e confirmação. O sistema valida os campos, gera um novo hash BCrypt caso uma nova senha tenha sido informada, atualiza o registro no banco de dados, atualiza os dados da sessão e exibe uma mensagem de confirmação.
- **Fluxos Alternativos:** Caso algum campo obrigatório esteja em branco ou o e-mail seja inválido, o sistema bloqueia a gravação e exibe aviso. Se o e-mail já pertencer a outro usuário, a atualização é recusada. Se a nova senha tiver menos de 6 caracteres ou divergir da confirmação, o sistema exibe aviso e impede o salvamento.
- **Pós-condição:** Os dados cadastrais do próprio usuário são atualizados no banco de dados e refletidos na sessão ativa.

### UC 05 – Gerenciar usuários
- **Ator:** Administrador
- **Pré-condição:** O usuário está autenticado com o perfil `Administrador`.
- **Fluxo Principal:** O administrador acessa **"Gerenciar Usuários"** pelo menu principal, visualizando a tabela com todos os usuários cadastrados (nome, e-mail, perfil e situação ativa). Ao selecionar um usuário, o sistema preenche o seletor de perfil com o perfil atual, permitindo alterar o perfil de acesso ou ativar/desativar a conta, além de oferecer o botão **"Novo Usuário"** para cadastrar usuários com qualquer perfil. O sistema valida as regras, persiste no banco, atualiza a tabela e exibe mensagem de confirmação.
- **Fluxos Alternativos:** Caso o administrador tente desativar ou alterar o próprio perfil, o sistema bloqueia a operação para garantir que sempre exista ao menos um administrador ativo. Se o perfil escolhido for igual ao atual ou nenhum usuário estiver selecionado, o sistema exibe um aviso. No cadastro manual, se o e-mail já existir, o sistema impede a duplicidade.
- **Pós-condição:** Os cadastros, perfis e estados de ativação dos usuários ficam atualizados no banco de dados.

### UC 06 – Gerenciar categorias
- **Ator:** Administrador
- **Pré-condição:** O usuário está autenticado com o perfil `Administrador`.
- **Fluxo Principal:** O administrador acessa **"Cadastrar Categoria"** ou **"Gerenciar Categorias"** pelo menu principal. Na tela de cadastro/edição, informa nome (obrigatório), descrição (opcional) e situação (ativa/inativa). Na listagem, pode abrir uma categoria existente para edição ou alternar seu status entre ativa e inativa. O sistema valida os dados, salva no banco e atualiza a listagem.
- **Fluxos Alternativos:** Caso o nome da categoria esteja vazio, ultrapasse o limite de caracteres ou já exista outra categoria com o mesmo nome, o sistema bloqueia a operação e exibe aviso. Para preservar a integridade referencial das notícias já vinculadas, o sistema não exclui categorias fisicamente, permitindo desativá-las para que deixem de aparecer na criação de novas notícias.
- **Pós-condição:** As categorias ficam cadastradas, atualizadas ou ativadas/desativadas no banco de dados.

### UC 07 – Cadastrar/editar notícia
- **Ator:** Administrador e Editor
- **Pré-condição:** O usuário está autenticado com perfil `Editor` ou `Administrador` e existe ao menos uma categoria ativa cadastrada.
- **Fluxo Principal:** O usuário acessa a tela de **Cadastro/Edição de Notícia**. O campo autor é preenchido automaticamente com o usuário logado (somente leitura) e a situação inicia por padrão como `Rascunho`. O usuário informa título, resumo, conteúdo, categoria, imagem de capa opcional (copiada para `uploads/` com nome único), data de publicação opcional, situação e destaque. Na edição, os dados atuais são carregados (preservando o autor original). O sistema valida os campos, persiste no banco e exibe mensagem de sucesso.
- **Fluxos Alternativos:** Caso algum campo obrigatório esteja ausente, o título ou resumo exceda o limite de caracteres, a imagem seja inválida (formato não suportado ou maior que 5 MB), a data de publicação esteja no futuro ou tente-se marcar destaque em notícia não publicada, o sistema bloqueia o salvamento e exibe aviso. Ao acionar **"Limpar"** ou **"Voltar"**, o formulário é restaurado/fechado sem gravar alterações pendentes.
- **Pós-condição:** A notícia é criada ou atualizada no banco de dados, vinculada ao autor e à categoria escolhida.

### UC 08 – Publicar/arquivar notícia
- **Ator:** Administrador e Editor
- **Pré-condição:** O usuário está autenticado com perfil `Editor` ou `Administrador` e existe ao menos uma notícia cadastrada.
- **Fluxo Principal:** Na tela **"Gerenciar Notícias"**, o usuário seleciona uma notícia. Para publicar, abre a edição e define a situação como `Publicada`; o sistema registra a data de publicação atual (caso não informada) e salva no banco. Para arquivar, aciona o botão **"Arquivar"** (ou altera a situação para `Arquivada` na edição) e confirma a ação; o sistema altera a situação para `Arquivada`, remove o status de destaque caso esteja ativo, salva no banco e atualiza a tabela.
- **Fluxos Alternativos:** Se nenhuma notícia estiver selecionada, o sistema exibe aviso. Caso a notícia já esteja arquivada, o sistema informa que ela já se encontra nessa situação. Caso a data informada para publicação seja futura ou falte campo obrigatório, o sistema bloqueia a gravação e solicita correção.
- **Pós-condição:** A notícia passa a ser exibida no feed (quando publicada) ou deixa de figurar no feed e nos destaques (quando arquivada).

### UC 09 – Marcar destaque
- **Ator:** Administrador e Editor
- **Pré-condição:** O usuário está autenticado com perfil `Editor` ou `Administrador` e a notícia selecionada está com a situação `Publicada`.
- **Fluxo Principal:** O usuário seleciona uma notícia publicada na tela **"Gerenciar Notícias"** e aciona **"Alternar Destaque"** (ou marca/desmarca a caixa de destaque na edição). O sistema atualiza o status de destaque no banco de dados e recarrega a tabela refletindo a mudança.
- **Fluxos Alternativos:** Caso o usuário tente marcar como destaque uma notícia que esteja em `Rascunho` ou `Arquivada`, o sistema bloqueia a operação e informa que apenas notícias publicadas podem ser marcadas como destaque.
- **Pós-condição:** O status de destaque é atualizado no banco de dados, passando a destacar (ou remover do topo) a notícia no feed.

### UC 10 – Consultar feed
- **Ator:** Administrador, Editor e Leitor
- **Pré-condição:** O usuário está autenticado no sistema.
- **Fluxo Principal:** O usuário acessa **"Feed de Notícias"** pelo menu principal. O sistema consulta no banco todas as notícias com situação `PUBLICADA`, ordenadas da data de publicação mais recente para a mais antiga. Em seguida, exibe no topo a seção **Destaques** (para as notícias marcadas como destaque) e, abaixo, a seção **Mais recentes**, exibindo em cada cartão a imagem de capa (ou a logo oficial do museu como padrão), título, resumo, categoria, data e autor.
- **Fluxos Alternativos:** Caso não haja nenhuma notícia publicada, o sistema exibe a mensagem *"Nenhuma notícia encontrada."*.
- **Pós-condição:** O usuário visualiza o feed atualizado com as notícias publicadas do museu.

### UC 11 – Filtrar e buscar
- **Ator:** Administrador, Editor e Leitor
- **Pré-condição:** O usuário está autenticado e na tela do Feed de Notícias.
- **Fluxo Principal:** O usuário seleciona uma categoria no filtro e/ou digita uma palavra-chave no campo de busca e aciona **"Buscar"** (ou pressiona Enter). O sistema executa a consulta com `PreparedStatement` considerando apenas notícias publicadas cujo título, resumo ou texto contenham o termo pesquisado e/ou pertençam à categoria selecionada, preservando a ordenação cronológica e os destaques no topo.
- **Fluxos Alternativos:** Caso nenhum registro corresponda aos critérios, o sistema exibe *"Nenhuma notícia encontrada."*. Ao escolher **"Todas as categorias"** e limpar o campo de busca, o feed completo é restaurado. Caracteres especiais como `'`, `%` e `_` são tratados como texto comum sem comprometer a consulta.
- **Pós-condição:** O feed exibe o subconjunto filtrado das notícias publicadas conforme os critérios informados.

### UC 12 – Ler notícia completa
- **Ator:** Administrador, Editor e Leitor
- **Pré-condição:** O usuário está autenticado e visualizando o Feed de Notícias.
- **Fluxo Principal:** O usuário clica sobre um cartão de notícia (ou em *"Ler notícia completa »"*). O sistema abre a tela de **Leitura de Notícia**, exibindo categoria, data e hora de publicação, autor, título completo, imagem de capa ampliada (ou logo padrão), resumo e o conteúdo integral do texto com barra de rolagem.
- **Fluxos Alternativos:** Ao acionar **"Voltar ao Feed"**, o usuário retorna à tela do feed preservando sua sessão ativa.
- **Pós-condição:** O conteúdo integral da notícia é exibido ao usuário para leitura.
