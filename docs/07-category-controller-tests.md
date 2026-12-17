# 07 - Category: testes da camada web

Registro dos testes do `CategoryController` com `@WebMvcTest`.

## Objetivo

Validar o contrato HTTP do cadastro de categorias (status, formato do JSON, validação de entrada e tradução de exceções em respostas de erro) sem banco e sem servidor.

## O que foi feito

### 1. Classe `CategoryControllerTest`

Nove testes com `@WebMvcTest(CategoryController.class)`, `MockMvc` e `@MockitoBean`:

| Cenário | Status esperado |
|---|---|
| Criar categoria válida | 201, com cabeçalho `Location` e corpo da categoria |
| Criar com nome vazio | 400, com `errors.name` |
| Criar sem corpo | 400, no formato `ProblemDetail` |
| Criar com nome duplicado | 409 |
| Listar | 200, com a lista |
| Buscar por id existente | 200 |
| Buscar por id inexistente | 404 |
| Atualizar | 200, com o nome novo |
| Apagar | 204, e o service é chamado |

### 2. Como funciona

- `@WebMvcTest` carrega só a camada web: controllers, validação, conversão JSON e o `@RestControllerAdvice`. Service e Repository ficam de fora.
- `@MockitoBean` coloca um `CategoryService` falso dentro do contexto do Spring, e o controller o recebe pelo construtor.
- `MockMvc` simula requisições HTTP sem abrir porta nem subir Tomcat.
- `jsonPath` confere campos específicos do JSON de resposta.
- `ReflectionTestUtils.setField` preenche `id` e `createdAt`, que não têm setter na entidade.
- Os blocos de texto (`"""`) do Java deixam o JSON legível, sem escapar aspas.

### 3. Validação

```bash
./mvnw test -Dtest=CategoryControllerTest
```

Resultado: 9 testes, nenhuma falha, sem precisar do PostgreSQL ligado.

Para confirmar que os testes protegem o contrato, o `@Valid` foi removido do `create` de propósito. O teste de nome vazio falhou, e o código foi restaurado em seguida.

## Decisões

| Decisão | Motivo |
|---|---|
| Testar o controller com Service mockado | Isola o contrato HTTP das regras de negócio, que já têm testes próprios |
| Usar o `GlobalExceptionHandler` real nos testes | Garante que o formato dos erros (404, 409, 400) é o que a API realmente devolve |
| Conferir `title` e `status` dos erros | Esses campos fazem parte do contrato com quem consome a API |

## Divisão dos testes

| Camada | Teste | O que prova | O que não prova |
|---|---|---|---|
| Service | Unitário com Mockito | Regras de negócio | Persistência, HTTP |
| Controller | `@WebMvcTest` | Contrato HTTP, validação, erros | Regras, banco |
| Repository + banco | (a fazer) Testcontainers | Consultas, constraints, migrations | |

## Problemas encontrados

| Problema | Causa | Solução |
|---|---|---|
| `bash: import: comando não encontrado` | A linha `import` foi colada no terminal. Ela só existe dentro de arquivos Java | Colocar o import no arquivo `.java`, no topo da classe |
| Aviso no `pom.xml`: `Newer patch version of Spring Boot available: 4.2.1` | Existe uma versão de correção mais nova que a usada (4.2.0). É um aviso, não um erro | Ignorado por enquanto, ou atualizar a versão no `pom.xml` e rodar os testes |

## Aprendizados

- O pacote do `@WebMvcTest` mudou no Spring Boot 4: `org.springframework.boot.webmvc.test.autoconfigure`.
- `@MockitoBean` substitui o antigo `@MockBean` e coloca o mock dentro do contexto do Spring.
- Cada tipo de teste cobre uma camada, e os testes se complementam em vez de se repetirem.
- Testar o formato dos erros garante que mudanças no handler não quebrem o contrato com os clientes da API.

## Próximos passos

- OpenAPI/Swagger
- GitHub Actions (build e testes a cada push)
- Testes de integração com Testcontainers
- Replicar o molde para os demais cadastros