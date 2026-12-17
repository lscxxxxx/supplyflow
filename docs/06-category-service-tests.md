# 06 - Category: testes unitários do service

Registro dos primeiros testes automatizados do projeto.

## Objetivo

Garantir que as regras do `CategoryService` (unicidade de nome, normalização, not found) continuem funcionando conforme o código evoluir, sem depender de banco, servidor ou contexto do Spring.

## O que foi feito

### 1. Classe `CategoryServiceTest`

Oito testes unitários com JUnit 5, Mockito e AssertJ, que já vêm no `spring-boot-starter-test`:

| Teste | Garante |
|---|---|
| `create_savesCategory_whenNameIsUnique` | Grava a categoria com o nome sem espaços nas pontas |
| `create_throwsDuplicate_whenNameExists` | Rejeita nome duplicado e não chama `save` |
| `findById_returnsCategory_whenExists` | Devolve a categoria existente |
| `findById_throwsNotFound_whenMissing` | Lança `CategoryNotFoundException` |
| `update_changesName_whenNoConflict` | Altera o nome quando não há conflito |
| `update_throwsDuplicate_whenNameBelongsToAnother` | Rejeita nome de outra categoria e mantém o nome antigo |
| `delete_removesCategory_whenExists` | Chama `delete` com a categoria certa |
| `delete_throwsNotFound_whenMissing` | Lança exceção e não apaga nada |

### 2. Como funciona

- `@ExtendWith(MockitoExtension.class)` liga o Mockito ao JUnit, sem subir o Spring.
- `@Mock` cria um `CategoryRepository` falso, cujas respostas são definidas com `when(...).thenReturn(...)`.
- `@InjectMocks` cria o `CategoryService` real e injeta o mock pelo construtor.
- `verify(...)` e `never()` confirmam que uma chamada aconteceu ou não (por exemplo, que `save` não foi chamado quando o nome era duplicado).
- `ArgumentCaptor` captura o objeto passado ao `save` para conferir o nome já normalizado.
- Estrutura de cada teste: preparar o cenário, executar, conferir (Given, When, Then).

### 3. Validação

```bash
./mvnw test -Dtest=CategoryServiceTest
```

Resultado: 8 testes, nenhuma falha.

Para confirmar que os testes protegem a regra, o `if` de duplicidade do `create` foi comentado de propósito. O teste correspondente falhou, e o código foi restaurado em seguida.

## Decisões

| Decisão | Motivo |
|---|---|
| Testar o Service com mocks, sem Spring | Testes em milissegundos e foco apenas na regra de negócio |
| Nomes no formato `metodo_resultado_condicao` com `@DisplayName` | O nome do teste descreve o comportamento esperado |
| Um cenário por teste | Quando falha, fica claro qual regra quebrou |

## Limites dos testes unitários

- O `update` não chama `save`: quem grava a alteração é o *dirty checking* do Hibernate. Com mock, não existe Hibernate, então o teste só prova que o nome mudou no objeto, e não que o `UPDATE` foi executado.
- Os mocks não exercitam o `UNIQUE` do banco nem a tradução de erros de integridade.
- O `SupplyflowApplicationTests` (gerado pelo Initializr) sobe o contexto completo e **exige o PostgreSQL ligado**. Rodar `./mvnw test` sem o banco faz esse teste falhar, o que não indica problema no código.

Essas lacunas serão cobertas com testes de integração usando Testcontainers.

## Problemas encontrados

<Nenhum, ou registrar aqui qualquer erro de compilação ou de import que apareceu.>

## Aprendizados

- Um teste só é confiável se falha quando a regra quebra. Quebrar o código de propósito confirma isso.
- O Mockito é estrito: um `when(...)` que o código não usa faz o teste falhar com `UnnecessaryStubbingException`.
- Mock substitui uma dependência, mas não reproduz o comportamento do framework (transações, dirty checking, constraints).

## Próximos passos

- Teste do controller com `@WebMvcTest` (status HTTP, validação e formato dos erros)
- OpenAPI/Swagger
- GitHub Actions (build e testes a cada push)
- Testes de integração com Testcontainers
- Replicar o molde para os demais cadastros