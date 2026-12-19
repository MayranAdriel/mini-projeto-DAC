# Sistema de Cobranças PIX (DAC)

Sistema distribuído de cobranças via **PIX** integrado ao Sandbox do **ASAAS**, composto por três módulos containerizados e orquestrados exclusivamente por **Docker Swarm** (`stack.yml`):

1. **`charge-db`**: Banco de dados PostgreSQL 16 com script de inicialização `schema.sql`.
2. **`charge-proxy`**: Serviço intermediário implantado em Apache Tomcat 10.1 com Spring Framework, responsável por isolar o ASAAS (via **OpenFeign + Apache HttpClient 5**), traduzir regras e eventos do gateway para regras do domínio, expor operações **SOAP (JAX-WS)**, validar webhooks via **Bearer Token** e propagar eventos pelo padrão **Observer**.
3. **`charge-manager`**: Serviço principal implantado em Apache Tomcat 10.1 com Spring Framework, estruturado em **3 camadas (`api`, `business`, `infra`)**, persistência em **JDBC puro** com **controle explícito de transações (`commit` e `rollback`)**, versionamento com **Flyway**, comunicação **SOAP (JAX-WS)** com o Proxy e envio de notificações de mudança de status com **Java Mail**.

---

## Arquitetura e Fluxo entre Módulos

- **Charge Manager -> Charge Proxy**: chamadas **SOAP (JAX-WS)** (`/ws/charges`) para registrar, atualizar e cancelar cobranças PIX, além de inscrever dinamicamente o endpoint Observer do Manager.
- **Charge Proxy -> ASAAS Sandbox**: chamadas HTTP REST via **OpenFeign (HttpClient)** para cadastro de cliente no gateway, emissão de cobrança `PIX`, obtenção de QR Code / Copia e Cola, alteração e cancelamento.
- **ASAAS -> Charge Proxy -> Charge Manager**: o ASAAS notifica `POST /api/webhooks/asaas` protegido por token (`Authorization: Bearer <token>` ou `asaas-access-token`); o Proxy traduz o evento para os status do sistema (`PENDING`, `REGISTERED`, `PAID`, `CANCELED`) e notifica os observadores inscritos (`ChargeHookEventSubject` -> `ChargeHookEventObserver`) via SOAP (`/ws/observer`).
- **Charge Manager -> Cliente**: a cada mudança de status da cobrança, o observador de domínio aciona o **Java Mail** para enviar o e-mail de atualização ao cliente.

---

## Pré-requisitos

- **Docker** (com suporte a Docker Swarm habilitado)
- **JDK 21** e **Apache Maven 3.9+** (opcional, apenas para execução/testes locais fora do Docker)

---

## Variáveis de Ambiente

Antes de implantar a stack no Docker Swarm, configure as variáveis no terminal (em Bash, utilize aspas simples na chave do ASAAS caso ela inicie com `$`):

### Linux / macOS (Bash)
```bash
export ASAAS_API_KEY='SUA_CHAVE_SANDBOX_ASAAS'
export WEBHOOK_AUTH_TOKEN='dac-pix-webhook-token'
export SMTP_HOST='smtp.gmail.com'
export SMTP_PORT='587'
export SMTP_USERNAME='seu-email@gmail.com'
export SMTP_PASSWORD='sua-senha-de-aplicativo'
export MAIL_FROM='seu-email@gmail.com'
```

### Windows (PowerShell)
```powershell
$env:ASAAS_API_KEY = 'SUA_CHAVE_SANDBOX_ASAAS'
$env:WEBHOOK_AUTH_TOKEN = 'dac-pix-webhook-token'
$env:SMTP_HOST = 'smtp.gmail.com'
$env:SMTP_PORT = '587'
$env:SMTP_USERNAME = 'seu-email@gmail.com'
$env:SMTP_PASSWORD = 'sua-senha-de-aplicativo'
$env:MAIL_FROM = 'seu-email@gmail.com'
```

---

## Como Subir o Ambiente (Docker Swarm)

1. Inicialize o Docker Swarm (caso ainda não esteja ativo):
```bash
docker swarm init
```

2. Construa as **3 imagens Docker** (`charge-db`, `charge-proxy` e `charge-manager`):
```bash
docker build -t charge-db:latest ./charge-db
docker build -t charge-proxy:latest ./charge-proxy
docker build -t charge-manager:latest ./charge-manager
```

3. Implante a stack no Docker Swarm usando o arquivo `stack.yml`:
```bash
docker stack deploy -c stack.yml cobranca
```

4. Verifique o status dos serviços:
```bash
docker stack services cobranca
```

- **Charge Manager**: `http://localhost:8080` (WSDL Observer: `http://localhost:8080/ws/observer?wsdl`)
- **Charge Proxy**: `http://localhost:8081` (WSDL Proxy: `http://localhost:8081/ws/charges?wsdl`)

Para remover a stack ao finalizar os testes:
```bash
docker stack rm cobranca
```

---

## Roteiro de Testes por Iteração

### Iteração 1 (I1) — Infraestrutura, 3 Camadas, Proxy e Banco PostgreSQL

1. Verificar saúde do `charge-proxy` e observadores registrados:
```bash
curl -i http://localhost:8081/api/health
curl -i http://localhost:8081/api/observers
```

2. Testar a rota de diagnóstico do `charge-manager` atravessando `api -> business -> infra -> PostgreSQL` e validando conectividade SOAP com o `charge-proxy`:
```bash
curl -i http://localhost:8080/api/status
```

3. Cadastrar e listar cliente persistindo no PostgreSQL via JDBC com transação explícita (`f1`, `m1`, `m2`, `m3`, `m7`):
```bash
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Maria Oliveira",
    "email": "maria@exemplo.com",
    "cpf": "00000000191"
  }'

curl -i http://localhost:8080/api/customers
```

---

### Iteração 2 (I2) — Criação de Cobrança PIX no ASAAS e Webhook com Token

1. Criar cobrança PIX integrada ao Sandbox do ASAAS (`f2`, `f3`, `m4`) — substitua `<CUSTOMER_ID>` pelo `id` retornado no cadastro do cliente:
```bash
curl -i -X POST http://localhost:8080/api/charges \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "<CUSTOMER_ID>",
    "amount": 99.90,
    "dueDate": "2027-02-28",
    "description": "Mensalidade PIX DAC",
    "registerInGateway": true
  }'
```
O retorno trará `status: "REGISTERED"`, `gatewayChargeId` (`pay_...`), `pixCopyPaste`, `pixQrCodeBase64` e `invoiceUrl`.

2. Validar bloqueio do Webhook com token inválido (`401 Unauthorized` — `m6`):
```bash
curl -i -X POST http://localhost:8081/api/webhooks/asaas \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer token-invalido" \
  -d '{
    "id": "evt_teste_01",
    "event": "PAYMENT_RECEIVED",
    "payment": {
      "id": "<GATEWAY_CHARGE_ID>",
      "billingType": "PIX",
      "status": "RECEIVED"
    }
  }'
```

3. Disparar Webhook autenticado com `Authorization: Bearer` propagando o evento ao Manager via padrão **Observer** (`m6`, `m8`):
```bash
curl -i -X POST http://localhost:8081/api/webhooks/asaas \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer dac-pix-webhook-token" \
  -d '{
    "id": "evt_teste_02",
    "event": "PAYMENT_RECEIVED",
    "payment": {
      "id": "<GATEWAY_CHARGE_ID>",
      "billingType": "PIX",
      "status": "RECEIVED"
    }
  }'
```
*(No painel do ASAAS Sandbox, aponte a URL do webhook para o endpoint público que encaminhe a `POST /api/webhooks/asaas` configurando o mesmo valor de `WEBHOOK_AUTH_TOKEN` no campo token de autenticação).*

---

### Iteração 3 (I3) — Regras de Negócio, Alteração, Cancelamento, Status e E-mail

1. Cadastrar cobrança inicialmente como `PENDING` (`registerInGateway: false`) e depois gerar o PIX sob demanda (`f2`, `f3`, `f4`, `f5`):
```bash
curl -i -X POST http://localhost:8080/api/charges \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "<CUSTOMER_ID>",
    "amount": 150.00,
    "dueDate": "2027-03-15",
    "description": "Servico Consultoria",
    "registerInGateway": false
  }'

curl -i -X POST http://localhost:8080/api/charges/<CHARGE_ID>/pix
```

2. Alterar valor, vencimento ou descrição de cobrança ativa (sincronizando com o ASAAS via SOAP -> Proxy -> OpenFeign):
```bash
curl -i -X PUT http://localhost:8080/api/charges/<CHARGE_ID> \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 175.00,
    "dueDate": "2027-03-20",
    "description": "Servico Consultoria Atualizado"
  }'
```

3. Atualizar status explicitamente (`PENDING`, `REGISTERED`, `PAID`, `CANCELED` — `f4`, `f5`):
```bash
curl -i -X PATCH http://localhost:8080/api/charges/<CHARGE_ID>/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "PAID"
  }'
```

4. Cancelar cobrança avulsa (remove no ASAAS via Proxy, atualiza para `CANCELED` no PostgreSQL e notifica o cliente por e-mail via Java Mail — `m5`, `f4`, `f5`):
```bash
curl -i -X DELETE http://localhost:8080/api/charges/<OUTRO_CHARGE_ID>
```

5. Consultar cobranças cadastradas (com filtro opcional por `customerId` e `status`):
```bash
curl -i "http://localhost:8080/api/charges?status=PAID"
```

---

## Execução dos Testes Automatizados Localmente

```bash
mvn clean test
```
