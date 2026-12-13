# 02 - Base da aplicação

Registro da configuração do banco de dados e da primeira migration do SupplyFlow.

## Objetivo

Ter a aplicação Spring Boot conectada a um PostgreSQL rodando em container, com o schema versionado pelo Flyway.

## O que foi feito

### 1. PostgreSQL com Docker Compose

Criado o `docker-compose.yml` na raiz do projeto com o serviço `postgres`:

- Imagem `postgres:17`
- Banco, usuário e senha `supplyflow` (credenciais apenas para desenvolvimento local)
- Porta `5432` exposta
- Volume `supplyflow_pgdata`, para os dados sobreviverem à recriação do container
- `healthcheck` com `pg_isready`, para saber quando o banco está pronto

O container antigo de estudo (`pg-dev`) foi parado para liberar a porta 5432:

```bash
docker stop pg-dev
docker compose up -d
```

### 2. Configuração da aplicação

O `application.properties` foi trocado por `application.yml`, com:

- Conexão com o PostgreSQL via `jdbc:postgresql://localhost:5432/supplyflow`
- `ddl-auto: validate`: o Hibernate apenas confere se as tabelas batem com as entidades. Quem cria e altera tabelas é o Flyway.
- `open-in-view: false`, para evitar consultas ao banco fora da camada de serviço
- Flyway habilitado

### 3. Primeira migration

Criado `src/main/resources/db/migration/V1__create_category.sql` com a tabela `category`.

O nome segue o padrão do Flyway: `V<versão>__<descrição>.sql`, com **dois underscores** depois da versão.

### 4. Validação

```bash
./mvnw spring-boot:run
curl http://localhost:8080/actuator/health
docker exec -it supplyflow-postgres psql -U supplyflow -d supplyflow -c "\dt"
```

- O Actuator respondeu `{"status":"UP"}`.
- O banco passou a listar as tabelas `category` e `flyway_schema_history`.

## Problemas encontrados

| Problema | Causa | Solução |
|---|---|---|
| `curl` no Actuator não retornou nada | A aplicação ainda estava iniciando | Esperar a linha `Started SupplyflowApplication` nos logs antes de testar |
| Tabela `category` não foi criada, e `flyway_schema_history` ficou vazia | O arquivo da migration nunca foi gravado em disco, porque o Auto Save do VS Code vem desligado | Conferir com `ls` e `cat`, ligar o Auto Save, recriar o arquivo e reiniciar a aplicação |

## Aprendizados

- A aplicação ocupa o terminal enquanto roda, então as conferências são feitas em um segundo terminal.
- O Flyway só procura migrations quando a aplicação inicia. Criar o arquivo depois não tem efeito até reiniciar.
- Uma tabela `flyway_schema_history` vazia indica que o Flyway rodou, mas não encontrou nenhuma migration.
- Quando algo "não acontece" e não há erro, vale conferir primeiro se o arquivo existe onde se pensa que existe.
- Volumes preservam os dados do banco mesmo quando o container é apagado.

## Próximos passos

- Primeiro fluxo em camadas com o cadastro de categorias: entidade, repository, service e controller
- Testar os endpoints com o Bruno
- Primeiros testes automatizados