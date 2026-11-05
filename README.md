# API REST de Chamados de Suporte Técnico

## Apresentação

Aplicação acadêmica desenvolvida em Java com Spring Boot para cadastrar, consultar, filtrar e acompanhar chamados de suporte técnico. Os dados são mantidos exclusivamente em memória, sem banco de dados, sem JPA/Hibernate e sem camadas Service ou Repository.

O projeto foi conduzido com **Specification-Driven Development (SDD)** usando **OpenSpec** para registrar proposta, requisitos, design e tarefas antes da implementação. A change concluída está arquivada em `openspec/changes/archive/2026-11-05-api-chamados-suporte/`, e as especificações principais estão em `openspec/specs/chamados/`.

### Funcionalidades implementadas

- Listagem de todos os chamados.
- Consulta de chamado por ID, com HTTP 404 para IDs inexistentes.
- Filtro por setor, sem diferenciar maiúsculas e minúsculas.
- Filtro por prioridade (`BAIXA`, `MEDIA`, `ALTA`), sem diferenciar maiúsculas e minúsculas.
- Busca textual por título, sem diferenciar maiúsculas e minúsculas.
- Listagem de chamados críticos: prioridade `ALTA` e status diferente de `RESOLVIDO`.
- Resumo quantitativo por status e total.
- Cadastro de chamados com validação dos campos, ID gerado pelo servidor e HTTP 201.
- Tratamento padronizado de erros 400 e 404.
- Carga automática de 12 chamados fictícios na inicialização.
- Testes automatizados com JUnit 5, Spring Boot Test e MockMvc.

### Tecnologias utilizadas

| Tecnologia | Versão / uso |
|---|---|
| Java | 17 (LTS) |
| Spring Boot | 3.5.16 |
| Spring Web | API REST e JSON |
| Bean Validation | Validação dos campos do cadastro |
| Maven | Build, com Maven Wrapper 3.9.9 |
| JUnit 5 / Spring Boot Test | Testes automatizados |
| Jackson | Conversão entre objetos Java e JSON |
| OpenSpec | Especificação e acompanhamento das mudanças |

**Decisão sobre o Java:** o ambiente possuía Java 17, mas não Java 21. Como o Spring Boot 3.5 suporta Java 17 e a instalação do JDK 21 exigiria alteração global na máquina, o projeto foi configurado para Java 17. O código não utiliza recursos exclusivos de Java 21.

## Pré-requisitos

- **Java 17** instalado (`java -version`).
- **Maven** instalado, ou uso do **Maven Wrapper** incluído no projeto (`./mvnw`).
- **curl** (opcional, para executar as requisições de exemplo e as evidências).
- **jq** (opcional, para formatar respostas JSON no terminal).

O Maven Wrapper baixa o Maven 3.9.9 automaticamente na primeira execução; é necessário acesso ao Maven Central.

## Instalação e execução

### 1. Acessar o projeto

```bash
cd /home/wanderson/MATA76
```

Se o projeto estiver em um repositório remoto:

```bash
git clone <URL_DO_REPOSITORIO>
cd MATA76
```

### 2. Compilar

```bash
./mvnw clean package
```

O comando compila o código, executa os testes e gera o JAR em `target/chamados-suporte-0.0.1-SNAPSHOT.jar`.

Para compilar sem executar os testes:

```bash
./mvnw -DskipTests package
```

### 3. Executar os testes

```bash
./mvnw test
```

Resultado da execução registrada neste projeto:

```text
Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Distribuição dos testes:

| Classe | Testes | Cobertura principal |
|---|---:|---|
| `ChamadoStoreTest` | 4 | IDs sequenciais, busca por ID, lista imutável |
| `DadosIniciaisTest` | 1 | 12 chamados iniciais e cobertura exigida |
| `ChamadoConsultaControllerTest` | 15 | listagem, consulta, filtros, busca, críticos, resumo e erros |
| `ChamadoCadastroControllerTest` | 9 | cadastro, ID do cliente, validações e JSON inválido |
| `EnumsTest` | 6 | conversão de prioridade/status e valores inválidos |

### 4. Iniciar a aplicação

Com o Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Ou executando o JAR já compilado:

```bash
java -jar target/chamados-suporte-0.0.1-SNAPSHOT.jar
```

A aplicação sobe em:

```text
http://localhost:8080
```

A porta pode ser alterada em `src/main/resources/application.properties`:

```properties
server.port=8080
```

### 5. Encerrar a aplicação

No terminal em que a aplicação está em execução, pressione `Ctrl+C`.

Se estiver rodando em segundo plano pelo JAR:

```bash
pkill -f chamados-suporte-0.0.1-SNAPSHOT.jar
```

## Endpoints

Base URL: `http://localhost:8080`

| Método | Caminho | Descrição | Sucesso |
|---|---|---|---|
| GET | `/chamados` | Lista todos os chamados | 200 |
| GET | `/chamados/{id}` | Consulta chamado por ID | 200 |
| GET | `/chamados/setor?nome={setor}` | Filtra por setor | 200 |
| GET | `/chamados/prioridade?nivel={prioridade}` | Filtra por prioridade | 200 |
| GET | `/chamados/busca?texto={texto}` | Busca por trecho do título | 200 |
| GET | `/chamados/criticos` | Lista chamados críticos | 200 |
| GET | `/chamados/resumo` | Retorna contagens por status | 200 |
| POST | `/chamados` | Cadastra um chamado | 201 |

### GET `/chamados`

Retorna todos os chamados da coleção em memória.

```bash
curl -s http://localhost:8080/chamados
```

Resposta: HTTP 200 com um array JSON. Se não houver chamados, retorna `[]` com HTTP 200.

### GET `/chamados/{id}`

```bash
curl -s http://localhost:8080/chamados/2
```

Resposta: HTTP 200 com o chamado. Se o ID não existir, HTTP 404. Se o valor não for numérico, HTTP 400.

Exemplo de resposta:

```json
{
  "id": 2,
  "titulo": "Impressora do Financeiro não imprime",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```

### GET `/chamados/setor?nome={setor}`

A comparação ignora maiúsculas e minúsculas.

```bash
curl -s "http://localhost:8080/chamados/setor?nome=financeiro"
```

Resposta: HTTP 200 com os chamados do setor. Setor sem chamados retorna `[]` com HTTP 200. Parâmetro ausente ou em branco retorna HTTP 400.

### GET `/chamados/prioridade?nivel={prioridade}`

Aceita `BAIXA`, `MEDIA` e `ALTA`, independentemente de caixa.

```bash
curl -s "http://localhost:8080/chamados/prioridade?nivel=alta"
```

Resposta: HTTP 200 com os chamados da prioridade. Valor inválido ou parâmetro ausente retorna HTTP 400 com os valores aceitos na mensagem.

### GET `/chamados/busca?texto={texto}`

A busca verifica se o título contém o texto informado, ignorando maiúsculas e minúsculas.

```bash
curl -s "http://localhost:8080/chamados/busca?texto=impressora"
```

Resposta: HTTP 200 com os chamados correspondentes. Sem correspondência, retorna `[]` com HTTP 200. Texto ausente ou em branco retorna HTTP 400.

### GET `/chamados/criticos`

Retorna somente chamados com prioridade `ALTA` **e** status diferente de `RESOLVIDO`.

```bash
curl -s http://localhost:8080/chamados/criticos
```

Resposta: HTTP 200 com os chamados críticos. Se não houver nenhum, retorna `[]` com HTTP 200.

### GET `/chamados/resumo`

Retorna as quantidades por status e o total efetivo da coleção.

```bash
curl -s http://localhost:8080/chamados/resumo
```

Formato do resumo:

```json
{
  "abertos": 5,
  "emAndamento": 4,
  "resolvidos": 3,
  "total": 12
}
```

| Propriedade | Significado |
|---|---|
| `abertos` | Quantidade de chamados com status `ABERTO` |
| `emAndamento` | Quantidade de chamados com status `EM_ANDAMENTO` |
| `resolvidos` | Quantidade de chamados com status `RESOLVIDO` |
| `total` | Quantidade total de chamados na coleção |

### POST `/chamados`

Cadastra um chamado. O cliente não deve enviar `id`; o servidor gera o identificador sequencial.

```bash
curl -s -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Impressora não funciona",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }'
```

Resposta: HTTP 201 Created, corpo com o chamado criado (incluindo `id`) e cabeçalho `Location: /chamados/{id}`.

```json
{
  "id": 13,
  "titulo": "Impressora não funciona",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

Regras de validação:

- `titulo`, `solicitante`, `setor`, `prioridade` e `status` são obrigatórios.
- Campos textuais não podem ser vazios ou conter apenas espaços.
- `prioridade` aceita `BAIXA`, `MEDIA` e `ALTA`.
- `status` aceita `ABERTO`, `EM_ANDAMENTO` e `RESOLVIDO`.
- `id` não nulo no corpo é rejeitado com HTTP 400.
- JSON ausente ou malformado retorna HTTP 400.

### Formato dos erros

Erros de consulta e cadastro usam o mesmo JSON:

```json
{
  "status": 400,
  "erro": "Requisição inválida",
  "mensagem": "Prioridade inválida: 'URGENTE'. Valores aceitos: BAIXA, MEDIA, ALTA.",
  "caminho": "/chamados"
}
```

| Código | Situação |
|---|---|
| 200 | Consulta ou filtro com sucesso, inclusive lista vazia |
| 201 | Chamado cadastrado com sucesso |
| 400 | Parâmetro ausente/inválido, campo inválido, ID enviado pelo cliente ou JSON malformado |
| 404 | Chamado não encontrado |
| 500 | Erro inesperado não tratado especificamente |

## Dados iniciais

A classe `DadosIniciais` cadastra 12 chamados durante a inicialização, antes de o servidor começar a atender requisições.

| ID | Título | Setor | Prioridade | Status |
|---:|---|---|---|---|
| 1 | Computador não liga | TI | ALTA | ABERTO |
| 2 | Impressora do Financeiro não imprime | Financeiro | ALTA | EM_ANDAMENTO |
| 3 | Sem acesso à rede Wi-Fi | Comercial | MEDIA | ABERTO |
| 4 | Solicitação de nova conta de e-mail | Recursos Humanos | BAIXA | ABERTO |
| 5 | Sistema de folha de pagamento indisponível | Recursos Humanos | ALTA | EM_ANDAMENTO |
| 6 | Impressora emitindo ruído | Comercial | BAIXA | RESOLVIDO |
| 7 | Computador lento ao abrir planilhas | Financeiro | MEDIA | EM_ANDAMENTO |
| 8 | Redefinição de senha do sistema interno | TI | MEDIA | RESOLVIDO |
| 9 | Cabo de rede danificado | Comercial | ALTA | RESOLVIDO |
| 10 | Erro ao acessar o sistema de vendas | Comercial | ALTA | ABERTO |
| 11 | Troca de toner da impressora | Financeiro | BAIXA | EM_ANDAMENTO |
| 12 | Conta de acesso bloqueada | Recursos Humanos | MEDIA | ABERTO |

Contagens esperadas no estado inicial:

- `ABERTO`: 5 (IDs 1, 3, 4, 10, 12)
- `EM_ANDAMENTO`: 4 (IDs 2, 5, 7, 11)
- `RESOLVIDO`: 3 (IDs 6, 8, 9)
- `total`: 12
- Chamados críticos: 4 (IDs 1, 2, 5, 10)

## Estrutura do projeto

```text
src/main/java/br/com/suporte/chamados/
  ChamadosApplication.java
  controller/
    ChamadoController.java
    ApiExceptionHandler.java
    dto/
      ChamadoRequest.java
      ResumoResponse.java
      ErroResponse.java
  exception/
    ChamadoNaoEncontradoException.java
    ParametroInvalidoException.java
  model/
    Chamado.java
    Prioridade.java
    StatusChamado.java
  data/
    ChamadoStore.java
    DadosIniciais.java
src/main/resources/
  application.properties
src/test/java/br/com/suporte/chamados/
  controller/
    ChamadoConsultaControllerTest.java
    ChamadoCadastroControllerTest.java
  data/
    ChamadoStoreTest.java
    DadosIniciaisTest.java
  model/
    EnumsTest.java
docs/
  evidencias-testes.md
```

## Análise técnica

### 1. Como o Spring Boot recebe e processa requisições HTTP?

Ao executar `ChamadosApplication`, a anotação `@SpringBootApplication` habilita a autoconfiguração do Spring Boot. O `spring-boot-starter-web` adiciona o Tomcat embutido, que é iniciado na porta configurada em `application.properties` (`server.port=8080`).

Cada requisição HTTP passa pelo `DispatcherServlet`, que consulta os mapeamentos registrados e escolhe o método do controller adequado. No projeto, `ChamadoController` declara `@RequestMapping("/chamados")` e métodos como `@GetMapping`, `@GetMapping("/{id}")` e `@PostMapping`. O `DispatcherServlet` converte o corpo JSON em `ChamadoRequest`, chama o método e converte o retorno Java novamente em JSON.

### 2. Qual é a função do Controller na aplicação?

O `ChamadoController` é a porta de entrada HTTP. Ele:

- associa cada método a um verbo e caminho (`GET`, `POST`);
- recebe parâmetros de caminho (`@PathVariable`), de query (`@RequestParam`) e corpo (`@RequestBody`);
- aciona a validação do DTO com `@Valid`;
- converte textos de prioridade/status para enums por meio de `Prioridade.from` e `StatusChamado.from`;
- consulta ou altera o `ChamadoStore`;
- devolve o objeto ou a lista que será serializada;
- lança exceções específicas (`ChamadoNaoEncontradoException` e `ParametroInvalidoException`) que o `ApiExceptionHandler` transforma em respostas 404 e 400.

Não existe camada Service: o controller coordena o fluxo diretamente e o `ChamadoStore` concentra o armazenamento em memória.

### 3. Como ocorre a conversão entre objetos Java e JSON?

O Spring MVC usa o Jackson, por meio do `MappingJackson2HttpMessageConverter`, para converter JSON em objetos Java e vice-versa.

- **Entrada:** no `POST /chamados`, o JSON é desserializado em `ChamadoRequest`. Os campos `prioridade` e `status` são recebidos como `String` e convertidos explicitamente para os enums, permitindo mensagens de erro amigáveis e comparação sem diferenciar caixa.
- **Saída:** os records `Chamado`, `ResumoResponse` e `ErroResponse` são serializados com os nomes de suas propriedades. Por exemplo, `new Chamado(1L, "Computador não liga", ...)` vira `{"id":1,"titulo":"Computador não liga",...}`. Os enums `Prioridade` e `StatusChamado` são serializados como texto (`"ALTA"`, `"ABERTO"`).

### 4. Por que os chamados cadastrados não permanecem armazenados após reiniciar a aplicação?

Porque o `ChamadoStore` mantém os chamados em um `ArrayList<Chamado>` na memória do processo Java. Não há banco de dados, arquivo, JPA ou qualquer mecanismo de persistência. O store é um bean singleton do Spring, então a lista existe enquanto a aplicação estiver em execução.

Quando o processo é encerrado, o heap da JVM é descartado. Ao iniciar novamente, um novo `ChamadoStore` é criado vazio e o `DadosIniciais` executa seu `@PostConstruct`, cadastrando novamente apenas os 12 chamados fictícios. Por isso, chamados criados via `POST /chamados` são perdidos no reinício; isso é uma limitação intencional do escopo acadêmico.

## Limitações

- **Armazenamento temporário:** os dados existem apenas em memória e são perdidos quando a aplicação é encerrada ou reiniciada.
- **Sem banco de dados:** não há persistência, transações ou recuperação após falha.
- **Sem autenticação/autorização:** a API não controla acesso de usuários.
- **Sem atualização ou exclusão:** o escopo cobre consulta, filtros e cadastro; não há `PUT`, `PATCH` ou `DELETE`.
- **Sem paginação:** a listagem retorna todos os chamados da coleção.
- **Instância única:** o armazenamento em memória não é compartilhado entre múltiplas instâncias.
- **Java 17:** o projeto foi compilado com Java 17, e não com Java 21, conforme a decisão registrada no design.

## Testes e evidências

- Testes automatizados: `./mvnw test` — **35 testes, 0 falhas, 0 erros**.
- Evidências reais de 12 requisições HTTP: [docs/evidencias-testes.md](docs/evidencias-testes.md).
- Especificações OpenSpec: [especificações principais](openspec/specs/chamados/) e [change arquivada](openspec/changes/archive/2026-11-05-api-chamados-suporte/).

As evidências foram obtidas com a aplicação em execução em `http://localhost:8080`, usando `curl`, e registram método, URL, corpo, status HTTP e resposta JSON de cada requisição.
