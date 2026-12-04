# API REST de Chamados de Suporte Técnico

## Apresentação

Aplicação acadêmica desenvolvida em Java com Spring Boot para cadastrar, consultar, filtrar, atualizar e excluir chamados de suporte técnico. Esta é a evolução do Trabalho 01: a API antes mantinha os dados em uma coleção Java em memória e agora usa **PostgreSQL**, **Spring Data JPA**, **Repository**, **Service** e **DTOs**, preservando os oito endpoints e o contrato JSON já validados.

O projeto foi conduzido com **Specification-Driven Development (SDD)** usando **OpenSpec**. A especificação da evolução está em `openspec/changes/evolucao-jpa-postgresql-crud-dtos/`, e as especificações principais da v1 continuam em `openspec/specs/chamados/`. A change do Trabalho 01 permanece arquivada em `openspec/changes/archive/2026-11-05-api-chamados-suporte/`.

### O que mudou em relação ao Trabalho 01

| Aspecto | Trabalho 01 | Trabalho 02 |
|---|---|---|
| Armazenamento | `ArrayList` em memória (`ChamadoStore`) | Tabela `chamados` no PostgreSQL |
| Acesso aos dados | Store com métodos próprios | `ChamadoRepository` com Spring Data JPA |
| Camada de negócio | Inexistente; controller coordenava tudo | `ChamadoService` com transações |
| Modelo | `record Chamado` | Entidade JPA `Chamado` |
| Contrato HTTP | DTO de entrada e respostas diretas | `ChamadoRequest` e `ChamadoResponse` com mapper explícito |
| Operações | Consulta, filtros, resumo e cadastro | Todas as anteriores + `PUT` e `DELETE` |
| Persistência | Perdida ao encerrar a aplicação | Mantida após reiniciar a aplicação |
| Carga inicial | 12 chamados em memória | 12 chamados no banco, sem duplicação em reinicializações |
| Testes | 35 testes | 61 testes, incluindo persistência e reinício simulado |

### Funcionalidades implementadas

- Listagem de todos os chamados persistidos.
- Consulta de chamado por ID, com HTTP 404 para IDs inexistentes.
- Filtro por setor, sem diferenciar maiúsculas e minúsculas.
- Filtro por prioridade (`BAIXA`, `MEDIA`, `ALTA`), sem diferenciar maiúsculas e minúsculas.
- Busca textual por título, sem diferenciar maiúsculas e minúsculas.
- Listagem de chamados críticos: prioridade `ALTA` e status diferente de `RESOLVIDO`.
- Resumo quantitativo por status e total.
- Cadastro de chamados com validação dos campos, ID gerado pelo banco e HTTP 201.
- Atualização integral por `PUT /chamados/{id}`, com HTTP 200 e sem criar duplicata.
- Exclusão por `DELETE /chamados/{id}`, com HTTP 204.
- HTTP 404 para consulta, atualização ou exclusão de ID inexistente.
- Carga automática idempotente de 12 chamados fictícios.
- DTOs de entrada e saída desacoplados da entidade JPA.
- Testes automatizados com JUnit 5, Spring Boot Test, MockMvc, `@DataJpaTest` e H2 em modo PostgreSQL.
- Evidências reais executadas contra PostgreSQL 17.

### Tecnologias utilizadas

| Tecnologia | Versão / uso |
|---|---|
| Java | 17 (compilação) |
| Spring Boot | 3.5.16 |
| Spring Web | API REST e JSON |
| Spring Data JPA / Hibernate | Persistência e consultas ao banco |
| PostgreSQL | 17, banco de dados principal |
| Bean Validation | Validação dos DTOs de entrada |
| Maven | Build, com Maven Wrapper 3.9.9 |
| H2 | Banco em memória usado apenas nos testes automatizados |
| JUnit 5 / Spring Boot Test | Testes automatizados |
| Jackson | Conversão entre DTOs Java e JSON |
| Docker Compose | PostgreSQL local para execução e evidências |
| OpenSpec | Especificação e acompanhamento das mudanças |

**Decisão sobre o Java:** o projeto continua configurado para Java 17, que é LTS e suportado pelo Spring Boot 3.5. O código não usa recursos exclusivos de versões mais novas; a execução foi validada também em Java 21.

## Pré-requisitos

- **Java 17** ou superior (`java -version`).
- **Maven** instalado, ou uso do **Maven Wrapper** incluído (`./mvnw`).
- **Docker** e **Docker Compose** para subir o PostgreSQL com o `docker-compose.yml` (alternativa: PostgreSQL já instalado).
- **curl** (opcional, para as requisições de exemplo e evidências).
- **jq** ou Python 3 (opcional, para formatar respostas JSON).

O Maven Wrapper baixa o Maven 3.9.9 automaticamente na primeira execução; é necessário acesso ao Maven Central. O Docker Compose baixa a imagem `postgres:17-alpine` na primeira execução.

## Configuração e execução

### 1. Acessar o projeto

```bash
cd /home/wanderson/MATA76
```

Se o projeto estiver em um repositório remoto:

```bash
git clone <URL_DO_REPOSITORIO>
cd MATA76
```

### 2. Subir o PostgreSQL

```bash
docker compose up -d postgres
```

O compose cria:

- banco `chamados`;
- usuário `chamados`;
- senha `chamados`;
- porta padrão `5432`;
- volume nomeado `chamados_postgres_data`, que preserva os dados mesmo recriando o container.

Se a porta `5432` já estiver ocupada por outro serviço, use outra porta de host:

```bash
POSTGRES_PORT=5433 docker compose up -d postgres
```

Nesse caso, informe a URL ao executar a aplicação:

```bash
export DB_URL=jdbc:postgresql://localhost:5433/chamados
```

Verifique a disponibilidade do banco:

```bash
pg_isready -h localhost -p 5432 -U chamados -d chamados
```

### 3. Configuração da aplicação

O arquivo `src/main/resources/application.properties` usa valores padrão e permite sobrescrita por variáveis de ambiente:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/chamados}
spring.datasource.username=${DB_USERNAME:chamados}
spring.datasource.password=${DB_PASSWORD:chamados}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

| Variável | Valor padrão | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/chamados` | URL JDBC do PostgreSQL |
| `DB_USERNAME` | `chamados` | Usuário do banco |
| `DB_PASSWORD` | `chamados` | Senha do banco |

O `ddl-auto=update` cria ou atualiza a tabela `chamados` automaticamente. Para produção, o recomendado seria usar migrações versionadas (Flyway ou Liquibase), que estão fora do escopo acadêmico.

### 4. Compilar

```bash
./mvnw clean package
```

O comando compila o código, executa os testes e gera o JAR em `target/chamados-suporte-0.0.1-SNAPSHOT.jar`.

Para compilar sem executar os testes:

```bash
./mvnw -DskipTests package
```

### 5. Executar os testes

```bash
./mvnw test
```

Resultado registrado neste projeto:

```text
Tests run: 61, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Distribuição dos testes:

| Classe | Testes | Cobertura principal |
|---|---:|---|
| `ChamadoRepositoryTest` | 5 | consultas derivadas, filtros, críticos e contagens |
| `ChamadoMapperTest` | 3 | conversão entidade ↔ DTO e atualização de campos |
| `ChamadoDtoTest` | 2 | serialização/desserialização do contrato JSON |
| `ChamadoServiceTest` | 10 | listagem, filtros, resumo, cadastro, atualização e exclusão |
| `ChamadoConsultaControllerTest` | 15 | endpoints de consulta, filtros, busca, críticos, resumo e erros |
| `ChamadoCadastroControllerTest` | 9 | cadastro, ID do cliente, validações e JSON inválido |
| `ChamadoAtualizacaoExclusaoControllerTest` | 8 | `PUT`, `DELETE`, 404 e validações |
| `DadosIniciaisTest` | 2 | 12 chamados iniciais e idempotência da carga |
| `PersistenciaReinicioTest` | 1 | persistência após reiniciar contexto com banco em arquivo |
| `EnumsTest` | 6 | conversão de prioridade/status e valores inválidos |

Os testes automatizados usam H2 em modo PostgreSQL para serem rápidos e independentes de um banco externo. As evidências manuais foram executadas contra PostgreSQL 17 real.

### 6. Iniciar a aplicação

Com o Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Ou executando o JAR já compilado:

```bash
java -jar target/chamados-suporte-0.0.1-SNAPSHOT.jar
```

Se o PostgreSQL estiver em outra porta ou credencial:

```bash
DB_URL=jdbc:postgresql://localhost:5433/chamados \
DB_USERNAME=chamados \
DB_PASSWORD=chamados \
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

### 7. Encerrar a aplicação e o banco

Para encerrar a aplicação, pressione `Ctrl+C` no terminal ou, se estiver em segundo plano:

```bash
pkill -f chamados-suporte-0.0.1-SNAPSHOT.jar
```

Para parar o PostgreSQL sem apagar os dados:

```bash
docker compose stop postgres
```

Para remover o container e a rede, mantendo o volume:

```bash
docker compose down
```

Para apagar também os dados persistidos:

```bash
docker compose down -v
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
| PUT | `/chamados/{id}` | Atualiza um chamado existente | 200 |
| DELETE | `/chamados/{id}` | Exclui um chamado existente | 204 |

### GET `/chamados`

Retorna todos os chamados persistidos, ordenados por ID.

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

A comparação ignora maiúsculas e minúsculas e é feita no banco por `findBySetorIgnoreCase`.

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

A busca verifica se o título contém o texto informado, ignorando maiúsculas e minúsculas, por meio de `findByTituloContainingIgnoreCase`.

```bash
curl -s "http://localhost:8080/chamados/busca?texto=impressora"
```

Resposta: HTTP 200 com os chamados correspondentes. Sem correspondência, retorna `[]` com HTTP 200. Texto ausente ou em branco retorna HTTP 400.

### GET `/chamados/criticos`

Retorna somente chamados com prioridade `ALTA` **e** status diferente de `RESOLVIDO`, usando `findByPrioridadeAndStatusNot`.

```bash
curl -s http://localhost:8080/chamados/criticos
```

Resposta: HTTP 200 com os chamados críticos. Se não houver nenhum, retorna `[]` com HTTP 200.

### GET `/chamados/resumo`

Retorna as quantidades por status e o total efetivo do banco.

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
| `total` | Quantidade total de chamados persistidos |

As contagens são obtidas por `countByStatus` e `count()` no Repository, sem carregar todos os registros para calcular o resumo.

### POST `/chamados`

Cadastra um chamado. O cliente não deve enviar `id`; o PostgreSQL gera o identificador.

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

### PUT `/chamados/{id}`

Atualiza integralmente um chamado existente. O `id` vem do caminho e não é alterado. Se o corpo trouxer `id`, ele deve ser igual ao do caminho; caso contrário, a API responde HTTP 400.

```bash
curl -s -i -X PUT http://localhost:8080/chamados/2 \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Impressora do Financeiro reparada",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "MEDIA",
    "status": "RESOLVIDO"
  }'
```

Resposta: HTTP 200 com o chamado atualizado. O registro existente é alterado no banco; nenhum novo chamado é criado. Se o ID não existir, HTTP 404. Corpo inválido retorna HTTP 400.

Exemplo de resposta:

```json
{
  "id": 2,
  "titulo": "Impressora do Financeiro reparada",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "MEDIA",
  "status": "RESOLVIDO"
}
```

### DELETE `/chamados/{id}`

Exclui permanentemente o chamado do banco.

```bash
curl -s -i -X DELETE http://localhost:8080/chamados/2
```

Resposta: HTTP 204 No Content, sem corpo. Se o ID não existir, HTTP 404. Após a exclusão, `GET /chamados/{id}` retorna HTTP 404 e o chamado não aparece mais em `GET /chamados`.

### Formato dos erros

Erros de consulta, cadastro, atualização e exclusão usam o mesmo JSON:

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
| 200 | Consulta, filtro, resumo ou atualização com sucesso |
| 201 | Chamado cadastrado com sucesso |
| 204 | Chamado excluído com sucesso, sem corpo |
| 400 | Parâmetro ausente/inválido, campo inválido, ID divergente, ID enviado no cadastro ou JSON malformado |
| 404 | Chamado não encontrado em consulta, atualização ou exclusão |
| 500 | Erro inesperado não tratado especificamente |

## Persistência no PostgreSQL

### Como o Spring Data JPA substituiu o armazenamento em memória

No Trabalho 01, o `ChamadoStore` mantinha um `ArrayList<Chamado>` no heap da JVM. Nesta versão:

- `Chamado` é uma entidade JPA mapeada para a tabela `chamados`.
- `ChamadoRepository extends JpaRepository<Chamado, Long>` fornece `findAll`, `findById`, `save`, `delete`, `count` e consultas derivadas.
- `ChamadoService` concentra as regras e transações.
- O controller não conhece o banco; ele recebe e devolve DTOs.
- Nenhuma coleção em memória é usada como fonte de verdade.

Fluxo de uma requisição:

```text
HTTP -> ChamadoController -> ChamadoService -> ChamadoRepository
     -> Hibernate/JPA -> PostgreSQL
```

Ao iniciar, o Hibernate valida/atualiza o esquema (`ddl-auto=update`). A tabela é criada na primeira execução:

```sql
CREATE TABLE chamados (
  id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
  titulo VARCHAR(200) NOT NULL,
  solicitante VARCHAR(120) NOT NULL,
  setor VARCHAR(120) NOT NULL,
  prioridade VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL
);
```

### Como funciona a permanência após reiniciar

Os dados ficam no volume Docker `chamados_postgres_data`, não no processo Java. Quando a aplicação é encerrada:

- o pool de conexões é fechado;
- o Hibernate é encerrado;
- os dados continuam no PostgreSQL.

Ao iniciar novamente, a aplicação lê os mesmos registros. Cadastros feitos por `POST`, alterações feitas por `PUT` e exclusões feitas por `DELETE` permanecem. A carga inicial só ocorre quando `repository.count() == 0`; portanto, reinicializações não duplicam os 12 chamados fictícios nem apagam dados do usuário.

### Carga inicial idempotente

`DadosIniciais` implementa `ApplicationRunner`. Ao iniciar:

1. consulta `repository.count()`;
2. se o banco estiver vazio, salva 12 chamados de demonstração;
3. se já houver qualquer chamado, não insere nada.

Em um banco vazio, os IDs gerados são 1 a 12, preservando as evidências e os filtros da v1.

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

## Entidade JPA e DTO: qual é a diferença neste projeto?

| Item | Entidade JPA | DTO |
|---|---|---|
| Classe | `Chamado` | `ChamadoRequest` e `ChamadoResponse` |
| Responsabilidade | Representar a tabela `chamados` e ser gerenciada pelo Hibernate | Representar o contrato JSON de entrada e saída |
| Anotações | `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Enumerated` | Bean Validation em `ChamadoRequest`; record simples em `ChamadoResponse` |
| Mutabilidade | Mutável, com construtor sem argumentos e getters/setters | `ChamadoRequest` é record de entrada; `ChamadoResponse` é record imutável de saída |
| Exposta ao cliente? | Não | Sim |
| Pode mudar sem quebrar a API? | Sim, desde que o mapper seja ajustado | Não, pois é o contrato público |

O `ChamadoMapper` faz a conversão explícita:

- `toEntity(ChamadoRequest)`: cria uma entidade a partir do DTO de entrada;
- `toResponse(Chamado)`: cria o DTO de saída a partir da entidade;
- `aplicarAtualizacao(Chamado, ChamadoRequest)`: altera a entidade gerenciada no `PUT`.

Assim, a API não serializa a entidade diretamente e não expõe detalhes internos de persistência.

## Estrutura do projeto

```text
src/main/java/br/com/suporte/chamados/
  ChamadosApplication.java
  controller/
    ChamadoController.java
    ApiExceptionHandler.java
    dto/
      ChamadoRequest.java
      ChamadoResponse.java
      ResumoResponse.java
      ErroResponse.java
  exception/
    ChamadoNaoEncontradoException.java
    ParametroInvalidoException.java
  mapper/
    ChamadoMapper.java
  model/
    Chamado.java
    Prioridade.java
    StatusChamado.java
  repository/
    ChamadoRepository.java
  service/
    ChamadoService.java
  data/
    DadosIniciais.java
src/main/resources/
  application.properties
src/test/java/br/com/suporte/chamados/
  controller/
    ChamadoConsultaControllerTest.java
    ChamadoCadastroControllerTest.java
    ChamadoAtualizacaoExclusaoControllerTest.java
    dto/ChamadoDtoTest.java
  data/
    DadosIniciaisTest.java
    PersistenciaReinicioTest.java
  mapper/
    ChamadoMapperTest.java
  model/
    EnumsTest.java
  repository/
    ChamadoRepositoryTest.java
  service/
    ChamadoServiceTest.java
src/test/resources/
  application.properties
docker-compose.yml
docs/
  evidencias-testes.md
```

## Análise técnica

### 1. Como o Spring Boot recebe e processa requisições HTTP?

Ao executar `ChamadosApplication`, a anotação `@SpringBootApplication` habilita a autoconfiguração. O `spring-boot-starter-web` adiciona o Tomcat embutido na porta configurada (`server.port=8080`). O `spring-boot-starter-data-jpa` configura o `DataSource`, o Hibernate e os beans de Repository.

Cada requisição passa pelo `DispatcherServlet`, que escolhe o método do `ChamadoController` conforme verbo e caminho. O controller recebe `@PathVariable`, `@RequestParam` e `@RequestBody`, aciona o `ChamadoService` e devolve DTOs que o Jackson serializa em JSON.

### 2. Qual é a função do Controller?

O `ChamadoController` é a porta de entrada HTTP. Ele:

- mapeia os dez endpoints;
- recebe e valida parâmetros e corpos com `@Valid`;
- converte erros de parâmetro em exceções específicas;
- delega a regra de negócio ao `ChamadoService`;
- retorna `ResponseEntity` com os status 200, 201 e 204;
- deixa o `ApiExceptionHandler` transformar exceções em respostas 400 e 404.

O controller não acessa o Repository nem manipula entidades JPA diretamente.

### 3. Qual é a função do Service?

O `ChamadoService` concentra as regras de negócio e o limite transacional:

- leitura com `@Transactional(readOnly = true)`;
- escrita com `@Transactional`;
- validação de ID enviado no cadastro;
- validação de divergência de ID no `PUT`;
- busca da entidade ou lançamento de `ChamadoNaoEncontradoException`;
- conversão entre entidade e DTO por meio do mapper;
- cálculo do resumo com contagens do Repository.

### 4. Qual é a função do Repository?

`ChamadoRepository` estende `JpaRepository<Chamado, Long>` e cobre:

| Método | Uso |
|---|---|
| `findAll()` | listagem |
| `findById(id)` | consulta por ID |
| `save(entity)` | cadastro e atualização |
| `delete(entity)` | exclusão |
| `count()` | total e verificação da carga inicial |
| `findBySetorIgnoreCase` | filtro por setor |
| `findByPrioridade` | filtro por prioridade |
| `findByTituloContainingIgnoreCase` | busca por título |
| `findByPrioridadeAndStatusNot` | chamados críticos |
| `countByStatus` | resumo por status |

As consultas são derivadas do nome do método; o Spring Data JPA gera a JPQL/SQL executada pelo Hibernate.

### 5. Como ocorre a conversão entre objetos Java e JSON?

O Spring MVC usa o Jackson para converter JSON em `ChamadoRequest` e DTOs em JSON. Os campos `prioridade` e `status` são recebidos como `String` e convertidos explicitamente pelos métodos `Prioridade.from` e `StatusChamado.from`, permitindo comparação sem diferenciar caixa e mensagens de erro amigáveis. Na saída, `ChamadoResponse` serializa os enums como texto (`"ALTA"`, `"ABERTO"`).

### 6. Como `PUT` e `DELETE` funcionam?

`PUT /chamados/{id}`:

1. o controller recebe o `id` do caminho e o `ChamadoRequest` do corpo;
2. o service valida se o `id` do corpo, quando presente, é igual ao do caminho;
3. o service busca a entidade no Repository; se não existir, lança 404;
4. o mapper altera os campos da entidade gerenciada;
5. `repository.save` faz `UPDATE` na mesma linha, preservando o ID;
6. a resposta é HTTP 200 com o `ChamadoResponse` atualizado.

`DELETE /chamados/{id}`:

1. o controller recebe o `id`;
2. o service busca a entidade; se não existir, lança 404;
3. `repository.delete` remove a linha;
4. a resposta é HTTP 204, sem corpo.

### 7. Por que os dados agora permanecem após reiniciar?

Porque a fonte de verdade é o PostgreSQL, não o heap da JVM. O volume Docker mantém os arquivos do banco. Ao reiniciar a aplicação, o Hibernate abre novas conexões e o Repository lê os dados existentes. A carga inicial verifica `count() == 0` antes de inserir, então não recria nem duplica registros. As evidências em `docs/evidencias-testes.md` mostram cadastro e atualização sobrevivendo a um reinício e exclusão permanecendo após outro reinício.

## Limitações

- **Sem autenticação/autorização:** a API não controla acesso de usuários.
- **Sem frontend:** o escopo é somente a API REST.
- **Sem relacionamentos JPA:** não há entidades associadas (por exemplo, usuário, categoria ou histórico).
- **Sem paginação:** a listagem retorna todos os chamados.
- **`ddl-auto=update`:** adequado ao escopo acadêmico, mas migrações versionadas seriam preferíveis em produção.
- **Instância única:** não há lock distribuído nem tratamento de concorrência entre múltiplas instâncias.
- **Testes com H2:** a suíte automatizada usa H2 em modo PostgreSQL; o comportamento real do PostgreSQL é comprovado pelas evidências manuais.
- **Dados de demonstração:** a carga inicial só ocorre com o banco vazio; em um banco já populado, os 12 registros não são recriados.

## Testes e evidências

- Testes automatizados: `./mvnw test` — **61 testes, 0 falhas, 0 erros**.
- Evidências reais contra PostgreSQL 17: [docs/evidencias-testes.md](docs/evidencias-testes.md), cobrindo os 10 cenários obrigatórios, os 404 de `PUT`/`DELETE` e a persistência após reiniciar a aplicação.
- Especificações OpenSpec:
  - [change da evolução](openspec/changes/evolucao-jpa-postgresql-crud-dtos/)
  - [especificações principais](openspec/specs/chamados/)
  - [change arquivada do Trabalho 01](openspec/changes/archive/2026-11-05-api-chamados-suporte/)

As evidências foram obtidas com a aplicação em execução em `http://localhost:8080`, PostgreSQL em `localhost:5433` (porta de host ajustada para evitar conflito com outro serviço local) e `curl`, registrando método, URL, corpo, status HTTP e resposta JSON de cada requisição.
