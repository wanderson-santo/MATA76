# Proposal

## Why

Os chamados de suporte técnico são registrados de forma desorganizada, o que dificulta o acompanhamento dos atendimentos e a identificação de solicitações prioritárias. Este projeto acadêmico propõe uma API REST simples, em memória e com comportamento verificável, para centralizar o registro, a consulta e o acompanhamento desses chamados.

## What Changes

- Criar uma aplicação Spring Boot com API REST JSON para gerenciamento de chamados de suporte técnico.
- Modelar o chamado com `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`, usando enums para prioridade e status.
- Gerar o `id` exclusivamente no servidor, de forma sequencial, sem aceitar identificador enviado pelo cliente.
- Manter os chamados em uma coleção Java em memória, sem banco de dados e sem camadas Service ou Repository.
- Inserir automaticamente pelo menos 10 chamados fictícios na inicialização, cobrindo setores, prioridades, status e categorias de problema variadas.
- Disponibilizar endpoints para listar, consultar por ID, filtrar por setor, filtrar por prioridade, buscar por título, listar chamados críticos, obter resumo quantitativo e cadastrar chamados.
- Retornar HTTP 404 para chamados inexistentes, HTTP 400 para parâmetros ou corpos inválidos e HTTP 201 para cadastros bem-sucedidos, com mensagens de erro compreensíveis.
- Cobrir os comportamentos com testes automatizados JUnit 5 e Spring Boot Test.
- Documentar no README como executar a aplicação, o formato do resumo, os endpoints e as evidências de teste.

**Fora do escopo:** banco de dados, JPA/Hibernate, PostgreSQL/MySQL, camadas Service e Repository, autenticação/autorização, integrações externas, front-end, Docker e persistência entre reinicializações.

## Capabilities

### New Capabilities

- `chamados/consulta`: listagem, consulta por identificador, filtros por setor e prioridade, busca textual por título, seleção de chamados críticos e resumo quantitativo por status.
- `chamados/cadastro`: criação de chamados com validação dos campos obrigatórios, rejeição de identificador enviado pelo cliente e geração sequencial do identificador no servidor.

### Modified Capabilities

Nenhuma. O projeto não possui especificações existentes.

## Impact

- Novo projeto Maven com aplicação Spring Boot e API REST em JSON.
- Novos recursos: modelo de domínio, enums, armazenamento em memória, carga inicial, controller, DTO de entrada, tratamento de erros e testes.
- Dependências previstas: Spring Web, Bean Validation, Spring Boot Test e JUnit 5.
- Nenhum banco de dados, serviço externo, mecanismo de autenticação ou interface gráfica será adicionado.
- A API será acessível localmente na porta padrão do Spring Boot e não terá persistência após o encerramento do processo.
