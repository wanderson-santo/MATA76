# Tasks

## 1. Setup do projeto

- [x] 1.1 Criar `pom.xml` com Spring Boot 3.5.16, Java 17, `spring-boot-starter-web`, `spring-boot-starter-validation` e `spring-boot-starter-test`; verificar com `mvn -q -DskipTests compile`.
- [x] 1.2 Criar `ChamadosApplication` e `application.properties` com `spring.application.name=chamados-suporte` e `server.port=8080`; verificar que a aplicação inicia e responde na porta 8080.
- [x] 1.3 Gerar o Maven Wrapper com Maven 3.9.9 e verificar com `./mvnw -version`.
- [x] 1.4 Criar `.gitignore` para `target/`, arquivos de IDE e logs; verificar com `git status` que artefatos de build não aparecem.

## 2. Modelo, enums e armazenamento em memória

- [x] 2.1 Criar o record `Chamado` com `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`; verificar a serialização JSON nos testes de controller.
- [x] 2.2 Criar `Prioridade` (`BAIXA`, `MEDIA`, `ALTA`) e `StatusChamado` (`ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO`) com `from(String)` sem distinção de caixa e mensagem contendo os valores aceitos; verificar com testes unitários de valores válidos, inválidos e caixa alternativa.
- [x] 2.3 Criar `ChamadoStore` como `@Component` com `ArrayList`, contador `long proximoId` iniciado em 1, métodos `synchronized` e `listar()` retornando `List.copyOf`; verificar com `ChamadoStoreTest` a geração sequencial de IDs, a busca por ID e o isolamento da lista retornada.
- [x] 2.4 Criar `DadosIniciais` como `@Component` com `@PostConstruct`, cadastrando 12 chamados que cubram os setores Financeiro, Recursos Humanos, TI e Comercial, as três prioridades, os três status, as cinco categorias de título e pelo menos quatro chamados críticos; verificar com teste de integração que o store contém 12 chamados com essa cobertura.

## 3. Consultas básicas e tratamento de erros

- [x] 3.1 Criar `ErroResponse` (`status`, `erro`, `mensagem`, `caminho`), as exceções `ChamadoNaoEncontradoException` e `ParametroInvalidoException` e o `ApiExceptionHandler` com `@RestControllerAdvice`; verificar com testes os formatos 404 e 400.
- [x] 3.2 Implementar `GET /chamados` retornando todos os chamados em JSON; verificar com teste o HTTP 200, o array com os 12 dados iniciais e os seis campos de cada item.
- [x] 3.3 Implementar `GET /chamados/{id}`; verificar com testes o chamado existente (200), o inexistente (404) e o identificador não numérico (400).

## 4. Filtros e indicadores

- [x] 4.1 Implementar `GET /chamados/setor?nome=...` com comparação `equalsIgnoreCase`; verificar com testes a correspondência em caixa diferente e a lista vazia (HTTP 200) para setor sem chamados.
- [x] 4.2 Implementar `GET /chamados/prioridade?nivel=...` aceitando os enums sem distinção de caixa; verificar com testes a correspondência, o HTTP 400 para valor inválido com os valores aceitos e o HTTP 400 para parâmetro ausente.
- [x] 4.3 Implementar `GET /chamados/busca?texto=...` com comparação sem distinção de caixa; verificar com testes a busca por `impressora`, a lista vazia sem correspondência e o HTTP 400 para texto ausente ou em branco.
- [x] 4.4 Implementar `GET /chamados/criticos` combinando prioridade `ALTA` e status diferente de `RESOLVIDO`; verificar com teste que chamados `ALTA` resolvidos e chamados de outras prioridades não são retornados.
- [x] 4.5 Implementar `GET /chamados/resumo` com `abertos`, `emAndamento`, `resolvidos` e `total`; verificar com teste que as contagens coincidem com a listagem real e que `total` é igual ao tamanho da coleção.

## 5. Cadastro e validações

- [x] 5.1 Criar `ChamadoRequest` com `Long id` e os cinco campos obrigatórios, usando `@NotBlank` com mensagens em português; verificar com testes que campos ausentes ou em branco resultam em HTTP 400 com identificação dos campos.
- [x] 5.2 Rejeitar `id` não nulo no corpo do cadastro com HTTP 400 e mensagem informando que o identificador é gerado pelo servidor; verificar com teste que nenhum chamado é adicionado nesse caso.
- [x] 5.3 Implementar `POST /chamados` com conversão de `prioridade`/`status` pelos métodos `from`, geração sequencial de ID, HTTP 201 e cabeçalho `Location`; verificar com testes o ID gerado, a sequência entre dois cadastros e a consulta posterior do chamado criado.
- [x] 5.4 Tratar prioridade ou status inválido no corpo com HTTP 400 e mensagem contendo os valores aceitos, e JSON ausente/malformado com HTTP 400; verificar com testes cada um desses casos.

## 6. Documentação e evidências

- [x] 6.1 Criar `README.md` em pt-BR com apresentação, funcionalidades, tecnologias, pré-requisitos, instalação/execução, tabela de endpoints, exemplos de `curl`, formato do resumo, formato dos erros, análise técnica, limitações e link para as evidências; verificar executando os exemplos contra a aplicação em execução.
- [x] 6.2 Criar `docs/evidencias-testes.md` com pelo menos 12 requisições `curl` realmente executadas (listagem, ID existente, ID inexistente, setor, prioridade, busca, críticos, resumo, cadastro, consulta posterior, busca sem correspondência e requisição inválida), registrando método, URL, corpo, status e resposta JSON; verificar que cada saída corresponde à execução real.
- [x] 6.3 Registrar no `README.md` o resultado real de `./mvnw test`; verificar que o resumo de testes aprovados corresponde à execução registrada.

## 7. Validação final

- [ ] 7.1 Executar `./mvnw clean verify` e verificar que o build termina com sucesso e todos os testes passam.
- [ ] 7.2 Executar `openspec validate api-chamados-suporte --strict` e verificar que o change é considerado válido.
- [ ] 7.3 Executar um smoke test manual com `curl` de todos os endpoints, incluindo cadastro e consulta por ID; verificar os códigos HTTP e os corpos JSON documentados.
- [ ] 7.4 Revisar o código e as dependências para confirmar a ausência de banco de dados, JPA/Hibernate, camadas Service/Repository, autenticação, front-end e Docker.

## Workflow follow-up

- Arquivar o change após a revisão e a aprovação do resultado.
- Verificar o resultado arquivado com `openspec list --specs` e `openspec validate --specs`.
