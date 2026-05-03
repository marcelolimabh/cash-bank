# Tasks
- [x] Task 1: Inicializar repositório e baseline do projeto
  - [x] Criar estrutura do projeto (build tool, Java 21, Spring Boot) e padronizar nomes em inglês
  - [x] Inicializar Git (git init), .gitignore e estrutura inicial de diretórios

- [x] Task 2: Provisionar ambiente local (Kafka + PostgreSQL)
  - [x] Criar docker-compose com Kafka (KRaft) e PostgreSQL
  - [x] Adicionar instruções de execução local no README (como subir/parar e portas)

- [x] Task 3: Definir contratos de mensagens e padrões de rastreio
  - [x] Definir records para Command/Event envelopes (eventId, correlationId, causationId, occurredAt, schemaVersion)
  - [x] Definir payloads: DepositCommand, WithdrawCommand, TransactionRecordedEvent, WithdrawalRejectedEvent (ou equivalente)
  - [x] Definir convenção de chave Kafka (accountId) e nomes de tópicos

- [x] Task 4: Implementar Write Path (API REST → Kafka Commands)
  - [x] Implementar endpoints REST: create account (opcional), deposit, withdraw
  - [x] Implementar producer Kafka com publicação assíncrona e tratamento de erro
  - [x] Propagar correlationId (header/geração) em logs e mensagens

- [x] Task 5: Implementar Command Processor (Kafka Commands → Domain Events)
  - [x] Consumir comandos com consumer group dedicado
  - [x] Aplicar regra de negócio (saldo suficiente para saque)
  - [x] Publicar eventos de domínio e garantir idempotência (dedup por eventId)
  - [x] Configurar retry/backoff e Dead Letter Topic (DLT)

- [x] Task 6: Implementar Read Path (Event Projector → PostgreSQL)
  - [x] Consumir eventos e atualizar projeções: account_balance e account_statement
  - [x] Garantir idempotência também no projetor (dedup por eventId)
  - [x] Implementar endpoints de consulta: get balance, get statement

- [x] Task 7: Observabilidade e DX (Developer Experience)
  - [x] Padronizar logs (eventId/correlationId) sem expor dados sensíveis
  - [x] Incluir exemplos de payloads e fluxo ponta a ponta no README

- [x] Task 8: Postman collection
  - [x] Criar collection com requests para deposit, withdraw, balance, statement (e create account se existir)
  - [x] Incluir variáveis de ambiente (baseUrl, accountId) e exemplos

- [x] Task 9: README completo (didático)
  - [x] Explicar arquitetura (CQRS leve + tópicos + consumer groups + ordering por key)
  - [x] Explicar semânticas de entrega, idempotência, retries e DLT
  - [x] Explicar como rodar localmente (Docker Compose + apps), como testar via Postman
  - [x] Explicar onde o projeto demonstra Java 21 (records, async/virtual threads)

- [x] Task 10: Validação automatizada
  - [x] Adicionar testes unitários mínimos para regras (ex.: saque com/sem saldo)
  - [x] Adicionar testes de integração (quando possível) para producer/consumer e projeções

# Task Dependencies
- Task 3 depende de Task 1
- Task 4 depende de Task 3 e Task 2
- Task 5 depende de Task 3 e Task 2
- Task 6 depende de Task 5 e Task 2
- Task 8 depende de Task 4 e Task 6
- Task 9 depende de Task 2, Task 3, Task 4, Task 5 e Task 6
- Task 10 depende de Task 4, Task 5 e Task 6
