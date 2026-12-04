# Spec Delta

## Purpose

Garantir que os chamados sejam armazenados permanentemente em PostgreSQL, que a carga inicial de demonstração seja idempotente e que os dados sobrevivam ao encerramento e à reinicialização da aplicação.

## ADDED Requirements

### Requirement: Fonte de verdade persistente
A aplicação SHALL usar um banco de dados PostgreSQL como fonte de verdade para todas as operações de consulta, cadastro, atualização e exclusão de chamados, sem manter coleções em memória como armazenamento oficial.

#### Scenario: Operações refletem o estado persistido
- **WHEN** um chamado é cadastrado, atualizado ou excluído com sucesso
- **THEN** as consultas subsequentes refletem imediatamente o estado gravado no banco de dados
- **AND** nenhuma coleção em memória é usada para responder às consultas

#### Scenario: Banco disponível na inicialização
- **WHEN** a aplicação inicia com o banco PostgreSQL acessível
- **THEN** a aplicação fica pronta para atender requisições usando os dados persistidos
- **AND** o esquema necessário é criado ou validado automaticamente

### Requirement: Permanência dos dados após reinicialização
A aplicação SHALL preservar no PostgreSQL os chamados criados, atualizados ou excluídos, de modo que o estado permaneça consistente após encerrar e iniciar novamente o processo.

#### Scenario: Cadastro sobrevive ao reinício
- **WHEN** um chamado é cadastrado com sucesso e a aplicação é encerrada e iniciada novamente
- **THEN** o chamado continua disponível em `GET /chamados/{id}` com os mesmos dados

#### Scenario: Atualização sobrevive ao reinício
- **WHEN** um chamado é atualizado com sucesso e a aplicação é reiniciada
- **THEN** `GET /chamados/{id}` retorna os dados atualizados

#### Scenario: Exclusão sobrevive ao reinício
- **WHEN** um chamado é excluído com sucesso e a aplicação é reiniciada
- **THEN** `GET /chamados/{id}` continua retornando HTTP 404
- **AND** o chamado não reaparece na listagem

### Requirement: Carga inicial idempotente
A aplicação SHALL inserir automaticamente pelo menos 10 chamados fictícios quando o banco estiver vazio, sem duplicar esses registros nas inicializações seguintes e sem apagar chamados já existentes.

#### Scenario: Primeira inicialização com banco vazio
- **WHEN** a aplicação inicia com o banco vazio
- **THEN** pelo menos 10 chamados fictícios são persistidos
- **AND** os dados cobrem os setores Financeiro, Recursos Humanos, TI e Comercial, as prioridades `BAIXA`, `MEDIA` e `ALTA`, os status `ABERTO`, `EM_ANDAMENTO` e `RESOLVIDO` e pelo menos um chamado crítico

#### Scenario: Reinicialização sem duplicação
- **WHEN** a aplicação é reiniciada com os chamados iniciais já persistidos
- **THEN** a carga inicial não insere cópias adicionais
- **AND** a quantidade de chamados permanece a mesma, exceto por cadastros e exclusões feitos pelo usuário

#### Scenario: Dados do usuário preservados na reinicialização
- **WHEN** existem chamados cadastrados ou alterados pelo usuário no banco
- **THEN** uma nova inicialização não remove nem sobrescreve esses registros

### Requirement: Contrato HTTP desacoplado do modelo persistido
A API SHALL construir as respostas JSON a partir de um modelo de saída dedicado e receber os dados de escrita em um modelo de entrada dedicado, de modo que o contrato HTTP permaneça estável mesmo que o modelo persistido evolua.

#### Scenario: Resposta mantém os campos do contrato
- **WHEN** qualquer endpoint retorna um ou mais chamados
- **THEN** cada item contém exatamente os campos `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`
- **AND** nenhum detalhe interno do modelo de persistência é exposto no JSON

#### Scenario: Entrada não exige campos internos
- **WHEN** um chamado é cadastrado ou atualizado
- **THEN** o corpo aceita somente os campos do contrato e o `id` é obtido do servidor ou do caminho, conforme a operação
- **AND** campos internos do modelo persistido não são exigidos do cliente
