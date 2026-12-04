# Spec Delta

## Purpose

Permitir a atualização e a exclusão de chamados de suporte técnico por identificador, garantindo que o registro persistido seja alterado ou removido sem criar duplicatas.

## ADDED Requirements

### Requirement: Atualização de chamado existente
A API SHALL disponibilizar `PUT /chamados/{id}` para atualizar integralmente um chamado existente a partir de um corpo JSON com `titulo`, `solicitante`, `setor`, `prioridade` e `status`.

#### Scenario: Atualização válida
- **WHEN** uma requisição `PUT /chamados/{id}` é enviada com um `id` existente e um corpo JSON válido
- **THEN** a API responde HTTP 200 com o chamado atualizado em JSON
- **AND** o `id` do chamado permanece o mesmo informado no caminho
- **AND** os campos retornados correspondem aos valores enviados
- **AND** a quantidade total de chamados não aumenta, pois o registro existente é atualizado

#### Scenario: Atualização visível em consulta posterior
- **WHEN** um chamado é atualizado com sucesso por `PUT /chamados/{id}`
- **THEN** uma requisição `GET /chamados/{id}` retorna HTTP 200 com os dados atualizados
- **AND** os dados atualizados permanecem disponíveis após reiniciar a aplicação

#### Scenario: Atualização de chamado inexistente
- **WHEN** uma requisição `PUT /chamados/{id}` é enviada com um `id` que não existe
- **THEN** a API responde HTTP 404 com uma mensagem de erro compreensível

#### Scenario: Corpo inválido na atualização
- **WHEN** o corpo do `PUT /chamados/{id}` não contém todos os campos obrigatórios, contém texto em branco ou apresenta prioridade/status inválido
- **THEN** a API responde HTTP 400 com uma mensagem que identifica o problema
- **AND** o chamado existente permanece inalterado

#### Scenario: Identificador do corpo divergente do caminho
- **WHEN** o corpo do `PUT /chamados/{id}` informa um `id` diferente do `id` do caminho
- **THEN** a API responde HTTP 400 com uma mensagem informando a divergência

### Requirement: Exclusão de chamado existente
A API SHALL disponibilizar `DELETE /chamados/{id}` para remover permanentemente o chamado cujo identificador corresponda ao valor informado.

#### Scenario: Exclusão válida
- **WHEN** uma requisição `DELETE /chamados/{id}` é enviada com um `id` existente
- **THEN** a API responde HTTP 204 sem corpo de resposta
- **AND** o chamado deixa de ser retornado por `GET /chamados`
- **AND** uma consulta posterior a `GET /chamados/{id}` responde HTTP 404
- **AND** a exclusão permanece efetiva após reiniciar a aplicação

#### Scenario: Exclusão de chamado inexistente
- **WHEN** uma requisição `DELETE /chamados/{id}` é enviada com um `id` que não existe
- **THEN** a API responde HTTP 404 com uma mensagem de erro compreensível

#### Scenario: Identificador não numérico na atualização ou exclusão
- **WHEN** o valor informado em `PUT /chamados/{id}` ou `DELETE /chamados/{id}` não é um número inteiro válido
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

### Requirement: Formato JSON dos erros de atualização e exclusão
A API SHALL retornar erros de atualização e exclusão em JSON com as propriedades `status`, `erro`, `mensagem` e `caminho`, preservando o código HTTP correspondente.

#### Scenario: Erro em operação de escrita
- **WHEN** uma atualização ou exclusão é rejeitada com HTTP 400 ou 404
- **THEN** o corpo JSON contém o `status` correspondente, uma descrição curta em `erro`, uma `mensagem` compreensível e o `caminho` da requisição
