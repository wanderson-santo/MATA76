# Proposal

## Why

A API de chamados do Trabalho 01 mantém os dados em uma coleção Java em memória, o que impede a permanência das informações após o encerramento da aplicação e limita a evolução do CRUD. É necessário migrar a fonte de verdade para um banco PostgreSQL acessado por Spring Data JPA, preservando integralmente o contrato HTTP já validado e ampliando-o com atualização e exclusão.

## What Changes

- Adicionar persistência permanente em PostgreSQL com Spring Data JPA, entidade JPA e interface `Repository`, substituindo `ChamadoStore` e o `ArrayList` como fonte de verdade.
- Manter os oito endpoints existentes (`GET /chamados`, `GET /chamados/{id}`, filtros por setor e prioridade, busca por título, críticos, resumo e `POST /chamados`) com os mesmos caminhos, parâmetros, corpos JSON e códigos HTTP.
- Adicionar `PUT /chamados/{id}` para atualizar um chamado existente sem criar duplicata, retornando HTTP 200; ID inexistente retorna HTTP 404.
- Adicionar `DELETE /chamados/{id}` para remover um chamado existente, retornando HTTP 204; ID inexistente retorna HTTP 404.
- Introduzir DTO de requisição para cadastro/atualização e DTO de resposta para desacoplar o contrato HTTP da entidade JPA, com mapeamento explícito entre eles.
- Implementar carga inicial idempotente de pelo menos 10 chamados fictícios, sem duplicar registros a cada reinicialização.
- Atualizar testes automatizados e evidências HTTP para cobrir os dez cenários obrigatórios, os casos 404 e a persistência após reiniciar a aplicação.
- Atualizar o `README.md` com a migração, a configuração do PostgreSQL, a diferença entre entidade e DTO e o funcionamento de `PUT` e `DELETE`.

**Fora do escopo:** frontend, autenticação/autorização, relacionamentos entre entidades JPA, paginação, versionamento de API, Docker obrigatório e alteração dos nomes ou da semântica dos endpoints da v1.

## Capabilities

### New Capabilities

- `chamados/atualizacao-exclusao`: atualização e exclusão de chamados por identificador, com HTTP 200 e 204 em caso de sucesso e HTTP 404 para ID inexistente.
- `chamados/persistencia`: PostgreSQL e Spring Data JPA como fonte de verdade, carga inicial idempotente e permanência dos dados após reiniciar a aplicação.

### Modified Capabilities

- `chamados/consulta`: as consultas, filtros, críticos e resumo passam a ler do repositório persistente e a responder com DTO, mantendo o contrato JSON e os códigos HTTP da v1.
- `chamados/cadastro`: o cadastro passa a gravar no PostgreSQL via repositório, usa DTO de requisição e resposta e mantém as validações e o HTTP 201 da v1, com carga inicial sem duplicação.

## Impact

- **Código:** `pom.xml`, `application.properties`, entidade `Chamado` convertida de record para classe JPA, novo `ChamadoRepository`, camada `service`, controller e DTOs atualizados, remoção de `ChamadoStore` e adaptação de `DadosIniciais`.
- **API:** dois novos endpoints (`PUT` e `DELETE`) e manutenção dos oito endpoints existentes; respostas JSON permanecem compatíveis.
- **Dependências:** `spring-boot-starter-data-jpa` e driver PostgreSQL.
- **Infraestrutura:** banco PostgreSQL local ou via Docker Compose, com configuração por variáveis de ambiente e valores padrão para desenvolvimento.
- **Testes e documentação:** novos testes de persistência, atualização, exclusão e 404; README e `docs/evidencias-testes.md` revisados.
- **Compatibilidade:** nenhuma funcionalidade da v1 é removida; dados de demonstração continuam disponíveis na primeira inicialização.
