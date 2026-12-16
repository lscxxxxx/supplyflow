# 03 - Primeiro módulo: catalog (entidade e repository)

Registro da criação do primeiro módulo do monólito modular e da primeira entidade JPA.

## Objetivo

Mapear a tabela `category` (criada pela migration do Flyway) para uma entidade Java e criar o repository, validando que o Hibernate reconhece o schema.

## O que foi feito

### 1. Correção do pacote base

O Spring Initializr gerou a classe principal em `com.supplyflow.supplyflow`, porque somou o Group (`com.supplyflow`) com o nome do projeto (`supplyflow`). O pacote base foi movido para `com.supplyflow`, para que os módulos fiquem como subpacotes diretos:

```
src/main/java/com/supplyflow/
├── SupplyflowApplication.java
└── catalog/
    ├── Category.java
    └── CategoryRepository.java
```

Isso importa porque o Spring procura beans (`@Service`, `@Repository`, `@RestController`...) a partir do pacote da classe `@SpringBootApplication` e de seus subpacotes.

### 2. Entidade `Category`

Classe `com.supplyflow.catalog.Category`, mapeada para a tabela `category`:

- `@Entity` e `@Table(name = "category")` ligam a classe à tabela.
- `@Id` e `@GeneratedValue(strategy = GenerationType.IDENTITY)` delegam a geração do id ao banco (`BIGSERIAL`).
- `@Column` define as restrições (`nullable`, `unique`, `length`).
- `@PrePersist` preenche `createdAt` antes de gravar.
- Construtor `protected` sem argumentos, exigido pelo JPA, e construtor público com o nome.
- Getters e setters escritos à mão, sem Lombok, para entender o que acontece por baixo.

### 3. Repository `CategoryRepository`

```java
public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByNameIgnoreCase(String name);
}
```

É apenas uma interface. O Spring Data gera a implementação em tempo de execução, incluindo `save`, `findById`, `findAll` e `deleteById`. O método `existsByNameIgnoreCase` é gerado a partir do nome ("exists by name, ignore case").

### 4. Validação

```bash
./mvnw spring-boot:run
```

Com `ddl-auto: validate`, o Hibernate confere se a entidade bate com a tabela na inicialização. <A aplicação subiu sem erros de validação.>

## Decisões

| Decisão | Motivo |
|---|---|
| Começar como monólito modular | É o primeiro contato com Spring Boot e o domínio ainda não é bem conhecido. Errar a fronteira entre serviços é caro. |
| Extrair o módulo `notifications` como primeiro microsserviço quando o RabbitMQ entrar | Será o primeiro caso com motivo concreto para separar: consumo assíncrono de eventos. |
| Pacotes por módulo de domínio (`catalog`, `suppliers`, `procurement`...) | Facilita a extração futura de módulos e deixa as fronteiras explícitas. |
| Entidade sem Lombok | Entender o código antes de usar atalhos. |

## Problemas encontrados

| Problema | Causa | Solução |
|---|---|---|
| `The declared package "com.supplyflow.catalog" does not match the expected package "com.supplyflow.supplyflow.catalog"` | O Initializr gerou o pacote base duplicado (Group + nome do projeto) | Mover a classe principal e os testes para `com.supplyflow`, ajustar a linha `package` e conferir com `grep -r "com.supplyflow.supplyflow" src` |

## Aprendizados

- **Injeção de dependência:** no Spring, os objetos anotados (`@Service`, `@Repository`...) são criados e ligados pelo container. Declara-se o que se precisa no construtor, e o framework entrega.
- **Spring Boot é Spring pré-configurado:** a autoconfiguração olha as dependências do `pom.xml` e configura o servidor, o `DataSource`, o Flyway e o JSON sozinha.
- **JPA é um contrato, Hibernate é a implementação.** `@Entity`, `@Id` e `@Column` são do JPA (`jakarta.persistence`). `JpaRepository` é do Spring Data.
- **`javax` virou `jakarta`:** o Java EE foi doado à Eclipse Foundation e renomeado para Jakarta EE. O Spring Boot 3 usa `jakarta.*`. Tutoriais antigos com `javax.persistence` não compilam em projetos Spring Boot 3.
- **Repositories por nome de método:** o Spring Data monta a consulta lendo o nome (`existsByNameIgnoreCase`).

## Próximos passos

- Service com a regra de unicidade do nome da categoria
- Controller REST (criar, listar, buscar, atualizar e apagar)
- DTOs com `record`
- Validação com Bean Validation
- Tratamento de erros com `@RestControllerAdvice`
- Coleção de requisições no Bruno
- Primeiros testes com JUnit e Mockito