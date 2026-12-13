# 01 - Setup do ambiente

Registro de como o ambiente de desenvolvimento do SupplyFlow foi preparado.

## Ambiente

| Item | Versão / detalhe |
|---|---|
| Sistema operacional | Debian 13 (distribuição Policorp) |
| Editor | Visual Studio Code |
| Java | OpenJDK 21.0.13 |
| Build | Maven 3.10.2, via Maven Wrapper (`./mvnw`) |
| Spring Boot | <versão escolhida no Initializr> |
| Containers | Docker Engine 26.1.5 (pacote `docker.io`) |
| Testes de API | Bruno |

## O que foi feito

### 1. Docker

- Instalado o Docker Engine pelos repositórios do Debian (`docker.io`). Ele funciona só pela linha de comando, sem interface gráfica nem ícone no menu.
- Usuário adicionado ao grupo `docker`, para rodar sem `sudo`:

  ```bash
  sudo usermod -aG docker $USER
  ```

- Instalação validada com `docker run hello-world`.
- Instalado o Docker Compose pelo `apt`.
- Para praticar os conceitos básicos (imagem, container, porta, volume), foram criados containers de estudo com PostgreSQL e MongoDB:

  ```bash
  docker run --name pg-dev -e POSTGRES_PASSWORD=<senha> -p 5432:5432 \
    -v pgdata:/var/lib/postgresql/data -d postgres:17

  docker run --name mongo-dev -p 27017:27017 \
    -v mongodata:/data/db -d mongo:8
  ```

- Comandos do dia a dia: `docker ps`, `docker ps -a`, `docker start`, `docker stop`, `docker logs`, `docker exec -it`.

### 2. Git e GitHub

- Git configurado com nome, e-mail e branch padrão `main`.
- Chave SSH (ed25519) gerada e cadastrada no GitHub:

  ```bash
  ssh-keygen -t ed25519 -C "<e-mail>"
  ssh -T git@github.com
  ```

- Repositório `supplyflow` criado como público, com `.gitignore` de Java e licença MIT, e clonado via SSH.
- Mensagens de commit seguem prefixos: `feat:`, `fix:`, `docs:`, `test:`, `chore:`.

### 3. Java

- JDK 21 instalado:

  ```bash
  sudo apt install openjdk-21-jdk
  java -version
  javac -version
  ```

- Validado com um arquivo de teste (`java Ola.java`), que imprimiu `Java 21 funcionando`.
- Extensões do VS Code: Extension Pack for Java, Spring Boot Extension Pack e Docker.

### 4. Projeto Spring Boot

Gerado em start.spring.io com:

- Maven, Java 21, Jar
- Group `com.supplyflow`, Artifact `supplyflow`
- Dependências: Spring Web, Spring Data JPA, PostgreSQL Driver, Flyway Migration, Validation, Actuator <e Lombok, se adicionou>

O conteúdo do `.zip` foi extraído numa pasta temporária e copiado para a raiz do repositório, para não criar uma subpasta `supplyflow/supplyflow`. O `cp -n` preservou o `.gitignore` original.

Segurança, RabbitMQ, Redis e as demais tecnologias entram nas etapas em que forem necessárias.

### 5. Validação final

```bash
./mvnw -v
```

Retornou Maven 3.10.2 com Java 21.

## Problemas encontrados

| Problema | Causa | Solução |
|---|---|---|
| Docker sem ícone no menu de aplicativos | O `docker.io` é só linha de comando, não tem interface | Uso pelo terminal