# 05 - Category: DTOs, controller e tratamento de erros

Registro da criação da API REST do cadastro de categorias, do tratamento padronizado de erros e da coleção de requisições no Bruno.

## Objetivo

Expor o cadastro de categorias por HTTP, com validação de entrada e respostas de erro padronizadas, sem colocar regra de negócio no controller.

## O que foi feito

### 1. DTOs com `record`

- `CategoryRequest`: o que a API recebe. Validado com `@NotBlank` e `@Size(max = 100)`.
- `CategoryResponse`: o que a API devolve (`id`, `name`, `createdAt`), com o método estático `from(Category)` para converter a entidade.

A entidade não é exposta diretamente. Assim, o contrato da API fica independente do modelo de persistência, e campos internos podem ser adicionados à entidade sem vazar para o cliente.

### 2. `CategoryController`

Endpoints em `/categories`:

| Método | Rota | Resposta de sucesso |
|---|---|---|
| POST | `/categories` | 201, com cabeçalho `Location` |
| GET | `/categories` | 200 |
| GET | `/categories/{id}` | 200 |
| PUT | `/categories/{id}` | 200 |
| DELETE | `/categories/{id}` | 204, sem corpo |

O controller só traduz HTTP: converte JSON em objeto (`@RequestBody`), dispara a validação (`@Valid`), chama o Service e monta a resposta. Não há regra de negócio nele.

### 3. `GlobalExceptionHandler`

Criado em `com.supplyflow.shared` com `@RestControllerAdvice`. Traduz exceções em respostas no formato `ProblemDetail` (RFC 9457):

| Exceção | Status |
|---|---|
| `CategoryNotFoundException` | 404 |
| `DuplicateCategoryException` | 409 |
| `MethodArgumentNotValidException` (falha no `@Valid`) | 400, com o mapa `errors` por campo |
| `DataIntegrityViolationException` | 409 |
| `HttpMessageNotReadableException` | 400 (corpo ausente ou malformado) |

O handler de `DataIntegrityViolationException` é a rede de segurança da concorrência: se duas requisições passarem juntas pela verificação de nome duplicado no Service, a restrição `UNIQUE` do banco barra a segunda e o cliente recebe 409 em vez de 500.

### 4. Coleção do Bruno

Coleção versionada na pasta `bruno/` do repositório, com dez requisições:

| Requisição | Esperado |
|---|---|
| Criar categoria | 201 |
| Criar categoria duplicada | 409 |
| Criar categoria nome vazio | 400, com `errors.name` |
| Criar categoria sem corpo | 400 |
| Listar categorias | 200 |
| Buscar categoria por id | 200 |
| Buscar categoria inexistente | 404 |
| Atualizar categoria | 200 |
| Apagar categoria | 204 |
| Buscar categoria apagada | 404 |

Os dez cenários retornaram o esperado.

## Decisões

| Decisão | Motivo |
|---|---|
| DTOs separados da entidade | Independência entre o contrato da API e o banco, e proteção contra exposição acidental de campos |
| `record` para os DTOs | Imutáveis e sem código repetitivo (construtor, getters, `equals`, `toString`) |
| `ProblemDetail` para erros | Formato padronizado e já incluído no Spring, no lugar de um modelo de erro próprio |
| `ResponseEntity.created(location)` no POST | Convenção REST: 201 com a URL do recurso criado |
| Coleção do Bruno dentro do repositório | As requisições ficam versionadas e servem como documentação executável da API |
| Handler em `shared` conhecendo exceções do `catalog` | Simples por enquanto. Com mais módulos, criar exceções-base (`NotFoundException`, `ConflictException`) em `shared` e fazer as dos módulos herdarem delas |

## Problemas encontrados

| Problema | Causa | Solução |
|---|---|---|
| Resposta 400 no formato padrão do Spring (`timestamp`, `error`, `path`), sem `title` nem `detail` | A requisição foi enviada sem corpo. O Spring recusou antes de chegar ao controller | Enviar o JSON na aba Body. Além disso, tratar `HttpMessageNotReadableException` para padronizar esse erro |
| Coleção do Bruno criada em `~/Documentos/bruno/supplyflow` | Local padrão escolhido automaticamente pelo Bruno | Fechar a coleção, mover a pasta para `~/projetos/supplyflow/bruno` e reabrir pelo Open Collection |
| Arquivos do Bruno diferentes do esperado (`opencollection.yml` em vez de `bruno.json`) | A versão instalada usa o formato OpenCollection, em YAML | Nenhuma ação necessária. Os arquivos são texto e vão para o Git normalmente |
| Requisição salva com bolinha laranja na aba | Requisição criada e ainda não salva (como o Auto Save do VS Code) | Salvar com Ctrl + S e dar um nome |

## Aprendizados

- O erro de corpo ausente é lançado **antes** do controller. `@Valid` só atua depois que o JSON foi lido com sucesso.
- O `@RestControllerAdvice` centraliza o tratamento de erros: o Service lança exceções de negócio e o handler decide o status HTTP.
- Validar no DTO (formato) e no Service (regra de negócio) são papéis diferentes. Nome vazio é erro de formato, nome duplicado é erro de regra.
- O `BIGSERIAL` não reaproveita ids de registros apagados, então nem sempre o primeiro registro tem id 1.
- Os métodos que só devolvem um objeto respondem 200 por padrão. Códigos diferentes exigem `ResponseEntity` ou `@ResponseStatus`.

## Próximos passos

- Testes unitários do `CategoryService` com JUnit e Mockito
- Testes do controller (`@WebMvcTest`)
- OpenAPI/Swagger para documentar a API automaticamente
- GitHub Actions simples (build e testes)
- Replicar o molde (entity, repository, service, DTOs, controller) para os demais cadastros: unidades de medida, fornecedores e produtos