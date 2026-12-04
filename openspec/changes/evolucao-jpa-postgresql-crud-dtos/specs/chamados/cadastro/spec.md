# Spec Delta

## MODIFIED Requirements

### Requirement: Carga inicial de chamados
A aplicação SHALL inserir automaticamente, durante a inicialização e antes de atender requisições, pelo menos 10 chamados fictícios no banco de dados quando ele estiver vazio, sem duplicar registros em inicializações seguintes.

#### Scenario: Dados disponíveis após a inicialização
- **WHEN** a aplicação termina de iniciar com o banco vazio
- **THEN** o banco contém pelo menos 10 chamados
- **AND** todos possuem identificadores únicos
- **AND** os dados incluem os setores Financeiro, Recursos Humanos, TI e Comercial
- **AND** os dados incluem as prioridades `BAIXA`, `MEDIA` e `ALTA`
- **AND** os dados incluem os status `ABERTO`, `EM_ANDAMENTO` e `RESOLVIDO`
- **AND** os títulos abrangem computadores, impressoras, redes, sistemas e contas de acesso
- **AND** existe pelo menos um chamado crítico, com prioridade `ALTA` e status diferente de `RESOLVIDO`

#### Scenario: Reinicialização não duplica a carga inicial
- **WHEN** a aplicação reinicia com os chamados iniciais já persistidos
- **THEN** nenhum chamado fictício é inserido novamente
- **AND** os chamados cadastrados ou alterados pelo usuário são preservados

### Requirement: Cadastro de chamado
A API SHALL disponibilizar `POST /chamados` para criar e persistir um chamado a partir de um corpo JSON com `titulo`, `solicitante`, `setor`, `prioridade` e `status`, gerando o identificador no servidor.

#### Scenario: Cadastro válido
- **WHEN** uma requisição `POST /chamados` recebe um JSON válido com todos os campos obrigatórios
- **THEN** a API responde HTTP 201 com o chamado criado em JSON
- **AND** o chamado retornado contém um `id` numérico gerado pelo servidor
- **AND** os demais campos correspondem aos valores enviados
- **AND** o chamado é gravado no banco de dados e pode ser consultado em `GET /chamados/{id}`
- **AND** o chamado permanece disponível após reiniciar a aplicação

#### Scenario: Identificadores sequenciais e únicos
- **WHEN** dois chamados válidos são cadastrados em sequência
- **THEN** cada chamado recebe um identificador único
- **AND** o segundo identificador é maior que o primeiro

### Requirement: Campos obrigatórios no cadastro
A API SHALL rejeitar com HTTP 400 o cadastro que não informe `titulo`, `solicitante`, `setor`, `prioridade` e `status`, ou que informe texto em branco nos campos textuais.

#### Scenario: Campo obrigatório ausente
- **WHEN** o corpo do `POST /chamados` não contém um ou mais campos obrigatórios
- **THEN** a API responde HTTP 400
- **AND** a mensagem de erro identifica os campos inválidos

#### Scenario: Campo textual em branco
- **WHEN** `titulo`, `solicitante` ou `setor` é enviado vazio ou apenas com espaços
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

#### Scenario: Corpo ausente ou JSON malformado
- **WHEN** a requisição não possui corpo ou o JSON não pode ser interpretado
- **THEN** a API responde HTTP 400 com uma mensagem de erro compreensível

### Requirement: Rejeição de identificador fornecido pelo cliente
A API SHALL rejeitar com HTTP 400 qualquer cadastro que envie um `id` não nulo no corpo da requisição, pois o identificador é de responsabilidade exclusiva do servidor.

#### Scenario: Cliente tenta definir o identificador
- **WHEN** o corpo do `POST /chamados` contém `id` com valor não nulo
- **THEN** a API responde HTTP 400 com uma mensagem informando que o identificador é gerado pelo servidor
- **AND** nenhum chamado é persistido

### Requirement: Validação de prioridade e status
A API SHALL aceitar apenas os valores `BAIXA`, `MEDIA` e `ALTA` para `prioridade` e `ABERTO`, `EM_ANDAMENTO` e `RESOLVIDO` para `status` no cadastro.

#### Scenario: Prioridade inválida no cadastro
- **WHEN** o corpo do `POST /chamados` contém uma prioridade diferente de `BAIXA`, `MEDIA` ou `ALTA`
- **THEN** a API responde HTTP 400
- **AND** a mensagem informa os valores aceitos

#### Scenario: Status inválido no cadastro
- **WHEN** o corpo do `POST /chamados` contém um status diferente de `ABERTO`, `EM_ANDAMENTO` ou `RESOLVIDO`
- **THEN** a API responde HTTP 400
- **AND** a mensagem informa os valores aceitos

### Requirement: Formato JSON dos erros de cadastro
A API SHALL retornar erros de cadastro em JSON com as propriedades `status`, `erro`, `mensagem` e `caminho`, preservando o código HTTP correspondente.

#### Scenario: Erro de validação no cadastro
- **WHEN** um cadastro é rejeitado com HTTP 400
- **THEN** o corpo JSON contém `status` igual a 400, uma descrição curta em `erro`, uma `mensagem` compreensível e o `caminho` da requisição
