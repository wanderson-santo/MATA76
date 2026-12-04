# Evidências de testes — API de Chamados (Trabalho 02)

## Ambiente da execução

- **Data da execução:** 03/12/2026
- **Java em execução:** 21.0.13.1 (Temurin), com compilação `release 17`
- **Spring Boot:** 3.5.16
- **PostgreSQL:** 17.12 (container `postgres:17-alpine`)
- **Banco:** `chamados`, usuário `chamados`
- **Porta do PostgreSQL no host:** `5433` (ajustada para evitar conflito com outro serviço local na porta 5432)
- **Aplicação:** `java -jar target/chamados-suporte-0.0.1-SNAPSHOT.jar`
- **URL base:** `http://localhost:8080`
- **Estado inicial:** 12 chamados persistidos por `DadosIniciais`

As respostas JSON foram formatadas com Python (`json.tool` ou `json.dumps`) apenas para facilitar a leitura; o conteúdo e os códigos de status são os retornados pela aplicação. Os comandos podem ser reproduzidos com `curl` enquanto a aplicação e o PostgreSQL estiverem em execução.

Comando usado para subir o banco neste ambiente:

```bash
POSTGRES_PORT=5433 docker compose up -d postgres
```

Comando usado para iniciar a aplicação:

```bash
DB_URL=jdbc:postgresql://localhost:5433/chamados \
DB_USERNAME=chamados \
DB_PASSWORD=chamados \
java -jar target/chamados-suporte-0.0.1-SNAPSHOT.jar
```

## Resumo das evidências

| # | Objetivo | Método | URL | Status |
|---|---|---|---|---|
| 1 | Listar todos os chamados | GET | `/chamados` | 200 |
| 2 | Consultar um ID existente | GET | `/chamados/2` | 200 |
| 3 | Consultar um ID inexistente | GET | `/chamados/999` | 404 |
| 4 | Filtrar por setor | GET | `/chamados/setor?nome=financeiro` | 200 |
| 5 | Filtrar por prioridade | GET | `/chamados/prioridade?nivel=alta` | 200 |
| 6 | Buscar por título | GET | `/chamados/busca?texto=impressora` | 200 |
| 7 | Listar chamados críticos | GET | `/chamados/criticos` | 200 |
| 8 | Consultar o resumo | GET | `/chamados/resumo` | 200 |
| 9 | Cadastrar um chamado | POST | `/chamados` | 201 |
| 10 | Consultar o chamado cadastrado | GET | `/chamados/13` | 200 |
| 11 | Atualizar o chamado cadastrado | PUT | `/chamados/13` | 200 |
| 12 | Atualizar um ID inexistente | PUT | `/chamados/999` | 404 |
| 13 | Excluir o chamado atualizado | DELETE | `/chamados/13` | 204 |
| 14 | Consultar o chamado excluído | GET | `/chamados/13` | 404 |
| 15 | Excluir um ID inexistente | DELETE | `/chamados/999` | 404 |
| 16 | Confirmar persistência após reiniciar | GET | `/chamados/13` | 200 |
| 17 | Confirmar exclusão após segundo reinício | GET | `/chamados/13` | 404 |
| 18 | Confirmar carga inicial sem duplicação | GET | `/chamados` | 200 |
| 19 | Confirmar resumo após reinícios | GET | `/chamados/resumo` | 200 |
| 20 | Confirmar que `PUT` não cria duplicata | POST/PUT/GET | `/chamados` | 201/200/200 |

---

## 1. Listagem de todos os chamados

**Objetivo:** verificar que `GET /chamados` retorna os chamados persistidos no PostgreSQL, com os seis campos do contrato.

**Requisição:**

```bash
curl -s http://localhost:8080/chamados
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
[
  {
    "id": 1,
    "titulo": "Computador não liga",
    "solicitante": "Ana Souza",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Impressora do Financeiro não imprime",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 3,
    "titulo": "Sem acesso à rede Wi-Fi",
    "solicitante": "João Pereira",
    "setor": "Comercial",
    "prioridade": "MEDIA",
    "status": "ABERTO"
  },
  {
    "id": 4,
    "titulo": "Solicitação de nova conta de e-mail",
    "solicitante": "Carla Mendes",
    "setor": "Recursos Humanos",
    "prioridade": "BAIXA",
    "status": "ABERTO"
  },
  {
    "id": 5,
    "titulo": "Sistema de folha de pagamento indisponível",
    "solicitante": "Bruno Lima",
    "setor": "Recursos Humanos",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 6,
    "titulo": "Impressora emitindo ruído",
    "solicitante": "Fernanda Rocha",
    "setor": "Comercial",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  },
  {
    "id": 7,
    "titulo": "Computador lento ao abrir planilhas",
    "solicitante": "Paulo Alves",
    "setor": "Financeiro",
    "prioridade": "MEDIA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 8,
    "titulo": "Redefinição de senha do sistema interno",
    "solicitante": "Juliana Castro",
    "setor": "TI",
    "prioridade": "MEDIA",
    "status": "RESOLVIDO"
  },
  {
    "id": 9,
    "titulo": "Cabo de rede danificado",
    "solicitante": "Ricardo Nunes",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "RESOLVIDO"
  },
  {
    "id": 10,
    "titulo": "Erro ao acessar o sistema de vendas",
    "solicitante": "Patrícia Gomes",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 11,
    "titulo": "Troca de toner da impressora",
    "solicitante": "Lucas Martins",
    "setor": "Financeiro",
    "prioridade": "BAIXA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 12,
    "titulo": "Conta de acesso bloqueada",
    "solicitante": "Sofia Ribeiro",
    "setor": "Recursos Humanos",
    "prioridade": "MEDIA",
    "status": "ABERTO"
  }
]
```

**Esperado e observado:** a resposta deveria conter os 12 chamados iniciais persistidos, cada um com `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`. Foram retornados exatamente 12 itens com todos os campos.

---

## 2. Consulta de um ID existente

**Objetivo:** verificar que `GET /chamados/{id}` retorna o chamado correspondente lido do banco.

**Requisição:**

```bash
curl -s http://localhost:8080/chamados/2
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
{
  "id": 2,
  "titulo": "Impressora do Financeiro não imprime",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```

**Esperado e observado:** o chamado de ID 2 deveria ser retornado com os dados da carga inicial. O corpo retornado corresponde ao registro esperado.

---

## 3. Consulta de um ID inexistente

**Objetivo:** verificar o tratamento de recurso não encontrado.

**Requisição:**

```bash
curl -s http://localhost:8080/chamados/999
```

**Status HTTP:** `404 Not Found`

**Resposta:**

```json
{
  "status": 404,
  "erro": "Recurso não encontrado",
  "mensagem": "Chamado com id 999 não encontrado.",
  "caminho": "/chamados/999"
}
```

**Esperado e observado:** como não existe chamado com ID 999, a API deveria responder 404 com mensagem compreensível. O formato padronizado de erro foi retornado com o caminho da requisição.

---

## 4. Filtro por setor

**Objetivo:** verificar o filtro por setor sem diferenciar maiúsculas e minúsculas, executado no banco.

**Requisição:**

```bash
curl -s "http://localhost:8080/chamados/setor?nome=financeiro"
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
[
  {
    "id": 2,
    "titulo": "Impressora do Financeiro não imprime",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 7,
    "titulo": "Computador lento ao abrir planilhas",
    "solicitante": "Paulo Alves",
    "setor": "Financeiro",
    "prioridade": "MEDIA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 11,
    "titulo": "Troca de toner da impressora",
    "solicitante": "Lucas Martins",
    "setor": "Financeiro",
    "prioridade": "BAIXA",
    "status": "EM_ANDAMENTO"
  }
]
```

**Esperado e observado:** o valor `financeiro` deveria encontrar os chamados do setor `Financeiro`, apesar da diferença de caixa. Foram retornados os três chamados desse setor.

---

## 5. Filtro por prioridade

**Objetivo:** verificar o filtro por prioridade com valor em minúsculas.

**Requisição:**

```bash
curl -s "http://localhost:8080/chamados/prioridade?nivel=alta"
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
[
  {
    "id": 1,
    "titulo": "Computador não liga",
    "solicitante": "Ana Souza",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Impressora do Financeiro não imprime",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 5,
    "titulo": "Sistema de folha de pagamento indisponível",
    "solicitante": "Bruno Lima",
    "setor": "Recursos Humanos",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 9,
    "titulo": "Cabo de rede danificado",
    "solicitante": "Ricardo Nunes",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "RESOLVIDO"
  },
  {
    "id": 10,
    "titulo": "Erro ao acessar o sistema de vendas",
    "solicitante": "Patrícia Gomes",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }
]
```

**Esperado e observado:** o valor `alta` deveria ser convertido para `ALTA` e retornar apenas chamados dessa prioridade. Foram retornados os cinco chamados `ALTA`, incluindo o resolvido de ID 9, pois este filtro considera somente a prioridade.

---

## 6. Busca textual pelo título

**Objetivo:** verificar a busca por trecho do título sem diferenciar maiúsculas e minúsculas.

**Requisição:**

```bash
curl -s "http://localhost:8080/chamados/busca?texto=impressora"
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
[
  {
    "id": 2,
    "titulo": "Impressora do Financeiro não imprime",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 6,
    "titulo": "Impressora emitindo ruído",
    "solicitante": "Fernanda Rocha",
    "setor": "Comercial",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  },
  {
    "id": 11,
    "titulo": "Troca de toner da impressora",
    "solicitante": "Lucas Martins",
    "setor": "Financeiro",
    "prioridade": "BAIXA",
    "status": "EM_ANDAMENTO"
  }
]
```

**Esperado e observado:** a busca deveria encontrar títulos que contivessem `impressora`, independentemente de a palavra iniciar com maiúscula. Os três chamados com o termo foram retornados.

---

## 7. Listagem de chamados críticos

**Objetivo:** verificar a combinação das condições prioridade `ALTA` e status diferente de `RESOLVIDO`.

**Requisição:**

```bash
curl -s http://localhost:8080/chamados/criticos
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
[
  {
    "id": 1,
    "titulo": "Computador não liga",
    "solicitante": "Ana Souza",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Impressora do Financeiro não imprime",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 5,
    "titulo": "Sistema de folha de pagamento indisponível",
    "solicitante": "Bruno Lima",
    "setor": "Recursos Humanos",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 10,
    "titulo": "Erro ao acessar o sistema de vendas",
    "solicitante": "Patrícia Gomes",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }
]
```

**Esperado e observado:** deveriam ser retornados apenas chamados `ALTA` com status `ABERTO` ou `EM_ANDAMENTO`. O chamado de ID 9, que é `ALTA` mas está `RESOLVIDO`, e os chamados de prioridade `MEDIA`/`BAIXA` não apareceram. Foram retornados quatro chamados.

---

## 8. Resumo dos chamados

**Objetivo:** verificar as quantidades por status e o total efetivo persistido.

**Requisição:**

```bash
curl -s http://localhost:8080/chamados/resumo
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
{
  "abertos": 5,
  "emAndamento": 4,
  "resolvidos": 3,
  "total": 12
}
```

**Esperado e observado:** a carga inicial possui 5 chamados `ABERTO`, 4 `EM_ANDAMENTO` e 3 `RESOLVIDO`, totalizando 12. Os valores retornados coincidem com a listagem obtida na evidência 1.

---

## 9. Cadastro de um novo chamado

**Objetivo:** verificar o cadastro válido, a geração do ID pelo PostgreSQL e o retorno HTTP 201.

**Requisição:**

```bash
curl -s -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Impressora não funciona",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }'
```

**Corpo enviado:**

```json
{
  "titulo": "Impressora não funciona",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Status HTTP:** `201 Created`

**Cabeçalho retornado:**

```text
Location: /chamados/13
```

**Resposta:**

```json
{
  "id": 13,
  "titulo": "Impressora não funciona",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Esperado e observado:** o cliente não enviou `id`; o PostgreSQL gerou o ID 13, o service persistiu o registro, a API retornou 201 e informou a localização do recurso. Os demais campos correspondem ao corpo enviado.

---

## 10. Consulta posterior ao cadastro

**Objetivo:** verificar que o chamado cadastrado foi persistido e pode ser consultado.

**Requisição:**

```bash
curl -s http://localhost:8080/chamados/13
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
{
  "id": 13,
  "titulo": "Impressora não funciona",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

**Esperado e observado:** o chamado criado na evidência 9 deveria ser encontrado pelo ID retornado. O mesmo registro foi retornado com HTTP 200.

---

## 11. Atualização de chamado com `PUT`

**Objetivo:** verificar que `PUT /chamados/{id}` atualiza o registro existente, preserva o ID e não cria duplicata.

**Requisição:**

```bash
curl -s -i -X PUT http://localhost:8080/chamados/13 \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Impressora não funciona - atualizado",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "MEDIA",
    "status": "EM_ANDAMENTO"
  }'
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
{
  "id": 13,
  "titulo": "Impressora não funciona - atualizado",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

**Consulta posterior:**

```bash
curl -s http://localhost:8080/chamados/13
```

**Status HTTP:** `200 OK`

```json
{
  "id": 13,
  "titulo": "Impressora não funciona - atualizado",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

**Esperado e observado:** o chamado deveria ser alterado no banco, mantendo o ID 13 e refletindo os novos valores. O `PUT` retornou 200 e a consulta posterior confirmou a atualização.

---

## 12. Atualização de um ID inexistente

**Objetivo:** verificar o HTTP 404 em `PUT` de chamado inexistente.

**Requisição:**

```bash
curl -s -i -X PUT http://localhost:8080/chamados/999 \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Chamado inexistente",
    "solicitante": "Maria",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }'
```

**Status HTTP:** `404 Not Found`

**Resposta:**

```json
{
  "status": 404,
  "erro": "Recurso não encontrado",
  "mensagem": "Chamado com id 999 não encontrado.",
  "caminho": "/chamados/999"
}
```

**Esperado e observado:** como o ID 999 não existe, a atualização deveria ser rejeitada com 404 e o formato de erro padronizado. Nenhum registro foi criado.

---

## 13. Exclusão de chamado com `DELETE`

**Objetivo:** verificar que `DELETE /chamados/{id}` remove o registro do banco e retorna 204 sem corpo.

**Requisição:**

```bash
curl -s -i -X DELETE http://localhost:8080/chamados/13
```

**Status HTTP:** `204 No Content`

**Corpo:** vazio.

**Consulta posterior:**

```bash
curl -s http://localhost:8080/chamados/13
```

**Status HTTP:** `404 Not Found`

```json
{
  "status": 404,
  "erro": "Recurso não encontrado",
  "mensagem": "Chamado com id 13 não encontrado.",
  "caminho": "/chamados/13"
}
```

**Esperado e observado:** o chamado de ID 13 deveria ser removido, o `DELETE` deveria retornar 204 sem corpo e a consulta seguinte deveria retornar 404. O comportamento observado corresponde ao esperado.

---

## 14. Exclusão de um ID inexistente

**Objetivo:** verificar o HTTP 404 em `DELETE` de chamado inexistente.

**Requisição:**

```bash
curl -s -i -X DELETE http://localhost:8080/chamados/999
```

**Status HTTP:** `404 Not Found`

**Resposta:**

```json
{
  "status": 404,
  "erro": "Recurso não encontrado",
  "mensagem": "Chamado com id 999 não encontrado.",
  "caminho": "/chamados/999"
}
```

**Esperado e observado:** como o ID 999 não existe, a exclusão deveria ser rejeitada com 404 e o formato de erro padronizado.

---

## 15. Persistência após reiniciar a aplicação

**Objetivo:** comprovar que cadastro e atualização permanecem no PostgreSQL após encerrar e iniciar novamente o processo Java.

**Procedimento:** após as evidências 9, 10 e 11, a aplicação foi encerrada com `kill` e iniciada novamente com o mesmo banco.

**Requisição após o primeiro reinício:**

```bash
curl -s http://localhost:8080/chamados/13
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
{
  "id": 13,
  "titulo": "Impressora não funciona - atualizado",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

**Esperado e observado:** o chamado cadastrado e atualizado deveria continuar disponível após o reinício, com os valores atualizados. O registro foi retornado com HTTP 200 e os mesmos dados gravados antes da parada.

---

## 16. Exclusão persistente após um segundo reinício

**Objetivo:** comprovar que a exclusão permanece efetiva após reiniciar a aplicação.

**Procedimento:** após a evidência 13, a aplicação foi encerrada e iniciada novamente.

**Requisição após o segundo reinício:**

```bash
curl -s http://localhost:8080/chamados/13
```

**Status HTTP:** `404 Not Found`

**Resposta:**

```json
{
  "status": 404,
  "erro": "Recurso não encontrado",
  "mensagem": "Chamado com id 13 não encontrado.",
  "caminho": "/chamados/13"
}
```

**Esperado e observado:** o chamado excluído não deveria reaparecer após o reinício. A API retornou 404, confirmando que a exclusão foi persistida.

---

## 17. Carga inicial sem duplicação após reinícios

**Objetivo:** verificar que `DadosIniciais` não duplica os 12 chamados fictícios quando o banco já possui dados.

**Requisição após os reinícios:**

```bash
curl -s http://localhost:8080/chamados
```

**Status HTTP:** `200 OK`

**Resultado observado:**

```text
quantidade: 12
ids: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
```

**Resumo após os reinícios:**

```bash
curl -s http://localhost:8080/chamados/resumo
```

**Status HTTP:** `200 OK`

```json
{
  "abertos": 5,
  "emAndamento": 4,
  "resolvidos": 3,
  "total": 12
}
```

**Esperado e observado:** a carga inicial deveria ocorrer apenas com o banco vazio. Após reiniciar, os 12 chamados originais permaneceram, sem duplicação, e o resumo continuou consistente.

---

## 18. `PUT` não cria duplicata

**Objetivo:** comprovar que atualizar um chamado altera a linha existente em vez de inserir outra.

**Procedimento:** um novo chamado foi cadastrado (ID 14), atualizado e a listagem foi consultada.

**Cadastro:**

```bash
curl -s -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Teste de duplicata",
    "solicitante": "Ana",
    "setor": "TI",
    "prioridade": "BAIXA",
    "status": "ABERTO"
  }'
```

**Status HTTP:** `201 Created`

```json
{
  "id": 14,
  "titulo": "Teste de duplicata",
  "solicitante": "Ana",
  "setor": "TI",
  "prioridade": "BAIXA",
  "status": "ABERTO"
}
```

**Atualização:**

```bash
curl -s -X PUT http://localhost:8080/chamados/14 \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Teste de duplicata atualizado",
    "solicitante": "Ana",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  }'
```

**Status HTTP:** `200 OK`

```json
{
  "id": 14,
  "titulo": "Teste de duplicata atualizado",
  "solicitante": "Ana",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```

**Listagem após o `PUT`:**

```text
HTTP 200
quantidade: 13
ids: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 14]
```

**Exclusão do registro de teste:**

```bash
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X DELETE http://localhost:8080/chamados/14
```

**Status HTTP:** `204 No Content`

**Listagem final:**

```text
HTTP 200
quantidade: 12
ids: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
```

**Esperado e observado:** após o `PUT`, a quantidade passou de 12 para 13 (por causa do novo cadastro) e não para 14, confirmando que a atualização não criou uma segunda linha. Após excluir o registro de teste, a base voltou a 12 chamados.

---

## Testes automatizados

Além das evidências HTTP, a suíte automatizada foi executada com:

```bash
./mvnw test
```

Resultado real:

```text
Tests run: 61, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

A suíte cobre Repository, Service, mapper, DTOs, controller, validações, atualização, exclusão, 404 e persistência após reiniciar um contexto com banco em arquivo.
