# Design

## Context

O projeto parte de um diretório sem código de aplicação, com OpenSpec já inicializado e a change `api-chamados-suporte` contendo proposta e specs. O ambiente oferece Java 17 (LTS), Maven 3.6.3 e acesso ao Maven Central; Java 21 não está instalado. A solução deve ser acadêmica, legível e restrita a uma API REST em memória, sem banco de dados, sem JPA, sem camadas Service/Repository, sem autenticação e sem front-end.

As motivações e o escopo funcional estão em `proposal.md`; os comportamentos exigidos estão em `specs/chamados/consulta/spec.md` e `specs/chamados/cadastro/spec.md`.

## Goals / Non-Goals

**Goals:**

- Entregar uma API REST funcional com Spring Boot, compilável com Java 17 e executável via Maven Wrapper.
- Manter o código concentrado em modelo, armazenamento em memória, controller, DTOs e tratamento de erros.
- Garantir dados iniciais determinísticos para demonstrar filtros, chamados críticos e resumo.
- Cobrir os comportamentos com testes automatizados e produzir evidências HTTP reais.

**Non-Goals:**

- Persistência entre reinicializações, banco de dados, JPA/Hibernate, Docker, autenticação e front-end.
- Endpoints de atualização, exclusão ou mudança de status, não previstos nas specs.
- Paginação, ordenação configurável, versionamento de API ou hipermedia.
- Instalação do JDK 21 ou alteração da configuração global da máquina.

## Decisions

### 1. Stack e build

- **Java 17 + Spring Boot 3.5.16 + Maven 3.6.3**, com Maven Wrapper 3.9.x versionado no projeto.
- Justificativa: Java 17 é LTS, já instalado e suportado pelo Spring Boot 3.5; evita alteração global. O Wrapper garante build reproduzível sem depender do Maven do sistema.
- Alternativas: instalar JDK 21 (descartado por exigir autorização e não trazer benefício funcional); Spring Boot 4.x (descartado por maior novidade sem ganho para o escopo).

### 2. Estrutura de pacotes

Pacote base `br.com.suporte.chamados`:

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
src/main/resources/application.properties
src/test/java/br/com/suporte/chamados/
  data/ChamadoStoreTest.java
  controller/ChamadoControllerTest.java
```

Não há camadas Service ou Repository. O `ChamadoStore` é o armazenamento em memória; o controller traduz HTTP e aplica os filtros sobre a coleção.

### 3. Modelo de domínio

- `Chamado` como `record` imutável com `Long id`, `String titulo`, `String solicitante`, `String setor`, `Prioridade prioridade` e `StatusChamado status`.
- `Prioridade` (`BAIXA`, `MEDIA`, `ALTA`) e `StatusChamado` (`ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO`) como enums, com método estático `from(String)` que normaliza com `Locale.ROOT` e lança `ParametroInvalidoException` com os valores aceitos.
- Justificativa: records eliminam boilerplate e o modelo é somente leitura nesta versão; enums impedem valores inválidos no domínio.

### 4. Identificador e armazenamento

- `ChamadoStore` é um `@Component` singleton com `ArrayList<Chamado>` e um contador `long proximoId` iniciado em 1.
- Os métodos de leitura e escrita são `synchronized`; `listar()` devolve `List.copyOf(...)` para impedir alteração externa da coleção.
- `adicionar(...)` incrementa o contador e devolve o `Chamado` criado; o cliente nunca informa o ID.
- Justificativa: sequência numérica simples, segura para o volume acadêmico e previsível para testes e evidências.
- Alternativa descartada: UUID — menos didático e sem necessidade para o escopo.

### 5. Dados iniciais

- `DadosIniciais` é um `@Component` que injeta o store e usa `@PostConstruct` para cadastrar 12 chamados.
- A carga ocorre na inicialização dos beans, antes de o servidor web começar a aceitar requisições; os IDs resultantes são 1 a 12.
- A composição cobre Financeiro, Recursos Humanos, TI e Comercial; as três prioridades e os três status; títulos de computadores, impressoras, redes, sistemas e contas de acesso; e quatro chamados críticos (`ALTA` e não `RESOLVIDO`).
- Justificativa: `@PostConstruct` garante a invariável “dados disponíveis antes de atender requisições” da spec. Um `CommandLineRunner` rodaria depois da subida do servidor embutido.
- Testes de unidade do store instanciam o store vazio; testes de integração usam o contexto completo e, portanto, os dados iniciais.

### 6. Controller e consultas

- `ChamadoController` é anotado com `@RestController` e `@RequestMapping("/chamados")`.
- Os filtros por setor, prioridade, título e chamados críticos são feitos no controller com Java Streams sobre `store.listar()`, usando `equalsIgnoreCase` para setor e `toLowerCase(Locale.ROOT)` para título.
- O resumo é calculado com `Collectors.counting()` por status, e `total` usa `lista.size()` para refletir a coleção efetiva.
- Justificativa: mantém o store focado em armazenamento e evita uma camada de serviço; a lógica é curta e testável via HTTP.

### 7. Cadastro e validação

- `ChamadoRequest` é um `record` com `Long id` (apenas para detectar envio indevido) e os cinco campos obrigatórios.
- `titulo`, `solicitante`, `setor`, `prioridade` e `status` usam `@NotBlank` com mensagens em português; `prioridade` e `status` são recebidos como `String` e convertidos pelos métodos `from`, permitindo comparação sem diferenciar maiúsculas e minúsculas e mensagens de erro amigáveis.
- Se `id` vier não nulo, a API responde HTTP 400 e não adiciona o chamado.
- O controller responde `201 Created` com o chamado criado e cabeçalho `Location: /chamados/{id}`.
- Justificativa: Bean Validation cobre campos ausentes/em branco; a conversão explícita dos enums evita mensagens genéricas do Jackson e atende à spec de erro.

### 8. Tratamento de erros

- `ApiExceptionHandler` com `@RestControllerAdvice` centraliza as respostas de erro no formato `ErroResponse(status, erro, mensagem, caminho)`.
- Mapeamentos:
  - `ChamadoNaoEncontradoException` → 404;
  - `ParametroInvalidoException` → 400 (prioridade/status inválidos, ID enviado no cadastro);
  - `MethodArgumentNotValidException` → 400 com os campos inválidos;
  - `MissingServletRequestParameterException` → 400 para parâmetro obrigatório ausente;
  - `MethodArgumentTypeMismatchException` → 400 para ID não numérico;
  - `HttpMessageNotReadableException` → 400 para JSON ausente ou malformado.
- Justificativa: respostas consistentes e previsíveis sem introduzir bibliotecas extras; o formato é o mesmo exigido nas duas specs.

### 9. Testes

- `ChamadoStoreTest`: geração sequencial de IDs, busca por ID e isolamento da lista retornada.
- `ChamadoControllerTest`: `@SpringBootTest` + `@AutoConfigureMockMvc`, cobrindo listagem, consulta existente/inexistente, filtros com e sem correspondência, busca textual, críticos, resumo, cadastro, validação e rejeição de ID do cliente.
- As contagens do resumo são comparadas com a listagem real, não com números fixos, reduzindo o acoplamento aos dados iniciais; os testes de filtros usam os dados determinísticos da carga inicial.
- Justificativa: MockMvc exercita o pipeline HTTP do Spring sem abrir porta, mantendo os testes rápidos e reproduzíveis.

### 10. Documentação e evidências

- `README.md` em pt-BR com apresentação, pré-requisitos, execução, endpoints, análise técnica, limitações e link para as evidências.
- `docs/evidencias-testes.md` será preenchido com saídas reais de `curl` contra a aplicação em execução, incluindo método, URL, corpo, status e resposta.
- Justificativa: atende à entrega acadêmica e evita resultados simulados.

## Risks / Trade-offs

- **Perda de dados ao reiniciar** → limitação inerente ao armazenamento em memória; será documentada no README e nas evidências.
- **Concorrência** → acesso ao store é sincronizado e as listas são copiadas; suficiente para o escopo, sem otimizações prematuras.
- **Acoplamento dos testes aos dados iniciais** → testes de filtros usam registros conhecidos da carga; testes de resumo derivam os totais da própria listagem.
- **Mensagens de erro dependentes de validação** → mensagens em português definidas explicitamente nas anotações e nas exceções.
- **Java 17 em vez de 21** → decisão registrada e justificada; o código não usa recursos exclusivos de Java 21.
- **Dados iniciais fixos** → são parte da demonstração acadêmica; qualquer alteração deve manter a cobertura de setores, prioridades, status e categorias exigida pela spec.

## Migration Plan

Não aplicável: projeto novo, sem dados ou clientes existentes. A entrega consiste em criar o projeto e executá-lo localmente; não há rollback de produção.

## Open Questions

Nenhuma pendente. As decisões necessárias para implementar as specs estão resolvidas acima.
