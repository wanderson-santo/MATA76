# Tasks

## 1. Dependências e configuração do banco

- [x] 1.1 Adicionar `spring-boot-starter-data-jpa` e o driver PostgreSQL ao `pom.xml`, mantendo as dependências existentes; verificar com `./mvnw -q -DskipTests compile`.
- [x] 1.2 Configurar `application.properties` com URL, usuário e senha do PostgreSQL via variáveis de ambiente e `spring.jpa.hibernate.ddl-auto=update`; verificar que a aplicação lê os valores padrão sem erro de configuração.
- [x] 1.3 Criar `docker-compose.yml` com PostgreSQL 17, banco `chamados`, usuário `chamados` e volume persistente; verificar com `docker compose config` e `docker compose up -d postgres` seguido de `pg_isready`.

## 2. Entidade JPA, Repository e carga inicial

- [x] 2.1 Converter `Chamado` de record para classe JPA com `@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = IDENTITY)`, `@Enumerated(EnumType.STRING)` e construtor sem argumentos; verificar com `./mvnw -q -DskipTests compile`.
- [x] 2.2 Criar `ChamadoRepository extends JpaRepository<Chamado, Long>` com `findBySetorIgnoreCase`, `findByPrioridade`, `findByTituloContainingIgnoreCase`, `findByPrioridadeAndStatusNot` e `countByStatus`; verificar com teste de Repository que cada consulta retorna os registros esperados.
- [x] 2.3 Adaptar `DadosIniciais` para persistir os 12 chamados somente quando `repository.count() == 0`; verificar com teste de integração que a primeira carga contém 12 registros, a segunda execução não duplica e os dados do usuário são preservados.
- [x] 2.4 Remover `ChamadoStore` e seus testes, mantendo o projeto compilando; verificar com `grep -R "ChamadoStore" src` sem ocorrências e `./mvnw -q -DskipTests compile`.

## 3. DTOs, mapper e camada Service

- [x] 3.1 Criar `ChamadoResponse` com `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status` e ajustar `ChamadoRequest` para os campos de entrada; verificar com teste de serialização/desserialização JSON.
- [x] 3.2 Criar `ChamadoMapper` com mapeamento explícito `toEntity`, `toResponse` e `aplicarAtualizacao`; verificar com testes unitários de conversão nos dois sentidos e de atualização de campos.
- [x] 3.3 Criar `ChamadoService` com listagem, busca por ID, filtros, busca por título, críticos, resumo, cadastro, atualização e exclusão, usando apenas o Repository; verificar com testes de Service cada operação, incluindo exceção para ID inexistente.
- [x] 3.4 Implementar `atualizar` preservando o ID e sem criar duplicata e `excluir` removendo o registro; verificar com testes de Service que a contagem permanece correta após atualização e que o registro some após exclusão.

## 4. Controller e contrato HTTP

- [x] 4.1 Adaptar os endpoints de consulta (`GET /chamados`, por ID, setor, prioridade, busca, críticos e resumo) para usar o Service e retornar `ChamadoResponse`; verificar com testes MockMvc os HTTP 200 e o JSON com os seis campos.
- [x] 4.2 Adaptar `POST /chamados` para usar `ChamadoRequest` e o Service, mantendo HTTP 201, cabeçalho `Location` e rejeição de `id` enviado pelo cliente; verificar com testes MockMvc de sucesso e validação.
- [x] 4.3 Implementar `PUT /chamados/{id}` com HTTP 200, atualização sem duplicata, rejeição de divergência de `id` e HTTP 404 para ID inexistente; verificar com testes MockMvc de sucesso, 404 e corpo inválido.
- [x] 4.4 Implementar `DELETE /chamados/{id}` com HTTP 204 e sem corpo, retornando HTTP 404 para ID inexistente; verificar com testes MockMvc e consulta posterior ao ID excluído.
- [x] 4.5 Ajustar o tratamento de erros para manter o formato `ErroResponse` nos casos 400 e 404 de consulta, cadastro, atualização e exclusão; verificar com testes os corpos `status`, `erro`, `mensagem` e `caminho`.

## 5. Testes de persistência e integração

- [x] 5.1 Configurar `src/test/resources/application.properties` com H2 em modo PostgreSQL, `ddl-auto=create-drop` e isolamento entre classes de teste; verificar que a suíte completa executa sem depender de um PostgreSQL externo.
- [x] 5.2 Criar teste de persistência que cadastra, atualiza e exclui chamados via Service e confirma o estado por novas consultas ao Repository; verificar que cada operação é refletida no banco.
- [x] 5.3 Criar teste de integração que simula reinicialização do contexto e confirma que cadastro e atualização permanecem e que a exclusão não reaparece; verificar que a carga inicial não duplica os 12 chamados.
- [x] 5.4 Executar `./mvnw test` e corrigir falhas até que todos os testes da v1 adaptados e os novos testes passem; registrar a contagem final de testes.

## 6. Documentação e evidências

- [x] 6.1 Atualizar `README.md` com o que mudou em relação ao Trabalho 01, o uso de Spring Data JPA/Repository, a persistência no PostgreSQL, a diferença entre entidade e DTO, o funcionamento de `PUT` e `DELETE` e o passo a passo de configuração e execução; verificar executando os comandos documentados.
- [x] 6.2 Atualizar `docs/evidencias-testes.md` com os 10 cenários obrigatórios, casos 404 de `PUT`/`DELETE`, respostas JSON e explicações, usando execuções reais; verificar que cada status e corpo documentado corresponde à execução.
- [x] 6.3 Executar o roteiro de persistência após reiniciar a aplicação com PostgreSQL real: cadastrar, atualizar, reiniciar, consultar, excluir, reiniciar e confirmar o estado; registrar as saídas no documento de evidências.
- [x] 6.4 Atualizar a seção de estrutura do projeto e a análise técnica do README para refletir controller, service, repository, entidade, DTOs e configuração do banco; verificar que a árvore de arquivos e os nomes citados existem.

## 7. Validação final e OpenSpec

- [x] 7.1 Executar `./mvnw clean verify` e verificar que o build termina com sucesso e todos os testes passam.
- [x] 7.2 Executar `openspec validate evolucao-jpa-postgresql-crud-dtos --strict` e verificar que a change é considerada válida.
- [x] 7.3 Executar um smoke test com `curl` de todos os dez endpoints contra a aplicação com PostgreSQL, conferindo os códigos 200, 201, 204 e 404; registrar o resultado.
- [x] 7.4 Revisar o código para confirmar ausência de `ChamadoStore`, de coleções em memória como fonte de verdade, de autenticação, frontend e relacionamentos JPA; verificar com busca no código e revisão do `pom.xml`.

## Workflow follow-up

- Arquivar o change após a revisão e a aprovação do resultado.
- Sincronizar as specs principais e verificar com `openspec list --specs` e `openspec validate --specs`.
