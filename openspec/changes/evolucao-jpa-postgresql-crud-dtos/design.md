# Design

## Context

A base atual do Trabalho 01 é uma aplicação Spring Boot 3.5.16 com Java 17, composta por `ChamadoController`, DTOs de entrada/saída, tratamento centralizado de erros, enums de domínio e um `ChamadoStore` singleton que mantém um `ArrayList<Chamado>` em memória. Os dados iniciais são inseridos por `DadosIniciais` com `@PostConstruct`, e não há camadas Service ou Repository nem dependências de banco de dados. O contrato HTTP e os comportamentos da v1 estão em `openspec/specs/chamados/` e devem ser preservados.

A mudança está motivada em `proposal.md` e especificada em `specs/chamados/consulta/spec.md`, `specs/chamados/cadastro/spec.md`, `specs/chamados/atualizacao-exclusao/spec.md` e `specs/chamados/persistencia/spec.md`.

## Goals / Non-Goals

**Goals:**

- Substituir o armazenamento em memória por PostgreSQL com Spring Data JPA, usando Repository como acesso oficial aos dados.
- Manter os oito endpoints e o JSON da v1, acrescentando `PUT` e `DELETE`.
- Introduzir DTOs de requisição e resposta com mapeamento explícito para a entidade JPA.
- Garantir carga inicial idempotente e permanência dos dados após reiniciar a aplicação.
- Cobrir os comportamentos com testes automatizados e evidências reais contra PostgreSQL.

**Non-Goals:**

- Autenticação, autorização, frontend, paginação, versionamento e relacionamentos JPA.
- Migração de dados históricos, pois a v1 não possui banco persistente.
- Uso de `ChamadoStore` ou qualquer coleção em memória como fonte de verdade.
- Alteração dos nomes dos endpoints, dos parâmetros de consulta ou dos campos JSON existentes.

## Decisions

### 1. Dependências e configuração do PostgreSQL

- Adicionar `spring-boot-starter-data-jpa` e o driver `org.postgresql:postgresql` (runtime) ao `pom.xml`, mantendo Spring Web, Validation e Test.
- Configurar `application.properties` com valores padrão para desenvolvimento e sobrescrita por variáveis de ambiente:
  - `spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/chamados}`
  - `spring.datasource.username=${DB_USERNAME:chamados}`
  - `spring.datasource.password=${DB_PASSWORD:chamados}`
  - `spring.jpa.hibernate.ddl-auto=update`
  - `spring.jpa.open-in-view=false`
  - `spring.jpa.properties.hibernate.format_sql=true` (opcional para legibilidade)
- Fornecer `docker-compose.yml` com PostgreSQL 17, banco `chamados`, usuário `chamados` e volume nomeado para persistência.
- Justificativa: variáveis de ambiente permitem execução local, em container ou em CI sem recompilar. `ddl-auto=update` é aceitável para o escopo acadêmico; uma migração versionada seria preferível em produção.
- Alternativas: H2 como banco principal (descartado por não atender ao requisito PostgreSQL); `ddl-auto=create-drop` (descartado por apagar dados a cada parada).

### 2. Entidade JPA

- Converter `Chamado` de `record` para classe mutável anotada com `@Entity` e `@Table(name = "chamados")`.
- Mapear `id` com `@Id` e `@GeneratedValue(strategy = GenerationType.IDENTITY)`, compatível com a coluna serial/identity do PostgreSQL.
- Mapear `prioridade` e `status` com `@Enumerated(EnumType.STRING)` para preservar os valores textuais do contrato.
- Mapear os campos textuais com `@Column(nullable = false)` e construtor sem argumentos exigido pelo JPA, além de construtor de conveniência e getters/setters.
- Justificativa: a entidade representa o modelo persistido e pode ser gerenciada pelo Hibernate; o DTO protege o contrato HTTP de mudanças internas.
- Alternativa: manter record e usar construtor persistente do Hibernate — menos convencional e mais frágil para atualizações.

### 3. Repository

- Criar `ChamadoRepository extends JpaRepository<Chamado, Long>` com consultas derivadas:
  - `findBySetorIgnoreCase(String setor)`
  - `findByPrioridade(Prioridade prioridade)`
  - `findByTituloContainingIgnoreCase(String texto)`
  - `findByPrioridadeAndStatusNot(Prioridade prioridade, StatusChamado status)`
  - `countByStatus(StatusChamado status)`
- Usar `findAll()`, `findById()`, `save()`, `delete()` e `count()` herdados para listagem, busca por ID, escrita e carga inicial.
- Justificativa: consultas derivadas são legíveis e cobrem todos os filtros e agregações exigidos, sem SQL manual.
- Alternativa: `@Query` JPQL — desnecessário para consultas simples; pode ser adotado se algum filtro evoluir.

### 4. Camada Service

- Criar `ChamadoService` anotado com `@Service` e `@Transactional` nos métodos de escrita, concentrando regras de negócio e acesso ao Repository.
- Métodos: `listar`, `buscarPorId`, `buscarPorSetor`, `buscarPorPrioridade`, `buscarPorTitulo`, `listarCriticos`, `resumo`, `criar`, `atualizar` e `excluir`.
- O controller passa a apenas traduzir HTTP, validar parâmetros e delegar ao service.
- Justificativa: separa persistência e regras do transporte HTTP, facilita testes e evita lógica de banco no controller.
- Alternativa: controller acessando Repository diretamente — reduziria uma camada, mas misturaria responsabilidades e dificultaria a reutilização.

### 5. DTOs e mapeamento explícito

- `ChamadoRequest`: DTO de entrada para `POST` e `PUT`, com `Long id` opcional (apenas para detectar envio indevido ou divergência) e os cinco campos obrigatórios com Bean Validation.
- `ChamadoResponse`: novo record de saída com `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`, usado por todos os endpoints que retornam chamados.
- `ChamadoMapper`: componente com métodos explícitos `toEntity(ChamadoRequest)`, `toResponse(Chamado)` e `aplicarAtualizacao(Chamado, ChamadoRequest)`.
- Manter `ResumoResponse` e `ErroResponse` como DTOs de saída.
- Justificativa: o JSON permanece estável e a entidade pode ganhar campos internos sem alterar a API.
- Alternativa: serializar a entidade diretamente — acoplaria o contrato ao banco e exporia detalhes de persistência.

### 6. Endpoints de atualização e exclusão

- `PUT /chamados/{id}`:
  - Buscar o chamado por ID; se ausente, lançar `ChamadoNaoEncontradoException` (HTTP 404).
  - Se o corpo trouxer `id` não nulo e diferente do caminho, lançar `ParametroInvalidoException` (HTTP 400).
  - Validar e normalizar os campos com os mesmos critérios do cadastro.
  - Atualizar a entidade gerenciada e salvar; retornar HTTP 200 com `ChamadoResponse`.
  - O `id` do caminho prevalece e nunca é alterado, evitando duplicata.
- `DELETE /chamados/{id}`:
  - Verificar existência; se ausente, HTTP 404.
  - Excluir via Repository e retornar `ResponseEntity.noContent().build()` (HTTP 204).
- Justificativa: atende exatamente aos códigos HTTP obrigatórios e mantém mensagens de erro consistentes com a v1.

### 7. Carga inicial idempotente

- `DadosIniciais` passa a implementar `ApplicationRunner` (ou `CommandLineRunner`) e injeta `ChamadoRepository`.
- A carga executa somente quando `repository.count() == 0`, salvando os mesmos 12 chamados da v1 em lote.
- Justificativa: `ApplicationRunner` executa após a criação do contexto e antes de a aplicação ser considerada pronta para uso, e a checagem de contagem evita duplicação em reinicializações.
- Alternativa: `@PostConstruct` com Repository — funciona, mas `ApplicationRunner` deixa o ciclo de inicialização explícito e testável.
- Os IDs passam a ser gerados pelo PostgreSQL; em banco vazio, a sequência inicia em 1 e preserva os IDs esperados pelas evidências.

### 8. Testes

- Testes de integração com `@SpringBootTest` e `@AutoConfigureMockMvc`, usando H2 em modo PostgreSQL apenas no profile de teste (`src/test/resources/application.properties` com `jdbc:h2:mem:chamados;MODE=PostgreSQL;DB_CLOSE_DELAY=-1`, `ddl-auto=create-drop`).
- Testes de Repository e Service para persistência, filtros, contagem e atualização/exclusão.
- Testes HTTP cobrindo os dez cenários obrigatórios, os 404 de `GET`/`PUT`/`DELETE`, validações, atualização sem duplicata e exclusão.
- Evidências manuais executadas contra PostgreSQL real via Docker Compose, incluindo reinício da aplicação para comprovar permanência.
- Justificativa: H2 mantém a suíte rápida e isolada; PostgreSQL real valida o requisito de persistência e o comportamento do driver.
- Alternativa: Testcontainers — mais fiel, porém adiciona dependência de Docker e tempo de inicialização; pode ser adotado como evolução.

### 9. Migração da v1 e documentação

- Remover `ChamadoStore` e seus testes; adaptar `DadosIniciais`, controller, testes e README.
- Manter as exceções, o `ApiExceptionHandler` e o formato de erro existentes.
- Atualizar `docs/evidencias-testes.md` com os dez cenários, 404, `PUT`, `DELETE` e reinício da aplicação.
- Justificativa: preserva o máximo da base validada e concentra a mudança no armazenamento, na camada Service e nos DTOs.

## Risks / Trade-offs

- **Diferenças entre H2 e PostgreSQL** → testes de integração com H2 e evidências manuais contra PostgreSQL real; evitar recursos específicos de banco.
- **`ddl-auto=update` em produção** → aceitável no escopo acadêmico; documentar que migrações versionadas seriam usadas em produção.
- **Banco indisponível na inicialização** → a aplicação falha rápido; documentar o passo de subir o PostgreSQL antes de executar.
- **Perda dos dados da v1** → não há dados persistidos na v1; a carga inicial recria os 12 chamados de demonstração.
- **IDs dependentes da sequência do PostgreSQL** → em banco vazio a sequência inicia em 1; testes não devem depender de IDs fixos quando o banco não estiver limpo.
- **Concorrência na carga inicial** → executada uma vez no startup; a checagem de contagem é suficiente para a instância única do escopo.
- **Testes que compartilham contexto** → usar transações ou limpeza de dados entre classes para evitar interferência entre cenários de escrita.

## Migration Plan

1. Adicionar dependências e configuração do PostgreSQL.
2. Converter `Chamado` em entidade JPA e criar `ChamadoRepository`.
3. Criar DTOs de resposta, mapper e camada Service.
4. Adaptar controller, carga inicial e tratamento de erros.
5. Remover `ChamadoStore` e atualizar testes.
6. Subir o PostgreSQL com Docker Compose, executar a aplicação e validar os endpoints.
7. Reiniciar a aplicação e confirmar a permanência de cadastro, atualização e exclusão.
8. Atualizar README e evidências.

**Rollback:** reverter os arquivos para a versão do Trabalho 01 e remover as dependências de JPA/PostgreSQL; como não há migração de dados de produção, o rollback é apenas de código e configuração.

## Open Questions

Nenhuma pendente. As decisões necessárias para implementar as specs estão resolvidas acima.
