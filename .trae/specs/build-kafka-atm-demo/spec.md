# Kafka ATM Demo (Java 21 + Spring Boot) Spec

## Why
Construir um projeto de portfólio que demonstre, de forma didática, o uso de Kafka com Java 21 e Spring Boot em uma arquitetura orientada a eventos, servindo de base para um artigo técnico (Medium/LinkedIn).

## What Changes
- Criar um projeto Java 21 (Spring Boot) que simula um ATM (caixa rápido) com operações de depósito e saque.
- Adotar arquitetura orientada a eventos (event-driven) com Kafka, separando comando/processamento e consulta (CQRS leve).
- Expor endpoints REST para iniciar operações (deposit/withdraw) e consultar saldo/extrato.
- Persistir projeções de consulta (saldo/extrato) em banco relacional (PostgreSQL) para facilitar demonstração e idempotência.
- Fornecer ambiente local com Docker Compose (Kafka + UI opcional + PostgreSQL).
- Fornecer documentação didática e completa no README, com seções para explicar conceitos (topics, partitions, consumer groups, retries, DLQ, idempotência).
- Fornecer Postman collection para acesso aos endpoints.
- Inicializar o repositório Git para publicação no GitHub.

## Impact
- Affected specs: mensageria (Kafka), design de eventos, CQRS, idempotência, observabilidade, Java 21 (records, async/virtual threads).
- Affected code: novo workspace com múltiplas aplicações Spring Boot (módulos/serviços), arquivos Docker Compose, collection Postman, README.

## ADDED Requirements

### Requirement: Organização do Projeto e Linguagem
O sistema SHALL:
- ser implementado com Java 21 e Spring Boot;
- ter código-fonte, nomes de pacotes, classes, métodos, variáveis e mensagens em logs em inglês;
- conter comentários explicativos em inglês em pontos relevantes (especialmente em fluxos Kafka), priorizando clareza didática;
- incluir README.md completo em inglês explicando arquitetura, execução local, decisões e conceitos de Kafka.

#### Scenario: Estrutura mínima do repositório
- **WHEN** o projeto é criado
- **THEN** existe uma estrutura clara (módulos/apps), configuração de ambiente local (Docker Compose), documentação (README), e collection Postman.

### Requirement: Domínio de Negócio (ATM)
O sistema SHALL modelar:
- Conta do cliente (Account) identificada por `accountId`.
- Transações (Transaction) do tipo depósito e saque, com valor monetário e timestamp.
- Extrato (Statement) como lista ordenada de transações e o saldo atual.

#### Scenario: Depósito (sucesso)
- **WHEN** um cliente solicita um depósito para uma conta existente
- **THEN** um comando de depósito é publicado no Kafka e a transação é registrada, refletindo aumento de saldo e aparecendo no extrato.

#### Scenario: Saque (sucesso)
- **WHEN** um cliente solicita um saque com saldo suficiente
- **THEN** um comando de saque é publicado no Kafka e a transação é registrada, refletindo redução de saldo e aparecendo no extrato.

#### Scenario: Saque (saldo insuficiente)
- **WHEN** um cliente solicita um saque com saldo insuficiente
- **THEN** a operação é rejeitada de forma determinística (regra de negócio) e o sistema publica um evento de falha (ou registra a rejeição), sem alterar o saldo.

### Requirement: Arquitetura por Eventos (Kafka)
O sistema SHALL:
- usar Kafka como backbone de eventos para comandos e eventos de domínio;
- empregar chaves de mensagem (`key = accountId`) para garantir ordenação por conta;
- definir contratos de mensagens com metadados mínimos de rastreio: `eventId`, `correlationId`, `causationId`, `occurredAt`, `schemaVersion`;
- garantir processamento idempotente do lado consumidor para evitar duplicidade em cenários de retry (at-least-once).

#### Scenario: Processamento idempotente
- **WHEN** a mesma mensagem é entregue mais de uma vez ao consumidor
- **THEN** apenas um efeito de negócio é aplicado e o estado final (saldo/extrato) permanece correto.

### Requirement: Separação de Responsabilidades (CQRS leve)
O sistema SHALL separar:
- **Write path**: endpoints REST publicam comandos no Kafka; um processador consome comandos e emite eventos.
- **Read path**: um projetor consome eventos e atualiza uma visão materializada (saldo + extrato) em PostgreSQL; endpoints de consulta leem dessa visão.

#### Scenario: Consulta de saldo e extrato
- **WHEN** um cliente consulta saldo ou extrato
- **THEN** a API retorna dados da visão materializada e não depende do processamento síncrono do comando.

### Requirement: Resiliência e Boas Práticas Kafka
O sistema SHALL:
- configurar retry/backoff para consumidores;
- possuir Dead Letter Topic (DLT) para mensagens que falham após tentativas configuradas;
- registrar logs estruturados (sem dados sensíveis) contendo `correlationId` e `eventId`;
- expor documentação no README sobre consumer groups, reprocessamento, offset e DLT.

#### Scenario: Mensagem inválida / falha não recuperável
- **WHEN** uma mensagem falha repetidamente por erro não recuperável (ex.: payload inválido)
- **THEN** a mensagem é roteada para a DLT com contexto de erro para inspeção.

### Requirement: Uso de Java 21
O sistema SHALL demonstrar (no código e no README):
- uso de `record` para DTOs/contratos e eventos;
- uso de async (ex.: `CompletableFuture` ou publicação assíncrona) e/ou virtual threads para IO-bound (quando aplicável);
- validações e boas práticas de imutabilidade nos contratos.

## MODIFIED Requirements
N/A

## REMOVED Requirements
N/A

