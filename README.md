# GoBarber Java

> Documentação gerada com uso de IA.

Para compilar e rodar a aplicação

```bash
mvn compile exec:java -Dexec.mainClass="com.gobarber.Main"
```

## Sumário

- [1. Organização do código](#1-organização-do-código)
- [2. Arquitetura](#2-arquitetura)
- [3. Domain: a base das regras de negócio](#3-domain-a-base-das-regras-de-negócio)
- [4. Core: detalhes técnicos e adaptadores](#4-core-detalhes-técnicos-e-adaptadores)
- [5. Fluxo completo de criação de usuário](#5-fluxo-completo-de-criação-de-usuário)
- [6. Testes: o que é validado e por quê](#6-testes-o-que-é-validado-e-por-quê)
- [7. Como preparar e testar o projeto](#7-como-preparar-e-testar-o-projeto)
- [8. Como contribuir](#8-como-contribuir)

---

## 1. Organização do código

```text
src/
├── main/
│   └── java/com/gobarber/
│       ├── core/
│       │   ├── adapters/
│       │   │   ├── implementations/
│       │   │   │   ├── HashAdapter.java
│       │   │   │   └── TokenAdapter.java
│       │   │   └── models/
│       │   │       ├── IHashAdapter.java
│       │   │       └── ITokenAdapter.java
│       │   └── config/
│       │       └── EnvConfig.java
│       ├── domain/
│       │   ├── bases/
│       │   │   ├── Entity.java
│       │   │   ├── Service.java
│       │   │   └── ValueObject.java
│       │   ├── entities/
│       │   │   ├── User.java
│       │   │   ├── interfaces/UserProps.java
│       │   │   └── modules/Name.java
│       │   ├── interfaces/
│       │   │   ├── EntityFactory.java
│       │   │   ├── IUserRepository.java
│       │   │   └── ValueObjectFactory.java
│       │   ├── services/users/
│       │   │   └── CreateUserService.java
│       │   ├── shared/
│       │   │   ├── AppError.java
│       │   │   ├── Either.java
│       │   │   └── errors/
│       │   └── usecases/
│       │       └── UsersUsecase.java
│       └── shared/constants/
│           ├── CoreConstants.java
│           └── DomainConstants.java
└── test/
    └── java/com/gobarber/
        ├── core/adapters/implementations/
        │   ├── HashAdapterTest.java
        │   └── TokenAdapaterTest.java
        ├── domain/
        │   ├── entities/UserTest.java
        │   ├── entities/modules/NameTest.java
        │   ├── services/users/CreateUserServiceTest.java
        │   └── usecases/UsersUsecaseTest.java
        └── inmemory/
            └── InMemoryUserRepository.java
```

### Como ler essa estrutura

- `domain/bases`: abstrações reutilizáveis que servem de base para entidades, value objects e serviços.
- `domain/entities`: objetos do negócio. Atualmente, o principal é `User`.
- `domain/interfaces`: contratos que o domínio utiliza, como factories e repositório.
- `domain/services`: coordenação de operações de negócio que envolvem mais de um componente.
- `domain/usecases`: verificações e operações de aplicação relacionadas a usuários.
- `domain/shared`: tipos e erros compartilhados pelo domínio.
- `core/adapters/models`: contratos para recursos técnicos.
- `core/adapters/implementations`: implementações concretas desses recursos.
- `core/config`: leitura de configurações externas.
- `shared/constants`: constantes separadas entre domínio e core.
- `src/test`: testes e implementações auxiliares exclusivas do ambiente de teste.

## 2. Arquitetura

![Diagrama da arquitetura atual](.github/01-arquitetura-atual.png)

A arquitetura é orientada à separação entre regras e detalhes técnicos. A aplicação não deve colocar a regra de cadastro dentro do mecanismo de hash ou do mecanismo de persistência.

### 2.1. Domain

O domínio representa os conceitos e as regras que precisam continuar válidos mesmo que a tecnologia de persistência ou a forma de exposição da aplicação mude. 

### 2.2. Core e adapters

O core contém implementações técnicas. `HashAdapter` executa hash de senha e `TokenAdapter` gera/verifica tokens. O domínio/serviço conversa com essas implementações através de interfaces (`IHashAdapter` e `ITokenAdapter`).

### 2.3. Inversão de dependência

O ponto principal é depender de abstrações em vez de implementações concretas. O serviço recebe as dependências pelo construtor:

```java
public CreateUserService(
    IUserRepository usersRepository,
    UsersUsecase usersUsecase,
    IHashAdapter hashAdapter,
    ITokenAdapter tokenAdapter
) {
    // As dependências são recebidas de fora.
}
```

Isso permite substituir o repositório em memória por um repositório de banco de dados no futuro, ou trocar a implementação do token, sem reescrever o fluxo de cadastro.

## 3. Domain: a base das regras de negócio

![Diagrama de domínio](.github/02-modelo-dominio.png)

### 3.1. `Entity<T>` — identidade e ciclo de vida

`Entity<T>` é a classe abstrata que fornece estrutura comum a entidades.
- gerar um UUID quando nenhum ID é informado;
- guardar um conjunto de propriedades (`props`), representado pelo tipo genérico `T`;
- registrar `createdAt` e `updatedAt` usando `Instant`;
- oferecer getters para ID e timestamps.

A diferença entre entidade e value object é a identidade: duas entidades podem possuir os mesmos dados e ainda assim serem objetos diferentes por terem IDs diferentes. Um value object representa o valor que carrega, não uma identidade própria.

### 3.2. `ValueObject<T>` — representar um valor válido

`ValueObject<T>` é uma abstração simples que armazena um valor final (`value`). No projeto, `Name` herda dela para que o nome do usuário não seja tratado apenas como uma `String` sem regra.

### 3.3. `Name` — validação encapsulada

`Name` é um Value Object que encapsula o nome e oferece uma `Factory` para criá-lo.

A sequência de validação de `Name.Factory.create(name)` é:

1. Se `name` for `null`, vazio ou composto apenas por espaços, retorna `InvalidNameError.EMPTY_OR_BLANK`.
2. Aplica `trim()` para remover espaços nas extremidades.
3. Se o tamanho ficar abaixo de `NAME_MIN_LENGTH` (3), retorna `TOO_SHORT`.
4. Se ultrapassar `NAME_MAX_LENGTH` (128), retorna `TOO_LONG`.
5. Caso passe por todas as regras, cria `new Name(trimmed)` e retorna `Either.Right`.

O benefício é que o restante do domínio pode receber um `Name` já validado, em vez de repetir essas regras em cada classe.

### 3.4. `User` — entidade principal

`User` herda de `Entity<UserProps>`. Os campos expostos na implementação são:

| Campo | Papel |
|---|---|
| `name` | Nome do usuário, representado por `Name` |
| `email` | Email informado |
| `password` | Senha; no serviço de criação é substituída pelo hash antes de persistir |
| `location` | Localização informada |
| `avatar` | Referência/caminho do avatar, opcional na criação |

A classe declara dois records auxiliares:

- `CreateProps`: dados necessários para solicitar a criação. O `avatar` pode ser omitido pelo construtor sobrecarregado.
- `UpdateProps`: dados para atualização parcial (`name`, `password`, `location`). O `Builder` permite fornecer somente os campos que serão alterados.

Exemplo de construção de uma atualização:

```java
var props = User.UpdateProps.builder()
    .password("nova-senha")
    .location("Belém")
    .build();
```

Nesse exemplo, nome e email não são fornecidos. A factory conserva os valores de nome e email atuais e usa os valores novos de senha e localização.

### 3.5. `User.Factory` — criação e atualização controladas

A factory centraliza a criação de `User` para que o objeto não precise ser criado diretamente fora da classe.

**Criação (`create`)**

1. Recebe `User.CreateProps`.
2. Chama `Name.Factory.create()` para validar o nome.
3. Se o nome for inválido, propaga o erro como `Either.Left`.
4. Se o nome for válido, monta `UserProps`.
5. Cria a entidade com ID e timestamps gerados pela classe base.
6. Retorna `Either.Right<User>`.

**Atualização (`update`)**

1. Verifica se o usuário atual existe e possui ID. Caso contrário, retorna `InvalidUserError.MISSING_ID`.
2. Verifica se as propriedades são nulas ou se todos os campos estão vazios. Nesse caso, retorna `EMPTY_PROPS`.
3. Se um novo nome foi enviado, valida-o novamente com `Name.Factory`.
4. Mantém os campos não enviados e combina os novos valores com os atuais.
5. Retorna uma nova instância com o mesmo ID.

### 3.6. Contratos: factories e repositório

`EntityFactory` define operações genéricas `create()` e `update()`. `ValueObjectFactory` define a criação de value objects. Assim, `User.Factory` e `Name.Factory` seguem contratos conhecidos.

`IUserRepository` define três operações:

- `findById(id)`: busca por ID e retorna `Optional<User>`;
- `findByEmail(email)`: busca por email e retorna `Optional<User>`;
- `save(user)`: salva e retorna o usuário.

A interface descreve o que o domínio precisa, mas não determina como os dados serão guardados. A implementação em memória existente está nos testes, não no código de produção.

### 3.7. `UsersUsecase` — verificações de aplicação

`UsersUsecase` recebe `IUserRepository` no construtor e implementa duas verificações:

- `checkUserAlreadyExists(email)`: consulta `findByEmail`; se encontrar alguém, lança `UserRepositoryError.alreadyExists(email)`.
- `checkUserDoesNotExists(id)`: consulta `findById`; se não encontrar, lança `UserRepositoryError.notFound(id)`, caso contrário devolve o usuário.

A ideia é concentrar verificações de existência em um ponto reutilizável, em vez de espalhá-las pela aplicação.

### 3.8. `Either`, `AppError` e erros específicos

`Either<L, R>` é uma união de dois resultados possíveis:

- `Left<L, R>`: representa falha/erro;
- `Right<L, R>`: representa sucesso/valor.

No projeto, as factories usam esse mecanismo para informar que uma criação ou atualização falhou sem depender de uma exceção para cada validação esperada.

`AppError` é a classe base dos erros de aplicação e guarda `reason` e `status`. Os erros especializados são:

| Erro | Quando aparece |
|---|---|
| `InvalidNameError` | Nome vazio, curto ou longo demais |
| `InvalidUserError` | Tentativa de atualizar sem ID ou sem dados |
| `UserRepositoryError` | Email já cadastrado ou ID não encontrado |

Há uma diferença de comportamento importante: `User.Factory` comunica erros por `Either.Left`, mas `UsersUsecase` lança `UserRepositoryError` como exceção. 
## 4. Core: detalhes técnicos e adaptadores

### 4.1. Interfaces de adaptação

O core expõe contratos pequenos:

```java
public interface IHashAdapter {
    String generateHash(String payload);
    boolean compareHash(String payload, String hashed);
}
```

```java
public interface ITokenAdapter {
    String createToken(String payload);
    Optional<String> verifyToken(String token);
}
```

A interface reduz o acoplamento entre quem precisa da funcionalidade e a forma técnica de executá-la.

### 4.2. `HashAdapter` — proteção de senha

O `HashAdapter` usa `PBKDF2WithHmacSHA256`.

**Como o hash é gerado:**

1. Cria um salt aleatório com `SecureRandom`.
2. O salt possui 16 bytes (`SALT_LENGTH_BYTES`).
3. Usa `PBEKeySpec` com senha, salt, número de iterações e tamanho de chave configurado.
4. Deriva uma chave de 256 bits (`HASH_KEY_LENGTH`).
5. Converte salt e hash para Base64.
6. Devolve os dois valores no formato `saltBase64:hashBase64`.

A presença de um salt aleatório significa que a mesma senha pode gerar strings de hash diferentes em chamadas diferentes. Isso é esperado: o salt precisa ser armazenado junto ao hash para que a comparação consiga recalcular o valor.

**Como a comparação funciona:**

1. Verifica se senha e hash recebido não são nulos.
2. Divide a representação pelo separador `:`.
3. Decodifica salt e hash esperado.
4. Calcula novamente o hash da senha informada usando o salt armazenado.
5. Compara os bytes com `MessageDigest.isEqual()`.
6. Retorna `false` quando a entrada está malformada ou ocorre uma exceção.

Constantes observadas: algoritmo `PBKDF2WithHmacSHA256`, chave de 256 bits, salt de 16 bytes e fallback de 10.000 iterações. Esse valor é o padrão definido pelo projeto, não uma recomendação universal para produção; parâmetros devem ser revisados e calibrados para o ambiente de implantação.

### 4.3. `TokenAdapter` — criação e verificação de token

O adaptador monta um token no formato de três segmentos separados por pontos:

```text
base64url(header).base64url(payload).base64url(signature)
```

- O header declara `HS256` e `JWT`.
- O payload contém o valor recebido e o instante de expiração (`exp`).
- A assinatura é calculada com HMAC-SHA-256 e o segredo configurado.
- Os segmentos são codificados com Base64 URL-safe sem padding.

Na verificação, o adaptador:

1. exige três segmentos;
2. recalcula a assinatura do conteúdo;
3. compara a assinatura recalculada com a recebida;
4. decodifica o payload;
5. lê `exp` e rejeita token vencido;
6. devolve o payload em `Optional` quando a verificação passa.

O período padrão de expiração é 900 segundos (15 minutos). O algoritmo e o segredo são definidos em `CoreConstants` e podem receber valores do ambiente pelo construtor padrão.

### 4.4. `EnvConfig` — configuração externa

`EnvConfig` consulta as variáveis diretamente com `System.getenv()`:

| Variável | Uso | Fallback observado |
|---|---|---|
| `JWT_SECRET` | Segredo usado para assinar/verificar tokens | `gobarber-2.0-dev-secret` |
| `JWT_EXPIRATION_SECONDS` | Expiração dos tokens | `900` |
| `HASH_ITERATIONS` | Iterações do PBKDF2 | `10000` |

Para variáveis numéricas, se o valor estiver vazio ou não puder ser convertido para inteiro, `EnvConfig.getInt()` devolve o fallback.

O arquivo `.env.example` é apenas um modelo. **`EnvConfig` não carrega arquivos `.env`**; ele lê variáveis que já foram exportadas para o processo ou configuradas na IDE/sistema operacional.

## 5. Fluxo completo de criação de usuário

![Sequência de criação de usuário](.github/03-fluxo-criacao-usuario.png)

O caminho pode ser entendido como uma sequência de responsabilidades:

1. **Entrada:** o chamador envia nome, email, senha, localização e, opcionalmente, avatar em `CreateUserService.Request`.
2. **Verificação de duplicidade:** `UsersUsecase.checkUserAlreadyExists()` usa `IUserRepository.findByEmail()` para verificar se o email já foi usado.
3. **Criação do domínio:** `User.Factory.create()` recebe os dados e pede a `Name.Factory` que valide o nome.
4. **Falha de validação:** se o nome não cumprir as regras, o serviço devolve `Either.Left` com o erro correspondente.
5. **Entidade válida:** se passar, a factory monta `UserProps` e instancia `User`, que recebe um UUID e timestamps.
6. **Hash:** o serviço substitui a senha em texto puro pelo resultado de `IHashAdapter.generateHash()`.
7. **Persistência:** `IUserRepository.save()` recebe a entidade já com senha em hash.
8. **Token:** o serviço chama `ITokenAdapter.createToken()` com o ID salvo.
9. **Resposta:** monta `UserOutput` com ID, nome, email, localização, avatar e timestamps; a senha não é incluída. O token é entregue ao lado da saída em `Response`, dentro de `Either.Right`.

### Exemplo conceitual do retorno

A resposta de sucesso tem dois componentes:

- `output`: dados públicos do usuário;
- `token`: token de autenticação criado para o ID do usuário.

A classe `UserOutput` não expõe o campo de senha. Isso é importante para evitar que o hash seja devolvido ao consumidor da operação.

### O que ocorre quando o email já existe?

`checkUserAlreadyExists()` lança `UserRepositoryError` antes da factory de usuário ser chamada. Portanto, esse caminho não retorna `Either.Left`; ele propaga uma exceção. O teste `shouldNotCreateUserWhenEmailAlreadyExists` documenta esse comportamento.

## 6. Testes: o que é validado e por quê

![Mapa das classes de teste](.github/04-mapa-testes.png)

A árvore do repositório contém **6 classes de teste e 25 métodos anotados com `@Test`**. A contagem foi feita por inspeção dos arquivos; não representa um relatório de execução do Maven.

| Classe | Quantidade | O que verifica |
|---|---:|---|
| `NameTest` | 4 | Nome vazio, mínimo, máximo e válido |
| `UserTest` | 7 | Criação, atualização parcial, ID ausente, propriedades vazias e dados inválidos |
| `UsersUsecaseTest` | 4 | Email duplicado, email livre, ID ausente e usuário encontrado |
| `CreateUserServiceTest` | 3 | Cadastro completo, email duplicado e nome inválido |
| `HashAdapterTest` | 3 | Hashes diferentes por salt, comparação correta e entrada inválida |
| `TokenAdapterTest` | 4 | Token válido, adulterado, assinado com outro segredo e expirado |

### 6.1. `NameTest`

Testa a regra diretamente na factory. É uma boa unidade de teste porque valida isoladamente o contrato do Value Object. Os quatro cenários cobrem os limites explícitos definidos em `DomainConstants`.

### 6.2. `UserTest`

Verifica a factory da entidade. Além da criação válida, testa situações em que uma atualização não deve acontecer: usuário nulo/sem ID, propriedades vazias e nome inválido. Também verifica uma atualização parcial com o `Builder`, confirmando que o ID e os campos não alterados continuam iguais.

### 6.3. `UsersUsecaseTest`

Utiliza `InMemoryUserRepository` para preparar dados sem banco de dados. Verifica a regra de email duplicado e as duas respostas possíveis da busca por ID: encontrar usuário ou lançar erro de não encontrado.

### 6.4. `CreateUserServiceTest`

É o teste de integração entre os componentes do fluxo de cadastro. Ele prepara repositório em memória, caso de uso, hash, token e serviço. O cenário feliz confirma que:

- a resposta contém os dados do usuário;
- a senha salva não é igual à senha original;
- o hash salvo pode ser comparado à senha original;
- o token pode ser verificado e contém o ID do usuário.

Também cobre duplicidade de email e nome inválido.

### 6.5. `HashAdapterTest`

Verifica uma propriedade importante do salt: duas chamadas com a mesma senha produzem hashes diferentes. Em seguida confirma que a senha correta é aceita e que senha incorreta, hash malformado ou payload nulo são rejeitados.

### 6.6. `TokenAdapterTest`

Verifica criação e validação de token, assinatura adulterada, segredo diferente e expiração. Os testes usam construtores com segredo e tempo de expiração controlados, o que torna os cenários previsíveis.

### 6.7. `InMemoryUserRepository`

A classe está em `src/test/java/com/gobarber/inmemory`. Mantém uma lista em memória e implementa `findById`, `findByEmail` e `save`. É um recurso de teste, útil para isolar os testes de domínio/serviço de qualquer banco externo.

## 7. Como preparar e testar o projeto

### 7.1. Pré-requisitos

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

### 7.2. Clonar o repositório

```bash
git clone https://github.com/awlana04/gobarber-java.git
cd gobarber-java
```

### 7.3. Configurar variáveis de ambiente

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

### 7.4. Executar todos os testes

```bash
mvn test
```
### 7.5. Executar apenas uma classe de teste

Exemplos:

```bash
mvn -Dtest=NameTest test
mvn -Dtest=UserTest test
mvn -Dtest=CreateUserServiceTest test
mvn -Dtest=HashAdapterTest test
mvn -Dtest=TokenAdapterTest test
```

Isso permite investigar uma regra específica sem executar toda a suíte.

### 7.6. Formatar o código

O projeto declara o Spotless Maven Plugin com preferências do Eclipse, remoção de imports não utilizados, remoção de espaços finais e newline ao fim dos arquivos.

```bash
mvn spotless:apply
```

### 8. Como contribuir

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
