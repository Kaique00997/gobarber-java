# GoBarber Java

## Sumário

- [1. Identificação do projeto](#1-identificação-do-projeto)
- [2. Funcionalidades](#2-funcionalidades)
- [3. Arquitetura](#3-arquitetura)
- [4. Estrutura de dados](#4-estrutura-de-dados)
- [5. Uso de IA](#5-uso-de-ia)
- [6. Como preparar e testar o projeto](#7-como-preparar-e-testar-o-projeto)
- [7. Como contribuir](#8-como-contribuir)

---

## 1. Identificação do projeto

- **Projeto:** GoBarber Java — sistema de agendamento de barbearia.
- **Tema:** tema livre / proposta de sistema de agendamento. 
- **Linguagem:** Java 21.
- **Build:** Maven.
- **Testes:** JUnit Jupiter 5.11.0.
- **Repositório:** <https://github.com/awlana04/gobarber-java>

### Equipe

| Integrante | E-mail Institucional | 
|---|---|
| [Augusto Celio Guimarães Costa Filho] | [augusto.costa@itec.ufpa.br] | 
| [Awlana Santana Costa Costa] | [awlana.costa@itec.ufpa.br] | 
| [Davide Rossin] | [daviderossinstg@outlook.it] |
| [Kaique Dias Ferreira] | [kaique.ferreira@itec.ufpa.br] | 
| [José Miguel dos Santos Borges] | [jose.miguel@itec.ufpa.br] |
| [João Paulo Trindade Castro] | [castro.joao@itec.ufpa.br] |


## 2. Funcionalidades

| Funcionalidade | Situação no repositório |
|---|---|
| Cadastro de usuário | Exposto por HTTP em `POST /users`. |
| Autenticação de usuário | Exposto por HTTP em `POST /session`. |
| Cadastro de barbeiro | Exposto por HTTP em `POST /barbers`. |
| Criação de agendamento | Exposto por HTTP em `POST /appointments`. |
| Consulta de agendamentos por dia | Existe `GetAppointmentsByDayService`. |
| Consulta por período | Existe `GetAppointmentsByPeriodService`. |
| Consulta por usuário | Existe `GetUserAppointmentsService`. |
| Atualização de agendamento | `Appointments.Factory.update()` existe, mas não foi encontrado `UpdateAppointmentService` nem rota que persista essa atualização. |
| Persistência em arquivo | `JsonDatabaseServer` implementa somente `IUserRepository`. |


## 3. Arquitetura

O fluxo de dependências é separado em três responsabilidades:

- **APP:** inicialização do servidor, rotas HTTP, conversão JSON, portas HTTP e persistência concreta em arquivo.
- **CORE:** composição dos módulos, controllers e implementações dos adapters técnicos de hash e token.
- **DOMAIN:** entidades, factories de entidade, services, use cases, erros e contratos de repositório.

![Responsabilidades de APP, CORE e DOMAIN](.github/01-responsabilidades-app-core-domain.png)

### Inicialização e requisição

`Main.main()` cria o `HttpServer` na porta `3333`, instancia `JsonDatabaseServer` com `database/database.json` e `database/base-database.json`, chama `UserFactory.make(userRepository)` e registra `UsersRoute`.

`UserFactory` monta `UsersUsecase`, `HashAdapter`, `TokenAdapter`, `CreateUserService` e `CreateUserController`, devolvendo um `UserModule`. Os adapters e o serviço são construídos antes de a rota receber chamadas.

![Fluxo de POST /users](.github/02-fluxo-requisicao-post-users.png)

## 4. Estruturas de dados

O código utiliza estruturas da biblioteca Java.

| Estrutura/tipo | Onde aparece | Uso atual |
|---|---|---|
| `List<User>` / `LinkedList<User>` | `JsonDatabaseServer.readAll()` | Reconstrói os usuários do arquivo JSON. |
| `List<Appointments>` / `LinkedList` | `GetAppointmentsByDayService` e repositório em memória | Entrega/filtra agendamentos em sequência. |
| `Queue<Appointments>` / `LinkedList` | `GetAppointmentsByPeriodService` | Expõe o resultado de um período por uma interface FIFO; o service apenas constrói e retorna a fila. |
| `Deque<Appointments>` / `ArrayDeque` | `GetUserAppointmentsService` | Expõe agendamentos do usuário em uma deque; não há operações `push/pop` no fluxo atual. |
| `Map<String,String>` / `HashMap` | `JsonMapper.parseBody()` | Associa nomes de campos recebidos a valores textuais. |
| `Optional<T>` | Contratos de repositório e `TokenAdapter` | Representa busca ou verificação sem resultado. |
| `Either<L,R>` | Factories e services | Representa sucesso (`Right`) ou erro (`Left`). |
| `StringBuilder`, `Pattern`, `Matcher` | Persistência e parser JSON | Montagem manual do arquivo e extração de campos. |

![Mapa de estruturas de dados](.github/03-mapa-estruturas-dados.png)

## 5. Uso de IA
A IA foi consultada para a implementação de Adapters e na criação do JsonDatabaseServer.java e JsonMapper.java. Além disso, utilizou-se para criação de figuras e auxílio na formatação do relatório. Este README também foi criado com o auxílio de uma IA.

## 6. Como preparar e testar o projeto

### 6.1. Pré-requisitos

Instale:

- JDK 21;
- Apache Maven compatível com o projeto;
- Git.

Confira as versões:

```bash
java -version
mvn -version
git --version
```

O `pom.xml` define `maven.compiler.source` e `maven.compiler.target` como `21`.

### 6.2. Clonar o repositório

```bash
git clone https://github.com/awlana04/gobarber-java.git
cd gobarber-java
```

### 6.3. Configurar variáveis de ambiente

O repositório contém `.env.example`:

```env
JWT_SECRET=
JWT_EXPIRATION_SECONDS=900
HASH_ITERATIONS=10000
```

No Linux, configure as variáveis no terminal antes de executar processos que precisam delas:

```bash
export JWT_SECRET="substitua-por-um-segredo-aleatorio-e-forte"
export JWT_EXPIRATION_SECONDS="900"
export HASH_ITERATIONS="10000"
```

Para gerar um segredo aleatório localmente, em um sistema com OpenSSL:

```bash
openssl rand -hex 32
```

Copiar `.env.example` para `.env` pode ser útil para manter um registro local, mas **não faz o Java carregar automaticamente o arquivo**: a implementação atual consulta `System.getenv()`. Configure as variáveis na sessão do terminal ou na configuração de execução da IDE.

O valor fallback `gobarber-2.0-dev-secret` existe no código para desenvolvimento. Não o utilize em uma implantação real. Não envie segredos reais ao Git ou ao README.

### 6.4. Executar todos os testes

```bash
mvn test
```

### Iniciar a API

```bash
mvn compile exec:java -Dexec.mainClass="com.gobarber.Main"
```

O servidor inicia na porta `3333`.

### Exemplo de cadastro

Em outro terminal, com o servidor ativo:

```bash
curl -i -X POST http://localhost:3333/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Joana Silva","email":"joana@example.com","password":"senha123","location":"Belem"}'
```

### Arquivo inicial

`Main` passa `database/database.json` e `database/base-database.json` para `JsonDatabaseServer`. Se o arquivo de trabalho não existe, o repositório copia o arquivo-base; caso contrário, mantém o arquivo já existente. O arquivo-base atual é JSON, não CSV.

### 6.6. Formatar o código

O projeto declara o Spotless Maven Plugin com preferências do Eclipse, remoção de imports não utilizados, remoção de espaços finais e newline ao fim dos arquivos.

```bash
mvn spotless:apply
```

### 7. Como contribuir

Crie um fork do repositório e o sincronize em seu PC.

Evite realizar alterações diretamente na branch principal (`master`).

Antes de começar, atualize seu código:

```bash
git checkout master
git pull upstream master
```

Caso esteja trabalhando diretamente no repositório, utilize:

```bash
git pull origin master
```

Agora crie uma branch específica para sua tarefa:

```bash
git checkout -b tipo/descricao-da-tarefa
```

Recomendamos os seguintes prefixos:

| Prefixo | Utilização |
|---|---|
| `💡 [FEAT]: ` | Implementação de funcionalidades |
| `🛠️ [FIX]: ` | Correção de bugs |
| `📚 [DOCS]: ` | Alterações na documentação |
| `🔍 [REFACTOR]:` | Refatoração de código |
| `🚦[TEST]: ` | Criação ou melhoria de testes |
| `⚙️ [CHORE]: ` | Configurações e tarefas de manutenção |

**Estamos utilizando a estratégia de TDD, ou seja a aplicação é dirigida a testes, por isso sempre que implementar uma feature nova, primeiro crie o teste e então implemente e teste.**

Exemplos:

```bash
git checkout -b feat/update-user
git checkout -b fix/invalid-name-validation
git checkout -b test/user-entity
git checkout -b docs/contribution-guide
```

Exemplos de commits:

Exemplos:

```bash
git add .
git commit -m "💡 [FEAT]: implements user update"
```

```bash
git commit -m " 🛠️[FIX]: corrects invalid name validation"
```

```bash
git commit -m "🚦 [TEST]: adds user entity tests"
```
