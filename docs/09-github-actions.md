# 09 - Integração contínua com GitHub Actions

Registro da configuração do CI do SupplyFlow.

## Objetivo

Compilar e testar o projeto automaticamente em uma máquina limpa a cada push na `main` e a cada pull request, para detectar problemas que só aparecem fora da máquina de desenvolvimento.

## Conceitos

- **Workflow:** arquivo YAML em `.github/workflows/` com a automação.
- **Evento (`on`):** o gatilho (push, pull request).
- **Job:** conjunto de passos executados na mesma máquina.
- **Runner:** máquina virtual do GitHub (`ubuntu-latest`).
- **Step:** um passo, que pode ser um comando (`run`) ou uma action pronta (`uses`).
- **Service container:** container auxiliar, como o PostgreSQL, que o GitHub sobe ao lado do job.

## O que foi feito

### 1. Workflow `.github/workflows/ci.yml`

- Dispara em push na `main` e em pull requests para a `main`.
- `permissions: contents: read`: o workflow só lê o repositório (princípio do menor privilégio).
- `concurrency`: cancela execuções antigas quando há um push novo no mesmo branch.
- Service container com `postgres:17`, com o mesmo banco, usuário e senha do `application.yml`, e `healthcheck` com `pg_isready`.
- Passos: `actions/checkout`, `actions/setup-java` (Temurin 21, com cache do Maven) e `./mvnw -B verify`.

O PostgreSQL é necessário porque o `SupplyflowApplicationTests` sobe o contexto completo do Spring e conecta no banco. Quando o Testcontainers for adotado, o banco passará a ser subido pelos próprios testes.

### 2. Selo no README

Adicionado o badge de status do workflow no topo do `README.md`.

### 3. Validação do caminho feliz

O primeiro build na `main` ficou <verde>.

### 4. Validação do caminho de falha

Em um branch temporário (`test/ci-failure`), a verificação de nome duplicado do `CategoryService.create` foi comentada de propósito, e um pull request foi aberto. O CI reprovou o commit.

No log do Maven:

- `CategoryServiceTest.create_throwsDuplicate_whenNameExists` falhou com "Expecting code to raise a throwable", porque a exceção esperada não foi lançada.
- `CategoryServiceTest.create_savesCategory_whenNameIsUnique` falhou com `UnnecessaryStubbing`, porque o Service deixou de chamar `existsByNameIgnoreCase`, e o Mockito estrito detectou a configuração sem uso.
- O `CategoryControllerTest` continuou verde, pois mocka o Service e não enxerga a regra.

O pull request foi fechado sem merge, e o branch foi apagado.

## Decisões

| Decisão | Motivo |
|---|---|
| Rodar `./mvnw -B verify` | Usa o mesmo Maven Wrapper do desenvolvimento, e `verify` compila, testa e empacota |
| Service container com PostgreSQL | O teste de contexto do Spring precisa de banco, e o runner vem limpo |
| `permissions: contents: read` | O workflow não precisa de nenhuma permissão de escrita |
| `cache: maven` | Acelera as execuções seguintes |
| Exercício de falha em um branch separado | Ver o CI reprovar sem sujar a `main` |

## Problemas encontrados

| Problema | Causa | Solução |
|---|---|---|
| Alteração não commitada acompanhou a troca de branch | O Git leva mudanças pendentes ao trocar para um branch que não conflita com elas | Conferir com `git status` e `git branch --show-current` antes de commitar |
| Push no branch de teste não disparou o CI | O workflow só roda em push na `main` e em pull requests | Abrir um pull request para a `main` |
| `git push origin --delete` desnecessário | O branch já tinha sido apagado pela interface do GitHub ao fechar o PR | Usar `git fetch --prune` para limpar a referência local |
| <Registrar outros problemas, como erro de versão de action ou permissão do `mvnw`> | | |

## Aprendizados

- O CI executa o projeto numa máquina limpa e acusa dependências escondidas do ambiente local, como o banco.
- O log do Maven termina com um resumo genérico. O teste que falhou aparece mais acima, na seção `Failures` e `Errors`.
- O Mockito estrito reprova configurações (`when`) que o código não usa. Isso também detecta mudanças na estrutura do código, e não só no resultado.
- Cada camada de teste enxerga um tipo de erro. O controller com Service mockado não percebe a remoção de uma regra de negócio.
- Um pull request com CI vermelho mostra o mecanismo que impede código quebrado de chegar à `main`.

## Próximos passos

- Replicar o molde (entity, repository, service, DTOs, controller e testes) para um segundo cadastro
- Testes de integração com Testcontainers, eliminando a dependência do service container
- Spring Security e JWT (etapa 2)
- Evoluir o pipeline: relatório de testes, análise estática e, mais adiante, Jenkins