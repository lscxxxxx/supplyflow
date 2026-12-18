# 10 - Decisão: estrutura de pacotes por funcionalidade

**Status:** aceita
**Data:** 2026-12-17

## Contexto

O módulo `catalog` tinha uma única entidade (categoria) e todos os arquivos ficavam no mesmo pacote. Com a chegada do segundo cadastro (unidades de medida) e dos próximos (fornecedores, produtos), era preciso definir como organizar o código antes que a estrutura se tornasse difícil de mudar.

O documento do projeto prevê um monólito modular, com módulos de domínio (`identity`, `catalog`, `suppliers`, `procurement`, `inventory`, `notifications`) que possam ser extraídos para serviços no futuro. Também há o objetivo explícito de aprender arquitetura, além do framework.

## Opções consideradas

### A) Organização por camada

`controller/`, `service/` e `repository/` dentro do módulo.

- Prós: é o formato mais comum em tutoriais.
- Contras: o código de uma mesma funcionalidade fica espalhado em várias pastas, e extrair um módulo exige reunir arquivos de vários lugares.

### B) Organização por funcionalidade

Um subpacote por entidade ou funcionalidade dentro de cada módulo.

- Prós: tudo de "categoria" fica junto, as pastas são pequenas e coesas, e a extração de um módulo é mais simples.
- Contras: não impõe, por si só, a direção das dependências entre as camadas.

### C) Funcionalidade no macro e arquitetura hexagonal no micro

Dentro de cada funcionalidade: `domain/`, `application/` (casos de uso e portas) e `infrastructure/` (adaptadores web e de persistência), com o modelo de domínio separado da entidade JPA.

- Prós: o domínio fica livre de framework, a persistência vira um detalhe plugável, os casos de uso são testáveis sem Spring e há um caminho claro para novos adaptadores de entrada, como consumidores de mensagens.
- Contras: cerca de 13 a 14 arquivos por cadastro simples contra cerca de 8, com mapeadores entre domínio e entidade JPA. Perde-se o *dirty checking* do Hibernate, e o `save` passa a ser explícito. Para CRUD simples, a estrutura é maior que o problema. Ainda por cima, o projeto está no primeiro contato com Spring Boot, e o custo competiria com o aprendizado do framework.

## Decisão

Adotar a **opção B**: organização por funcionalidade, com camadas simples (controller, service, repository, entidade e DTOs) dentro de cada pacote de entidade.

```
com.supplyflow
├── SupplyflowApplication
├── shared
│   ├── config        (OpenApiConfig)
│   └── error         (GlobalExceptionHandler e exceções-base)
└── catalog
    ├── category      (entidade, repository, service, controller, DTOs, exceções)
    └── unitofmeasure (idem)
```

Os testes espelham a mesma estrutura em `src/test/java`.

### Regras de convivência entre módulos

- Um módulo só acessa outro pelo **service** e pelos **DTOs**, nunca pelo repository ou pela entidade do outro.
- O código em `shared` não deve conhecer módulos de negócio. As exceções específicas de cada módulo herdam de exceções-base definidas em `shared.error`.

## Consequências

**Positivas**

- Estrutura simples, adequada ao momento de aprendizado do framework.
- Fronteiras de módulo explícitas, o que preserva a possibilidade de extrair módulos para serviços.
- Refatoração feita enquanto havia uma única entidade, com custo baixo, protegida pelos testes existentes.

**Negativas e aceitas**

- A entidade JPA é também o modelo de negócio, então as regras ficam acopladas ao Hibernate e ao Spring Data.
- A direção das dependências entre camadas depende de disciplina, e não é imposta pela estrutura.

## Quando revisitar

A opção C deve ser reavaliada quando houver módulos com regras de negócio complexas, em especial `procurement` (alçadas de aprovação, transições de status) e `inventory` (recebimento parcial, concorrência, idempotência). Nesses módulos, o domínio rico justifica o custo da separação. A migração pode ser feita módulo a módulo, e os testes existentes protegem o comportamento durante a mudança.

Também pode ser adotado um teste de arquitetura (ArchUnit) para impor as regras de convivência entre módulos no CI.

## Aprendizados

- JPA é uma especificação, Hibernate é a implementação e Spring Data JPA é uma camada de conveniência por cima.
- Dentro de uma transação, o Hibernate acompanha as entidades carregadas e grava as alterações sozinho (*dirty checking*). Isso é conveniente, mas acopla o modelo de negócio ao framework.
- Arquitetura em camadas, hexagonal e outras são escolhas com custo e benefício. Não existe uma "mais correta" para todos os casos.
- Na arquitetura hexagonal, as dependências apontam para o núcleo: o negócio define portas (interfaces) e a tecnologia as implementa por meio de adaptadores.

## Próximos passos

- Criar o cadastro de unidades de medida seguindo esta estrutura
- Criar exceções-base em `shared.error` e fazer o `GlobalExceptionHandler` depender delas