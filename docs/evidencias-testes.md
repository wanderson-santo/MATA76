# Evidências de testes — API de Chamados

## Ambiente da execução

- **Data da execução:** 27/10/2026
- **Java:** 17.0.20.1 (OpenJDK)
- **Spring Boot:** 3.5.16
- **Aplicação iniciada com:** `java -jar target/chamados-suporte-0.0.1-SNAPSHOT.jar`
- **URL base:** `http://localhost:8080`
- **Estado inicial:** 12 chamados fictícios carregados por `DadosIniciais` durante a inicialização.

As respostas JSON foram formatadas com `jq` apenas para facilitar a leitura; o conteúdo e os códigos de status são os retornados pela aplicação. Os comandos abaixo podem ser reproduzidos com `curl` enquanto a aplicação estiver em execução.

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
| 11 | Buscar texto sem correspondência | GET | `/chamados/busca?texto=xyz-inexistente` | 200 |
| 12 | Requisição inválida | POST | `/chamados` | 400 |

---

## 1. Listagem de todos os chamados

**Objetivo:** verificar que `GET /chamados` retorna todos os chamados em memória, com os seis campos do modelo.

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

**Esperado e observado:** a resposta deveria conter os 12 chamados iniciais, cada um com `id`, `titulo`, `solicitante`, `setor`, `prioridade` e `status`. Foram retornados exatamente 12 itens com todos os campos.

---

## 2. Consulta de um ID existente

**Objetivo:** verificar que `GET /chamados/{id}` retorna o chamado correspondente.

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

**Objetivo:** verificar o filtro por setor sem diferenciar maiúsculas e minúsculas.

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

**Objetivo:** verificar as quantidades por status e o total efetivo da coleção.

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

**Objetivo:** verificar o cadastro válido, a geração do ID pelo servidor e o retorno HTTP 201.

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

**Esperado e observado:** o cliente não enviou `id`; o servidor gerou o ID 13, retornou 201 e informou a localização do recurso. Os demais campos correspondem ao corpo enviado.

---

## 10. Consulta posterior ao cadastro

**Objetivo:** verificar que o chamado cadastrado permanece disponível na coleção em memória e pode ser consultado.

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

## 11. Busca sem correspondência

**Objetivo:** verificar que uma busca válida sem resultados retorna HTTP 200 com lista vazia, e não erro.

**Requisição:**

```bash
curl -s "http://localhost:8080/chamados/busca?texto=xyz-inexistente"
```

**Status HTTP:** `200 OK`

**Resposta:**

```json
[]
```

**Esperado e observado:** nenhum título contém o texto informado; a API retornou uma lista JSON vazia com status 200, conforme a convenção REST adotada.

---

## 12. Requisição inválida

**Objetivo:** verificar o tratamento de prioridade inválida no corpo do cadastro.

**Requisição:**

```bash
curl -s -i -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Chamado com prioridade inválida",
    "solicitante": "Maria Silva",
    "setor": "Financeiro",
    "prioridade": "URGENTE",
    "status": "ABERTO"
  }'
```

**Corpo enviado:**

```json
{
  "titulo": "Chamado com prioridade inválida",
  "solicitante": "Maria Silva",
  "setor": "Financeiro",
  "prioridade": "URGENTE",
  "status": "ABERTO"
}
```

**Status HTTP:** `400 Bad Request`

**Resposta:**

```json
{
  "status": 400,
  "erro": "Requisição inválida",
  "mensagem": "Prioridade inválida: 'URGENTE'. Valores aceitos: BAIXA, MEDIA, ALTA.",
  "caminho": "/chamados"
}
```

**Esperado e observado:** `URGENTE` não é um valor válido para `Prioridade`. A API rejeitou o cadastro com HTTP 400, informou os valores aceitos e não adicionou o chamado à coleção.
