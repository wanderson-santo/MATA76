# Spec Delta

## MODIFIED Requirements

### Requirement: Listagem de todos os chamados
A API SHALL disponibilizar `GET /chamados` para retornar, em JSON, todos os chamados existentes no repositório persistente.

#### Scenario: Listagem com chamados cadastrados
- **WHEN** uma requisição `GET /chamados` é enviada
- **THEN** a API responde HTTP 200 com um array JSON contendo todos os chamados persistidos
- **AND** cada item contém `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`

#### Scenario: Listagem sem chamados
- **WHEN** não existem chamados persistidos e uma requisição `GET /chamados` é enviada
- **THEN** a API responde HTTP 200 com um array JSON vazio

#### Scenario: Listagem reflete alterações persistidas
- **WHEN** um chamado é cadastrado, atualizado ou excluído com sucesso
- **THEN** a listagem seguinte reflete a alteração realizada no banco de dados

### Requirement: Consulta de chamado por identificador
A API SHALL disponibilizar `GET /chamados/{id}` para retornar o chamado persistido cujo identificador corresponda ao valor informado.

#### Scenario: Chamado encontrado
- **WHEN** existe um chamado persistido com o `id` informado
- **THEN** a API responde HTTP 200 com a representação JSON desse chamado

#### Scenario: Chamado não encontrado
- **WHEN** não existe chamado persistido com o `id` informado
- **THEN** a API responde HTTP 404 com uma mensagem de erro compreensível

#### Scenario: Identificador não numérico
- **WHEN** o valor informado em `/chamados/{id}` não é um número inteiro válido
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

### Requirement: Filtro por setor
A API SHALL disponibilizar `GET /chamados/setor?nome=<setor>` para retornar os chamados persistidos cujo setor corresponda ao valor informado, ignorando diferenças entre letras maiúsculas e minúsculas.

#### Scenario: Setor informado com caixa diferente
- **WHEN** uma requisição `GET /chamados/setor?nome=financeiro` é enviada e existem chamados do setor `Financeiro`
- **THEN** a API responde HTTP 200 com todos os chamados desse setor
- **AND** a comparação não diferencia maiúsculas de minúsculas

#### Scenario: Setor sem chamados
- **WHEN** o setor informado é válido, mas não possui chamados cadastrados
- **THEN** a API responde HTTP 200 com um array JSON vazio

#### Scenario: Parâmetro de setor ausente
- **WHEN** a requisição `GET /chamados/setor` é enviada sem o parâmetro `nome`
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

### Requirement: Filtro por prioridade
A API SHALL disponibilizar `GET /chamados/prioridade?nivel=<prioridade>` para retornar os chamados persistidos da prioridade informada, aceitando `BAIXA`, `MEDIA` e `ALTA` independentemente de maiúsculas e minúsculas.

#### Scenario: Prioridade informada em minúsculas
- **WHEN** uma requisição `GET /chamados/prioridade?nivel=alta` é enviada
- **THEN** a API responde HTTP 200 com todos os chamados de prioridade `ALTA`

#### Scenario: Prioridade inválida
- **WHEN** o valor de `nivel` não corresponde a `BAIXA`, `MEDIA` ou `ALTA`
- **THEN** a API responde HTTP 400
- **AND** a mensagem informa os valores aceitos

#### Scenario: Parâmetro de prioridade ausente
- **WHEN** a requisição `GET /chamados/prioridade` é enviada sem o parâmetro `nivel`
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

### Requirement: Busca por título
A API SHALL disponibilizar `GET /chamados/busca?texto=<texto>` para retornar os chamados persistidos cujo título contenha o texto informado, ignorando diferenças entre letras maiúsculas e minúsculas.

#### Scenario: Texto presente no título
- **WHEN** uma requisição `GET /chamados/busca?texto=impressora` é enviada e existem títulos contendo `Impressora`
- **THEN** a API responde HTTP 200 com todos os chamados cujo título contém o texto
- **AND** a comparação não diferencia maiúsculas de minúsculas

#### Scenario: Texto sem correspondência
- **WHEN** nenhum título contém o texto informado
- **THEN** a API responde HTTP 200 com um array JSON vazio

#### Scenario: Parâmetro de busca ausente ou vazio
- **WHEN** a requisição `GET /chamados/busca` é enviada sem `texto` ou com `texto` em branco
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

### Requirement: Listagem de chamados críticos
A API SHALL disponibilizar `GET /chamados/criticos` para retornar exclusivamente os chamados persistidos que tenham prioridade `ALTA` e status diferente de `RESOLVIDO`.

#### Scenario: Seleção combina prioridade e status
- **WHEN** existem chamados `ALTA` com status `ABERTO`, `ALTA` com status `EM_ANDAMENTO`, `ALTA` com status `RESOLVIDO`, `MEDIA` com status `ABERTO` e `BAIXA` com status `ABERTO`
- **THEN** a API responde HTTP 200 com apenas os chamados `ALTA` cujo status é `ABERTO` ou `EM_ANDAMENTO`
- **AND** chamados `ALTA` resolvidos e chamados de outras prioridades não são retornados

#### Scenario: Nenhum chamado crítico
- **WHEN** não existe chamado com prioridade `ALTA` e status diferente de `RESOLVIDO`
- **THEN** a API responde HTTP 200 com um array JSON vazio

### Requirement: Resumo quantitativo dos chamados
A API SHALL disponibilizar `GET /chamados/resumo` para retornar as quantidades de chamados persistidos por status e o total efetivo, usando as propriedades `abertos`, `emAndamento`, `resolvidos` e `total`.

#### Scenario: Resumo calculado sobre a coleção
- **WHEN** uma requisição `GET /chamados/resumo` é enviada
- **THEN** a API responde HTTP 200 com um objeto JSON contendo `abertos`, `emAndamento`, `resolvidos` e `total`
- **AND** `abertos` corresponde à quantidade de chamados com status `ABERTO`
- **AND** `emAndamento` corresponde à quantidade de chamados com status `EM_ANDAMENTO`
- **AND** `resolvidos` corresponde à quantidade de chamados com status `RESOLVIDO`
- **AND** `total` corresponde à quantidade efetiva de chamados persistidos

### Requirement: Formato JSON dos erros de consulta
A API SHALL retornar erros de consulta em JSON com as propriedades `status`, `erro`, `mensagem` e `caminho`, preservando o código HTTP correspondente.

#### Scenario: Erro de recurso não encontrado
- **WHEN** uma consulta retorna HTTP 404
- **THEN** o corpo JSON contém `status` igual a 404, uma descrição curta em `erro`, uma `mensagem` compreensível e o `caminho` da requisição
