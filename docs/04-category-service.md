# 04 - Category: camada de serviço

Registro da criação do Service do cadastro de categorias, das exceções de negócio e da regra de unicidade de nome.

## Objetivo

Concentrar as regras de negócio do cadastro de categorias em uma camada própria, independente de HTTP e de banco, para ser reaproveitada por controllers, consumidores de mensagens e jobs futuros.

## O que foi feito

### 1. Exceções de negócio

Duas exceções próprias, em vez de `IllegalArgumentException` genérica:

- `CategoryNotFoundException`: categoria inexistente (será traduzida em HTTP 404)
- `DuplicateCategoryException`: nome já em uso (será traduzida em HTTP 409)

Ambas estendem `RuntimeException`. O Spring só faz rollback automático de transações em exceções não verificadas, e isso evita `throws` em toda a cadeia de chamadas.

### 2. Novo método no repository

```java
boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
```

Usado na atualização, para a categoria poder manter o próprio nome sem ser considerada duplicada. O Spring Data gera a consulta a partir do nome do método.

### 3. `CategoryService`

Operações: `create`, `findAll`, `findById`, `update` e `delete`.

- `@Service` registra a classe como bean, e o `CategoryRepository` é injetado pelo construtor.
- O nome é normalizado com `trim()` antes de qualquer verificação.
- `@Transactional` nas operações de escrita garante "tudo ou nada". `@Transactional(readOnly = true)` nas leituras.
- No `update` não há chamada a `save`: a entidade carregada dentro da transação é gerenciada pelo Hibernate, que detecta a mudança (*dirty checking*) e gera o `UPDATE` ao final.

### 4. Validação

```bash
./mvnw compile
```

<Resultado: BUILD SUCCESS.>

## Decisões

| Decisão | Motivo |
|---|---|
| Exceções de negócio próprias | Dão significado ao erro e permitem mapear cada uma para um status HTTP no `@RestControllerAdvice` |
| Service sem nenhuma referência a HTTP | Permite reuso em outros pontos de entrada (mensageria, jobs) e testes sem servidor |
| Comparação de nome ignorando maiúsculas e minúsculas | "Papelaria" e "papelaria" são a mesma categoria para o usuário |
| Apagar sem checagem de uso por enquanto | Ainda não existem produtos. A regra "não apagar categoria em uso" entra com o módulo de produtos |

## Pontos de atenção

- A checagem `existsByNameIgnoreCase` no Service não basta contra concorrência: duas requisições simultâneas podem passar pela verificação antes de qualquer uma gravar. A proteção definitiva é a restrição `UNIQUE` do banco, já criada na migration. Esse erro do banco também precisará ser tratado.
- A restrição `UNIQUE` do PostgreSQL diferencia maiúsculas de minúsculas. A regra "ignorar caixa" hoje existe só no Service. Se for necessário garantir no banco, será preciso um índice único em `lower(name)`.

## Aprendizados

- Controller, Service e Repository têm responsabilidades distintas: o Controller traduz HTTP, o Service decide o que pode ser feito e o Repository acessa o banco.
- Dirty checking: dentro de uma transação, alterar uma entidade gerenciada basta para o Hibernate gravar a mudança.
- O Spring só desfaz transações automaticamente em exceções não verificadas (`RuntimeException`) por padrão.

## Problemas encontrados

<Nenhum até o momento. Registrar aqui qualquer erro de compilação ou de import que aparecer.>

## Próximos passos

- DTOs com `record` (`CategoryRequest` e `CategoryResponse`)
- Controller REST com validação (`@Valid`)
- `@RestControllerAdvice` para traduzir as exceções em 404, 409 e 400
- Coleção de requisições no Bruno
- Testes unitários do Service com JUnit e Mockito