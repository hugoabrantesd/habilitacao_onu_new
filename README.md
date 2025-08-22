# Habilitação de ONU - Backend

## Sobre o projeto
O Habilitação de ONU é um backend para automatizar o processo de ativação de clientes FTTH (fibra óptica) em provedores de internet. Ele disponibiliza uma REST API para:
- Gerenciar usuários, cidades e OLTs
- Buscar, vincular, reiniciar ou desabilitar (unauth) ONUs
- Autenticar usuários e proteger endpoints com JWT (no perfil de produção)

A principal motivação é reduzir tarefas manuais e o fluxo de ligações na central de atendimento, aumentando a produtividade.

### Conceitos: OLT e ONU
- OLT: Equipamento que gerencia e distribui o acesso à rede, administrando as funções de um provedor.
- ONU: Unidade de rede óptica que converte o sinal óptico em elétrico na arquitetura FTTH.

## Requisitos funcionais (resumo)
- Login/logout
- CRUD de usuários
- CRUD de cidades
- CRUD de OLT
- Operações com ONUs (buscar, vincular, reiniciar, desautorizar)

## Requisitos não funcionais
- Desempenho
- Reusabilidade
- Segurança
- Alertas (integração com Actuator, Spring Boot Admin e Telegram)

## Tecnologias utilizadas
- Java 17, Maven
- Spring Boot (Web, Data JPA, Security, Validation, Actuator)
- Spring Boot Admin (cliente)
- JWT (io.jsonwebtoken)
- PostgreSQL, JPA/Hibernate
- Docker
- Testes: JUnit 5

---

## Como executar
Por padrão, o projeto inicia com o perfil "test" (ver `src/main/resources/application.properties`). Nesse perfil, a segurança por JWT NÃO é aplicada e alguns controllers ficam ativos para facilitar o desenvolvimento.

Porta padrão: 60000

### Pré-requisitos
- Java 17+
- Maven 3.8+
- PostgreSQL em execução

### Banco de dados
- Perfil test: configure o PostgreSQL em `src/main/resources/application-test.properties` (valores padrão de exemplo):
  - spring.datasource.url=jdbc:postgresql://localhost:5432/habilitacao_onu
  - spring.datasource.username=postgres
  - spring.datasource.password=13111992
  - spring.jpa.hibernate.ddl-auto=update
  - server.port=60000

- Perfil prod: variáveis de ambiente (lidas em `application-prod.properties`):
  - DATABASE_HOST, DATABASE_PORT, DATABASE_NAME, DATABASE_USER, DATABASE_PASSWORD
  - SPRING_BOOT_ADMIN_USER, SPRING_BOOT_ADMIN_PASSWORD (se usar o Admin)
  - hab.jwt.secret, hab.jwt.expiration (podem ser definidos/ajustados via ambiente)

### Rodando no perfil de desenvolvimento (test)
- Via Maven (hot run):
  - mvn spring-boot:run -Dspring-boot.run.profiles=test
- Ou empacotando e executando:
  - mvn clean package -DskipTests
  - java -jar target/server_olts.jar --spring.profiles.active=test

### Rodando no perfil de produção (prod)
- Defina as variáveis de ambiente do banco e JWT conforme acima.
- Execute com o perfil prod:
  - mvn spring-boot:run -Dspring-boot.run.profiles=prod
  - ou: java -jar target/server_olts.jar --spring.profiles.active=prod

---

## Docker
Um Dockerfile simples está incluído.

Passos:
1. Empacote o jar:
   - mvn clean package -DskipTests
2. Build da imagem:
   - docker build -t habilitacao-onu-backend .
3. Executar o container (exemplo usando perfil prod na porta 60000):
   - docker run -e SPRING_PROFILES_ACTIVE=prod \
       -e DATABASE_HOST=host.docker.internal \
       -e DATABASE_PORT=5432 \
       -e DATABASE_NAME=habilitacao_onu \
       -e DATABASE_USER=postgres \
       -e DATABASE_PASSWORD=secret \
       -e hab.jwt.secret="um-segredo-forte-aqui" \
       -p 60000:60000 \
       --name habilitacao-onu habilitacao-onu-backend

Observações:
- O jar final é gerado como `target/server_olts.jar` (ver <finalName> no pom.xml).
- Ajuste as variáveis para seu ambiente de banco e JWT.

---

## Autenticação e segurança (perfil prod)
- Endpoint de login: POST /auth/login
  - Body JSON:
    - { "email": "usuario@dominio.com", "password": "sua-senha" }
  - Resposta (200):
    - { "token": "<jwt>", "type": "Bearer" }
- Use o token no header Authorization para acessar endpoints protegidos:
  - Authorization: Bearer <jwt>
- Endpoints públicos (perfil prod):
  - POST /usuario/cadastrar (cadastro de usuário)
  - POST /auth/login
  - GET /actuator/**

Autorizações adicionais (perfil prod):
- ADMIN é exigido para deleção/atualização de usuários e consultas sensíveis (ver SecurityConfigs.java).

---

## Principais endpoints (resumo)
Base URL: http://localhost:60000

- Usuários (/usuario)
  - POST /cadastrar
  - GET /buscar-todos
  - GET /buscar/{id}
  - PATCH /atualizar
  - PATCH /atualizar-senha
  - DELETE /deletar/{id}
  - DELETE /deletar-por-email

- Cidades (/cidade) [ativo no perfil prod]
  - POST /adicionar
  - GET /buscar
  - GET /buscar/{name}
  - DELETE /deletar/{cityId}

- OLT (/olt)
  - POST /adicionar-olt
  - GET /buscar/{nomeCidade}
  - GET /buscar-habilitadas
  - PATCH /atualizar
  - GET /buscar-macs/{cityName}
  - GET /buscar-macs-from-ip/{ip}
  - POST /vincular-onu
  - POST /reiniciar-ou-desvincular-onu
  - POST /adicionar-usuario
  - DELETE /deletar-usuario

Observação de perfis:
- Alguns controllers/endpoints estão anotados com @Profile("test"), @Profile("prod") ou ambos. No perfil test, a segurança JWT não é aplicada (classe SecurityConfigs está ativa apenas em prod), facilitando testes locais.

---

## Testes
- Executar testes:
  - mvn test

## Actuator e Monitoramento
- Actuator expõe métricas/saúde em /actuator/** (permitido publicamente em prod por configuração atual.
- Cliente do Spring Boot Admin configurado em `application-prod.properties`.

## Estrutura do projeto (resumo)
- src/main/java/br/com/hugo/habilitacao_onu_new
  - controller, service, repository, model, dto, security, utils
- src/main/resources
  - application.properties (define perfil ativo: test)
  - application-test.properties (configs locais)
  - application-prod.properties (configs via variáveis de ambiente)

## Boas práticas e dicas
- Altere as credenciais padrão de `application-test.properties` antes de usar em produção.
- Use um segredo JWT forte e seguro em produção (hab.jwt.secret).
- Considere restringir /actuator/** em produção apenas a ADMIN ou rede interna.
- Para logs/observabilidade, integre com seu stack (ex.: Prometheus/Grafana via Actuator metrics).

---

## Concorrência e Threads
Esta aplicação usa concorrência para realizar tarefas de varredura e sincronização de ONUs em segundo plano no perfil de produção.

Como funciona:
- Disparador: Um listener `OltListener` (@Profile("prod")) escuta o evento `ApplicationStartedEvent` e é anotado com `@Async`, iniciando um processamento assíncrono ao subir a aplicação.
- Pool de threads: Dentro do listener, é criado um `ExecutorService` com `Executors.newFixedThreadPool(N)`, onde `N` é a quantidade de OLTs com busca habilitada (`enableToSearch = true`).
- Tarefas (Callables): Para cada OLT, é criada uma instância de `ThreadOLT` (implementa `Callable<Boolean>`), que:
  - Conecta à OLT via Telnet (`TelnetVsolution`), coleta MACs de ONUs (método `getAllMACsONU(cityName)`),
  - Compara com o estado atual do banco (`DesauthorizedONUdtoRepository.findByOltId(...)`),
  - Persiste inclusões (`saveAll`) ou exclusões (`deleteAll`) necessárias e dá `flush()` ao final.
- Execução cíclica: O `ExecutorService.invokeAll(...)` dispara as tarefas em paralelo e, em seguida, o listener aguarda antes do próximo ciclo:
  - Entre 07:00 e 18:00: aguarda 2 minutos (`awaitTermination(2, TimeUnit.MINUTES)`).
  - Fora desse intervalo: aguarda 12 horas (`awaitTermination(12, TimeUnit.HOURS)`).
- Adaptação dinâmica: Se a quantidade de OLTs habilitadas mudar, o listener encerra o executor atual (`shutdown()`), recalcula o tamanho do pool e recria o executor com o novo tamanho.

Arquivos relevantes:
- `listener/OltListener.java`: orquestração das threads, janela de execução e recriação do pool.
- `threads/ThreadOLT.java`: tarefa unitária por OLT (Callable) fazendo I/O (Telnet) e sincronização de dados.

Configuração e ajustes:
- Perfil: o processamento roda apenas em `prod` (classe anotada com `@Profile("prod")`). No perfil `test`, este ciclo não será executado.
- Tamanho do pool: derivado automaticamente da contagem de OLTs habilitadas; para reduzir concorrência, desabilite OLTs específicas (flag `enableToSearch`).
- Janela/cadência: ajuste os valores de `awaitTermination` em `OltListener` para aumentar/diminuir a frequência de varreduras conforme a necessidade.
- Encerramento: o listener chama `shutdown()` ao sair do loop. Caso precise encerrar de forma mais imediata em situações excepcionais, considere `shutdownNow()` com o devido tratamento.

Boas práticas adotadas e observações:
- Tarefas de rede/IO (Telnet) são isoladas por OLT evitando bloqueio do fluxo principal da aplicação.
- Uso de `Callable` permite futura captura/inspeção de resultados se necessário.
- Exceções durante Telnet/sincronização devem ser logadas e tratadas para que uma OLT problemática não afete as demais (verifique logs ao ajustar cadência). 
- Para cenários com muitas OLTs, avalie limites de recursos (CPU/RAM/FDs) e, se necessário, imponha um limite máximo de threads ou use uma fila.

---

## Autor
- Hugo Abrantes de Lira
- LinkedIn: https://www.linkedin.com/in/hugoabrantesd
