# 08 - Documentação da API com OpenAPI e Swagger UI

Registro da documentação automática da API com springdoc-openapi.

## Objetivo

Gerar a documentação interativa da API a partir do código, para que ela nunca fique desatualizada e possa ser consultada e testada pelo navegador.

## Conceitos

- **OpenAPI:** especificação (JSON ou YAML) que descreve uma API REST: rotas, métodos, parâmetros, corpos e respostas.
- **Swagger UI:** página web que lê esse contrato e permite explorar e testar os endpoints.
- **springdoc-openapi:** biblioteca que examina controllers, DTOs e anotações em tempo de execução e gera o contrato sozinha.

## O que foi feito

### 1. Dependência

Adicionado o `springdoc-openapi-starter-webmvc-ui` na versão <3.0.3> ao `pom.xml`. A linha 3.x é a que suporta o Spring Boot 4. A linha 2.x é para o Spring Boot 3 e não deve ser usada aqui.

### 2. Endpoints gerados

- Interface: `http://localhost:8080/swagger-ui/index.html`
- Contrato: `http://localhost:8080/v3/api-docs`

### 3. `OpenApiConfig`

Classe `@Configuration` em `com.supplyflow.shared` com um `@Bean` do tipo `OpenAPI`, definindo título, descrição e versão da API.

### 4. Anotações no controller

- `@Tag` agrupa os endpoints como "Categorias".
- `@Operation` descreve o resumo de cada endpoint.
- `@ApiResponse` lista os status possíveis, incluindo os erros 400, 404 e 409 produzidos pelo `GlobalExceptionHandler`.

### 5. Anotações nos DTOs

`@Schema` descreve cada campo e fornece um exemplo, usado no "Try it out". As restrições de `@NotBlank` e `@Size` são lidas automaticamente.

### 6. Validação

- O Swagger UI exibiu os cinco endpoints com título, resumos e respostas.
- O "Try it out" executou as operações com sucesso.
- Os testes de service e de controller continuaram passando:

```bash
./mvnw test -Dtest='CategoryServiceTest,CategoryControllerTest'
```

## Decisões

| Decisão | Motivo |
|---|---|
| Gerar a documentação a partir do código | Não fica desatualizada e dispensa manter um YAML à mão |
| Anotações só de documentação (`@Operation`, `@ApiResponse`, `@Schema`) | Descrevem o contrato sem alterar o comportamento da API |
| Manter o Bruno além do Swagger | O Bruno é a coleção de testes manuais versionada. O Swagger é a documentação para quem consome a API |

## Problemas encontrados

<Nenhum, ou registrar aqui o que apareceu.>

## Aprendizados

- A versão do springdoc precisa combinar com a do Spring Boot: 2.x para o Boot 3 e 3.x para o Boot 4.
- `@Configuration` e `@Bean` servem para registrar no Spring objetos de classes que não são suas e que, por isso, não dá para anotar com `@Service`.
- O springdoc infere rotas, tipos e validações. As anotações servem para o que ele não consegue adivinhar: o propósito de cada endpoint e as respostas de erro.
- O contrato `/v3/api-docs` pode ser importado em ferramentas como o Bruno e geradores de cliente.

## Ponto de atenção

Com o Spring Security (etapa 2), as rotas `/swagger-ui/**` e `/v3/api-docs/**` serão bloqueadas por padrão. Será preciso liberá-las e configurar o botão **Authorize** para aceitar o token JWT.

## Próximos passos

- GitHub Actions (build e testes a cada push)
- Testes de integração com Testcontainers
- Replicar o molde para os demais cadastros
- Spring Security e JWT