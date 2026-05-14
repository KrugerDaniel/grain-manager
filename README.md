# Grain Manager

Sistema de gestão e pesagem de grãos desenvolvido para digitalizar o processo de recepção de cargas em filiais com balanças automatizadas via ESP32.

---

## O que é isso?

A ideia central é simples: caminhões carregados de grãos chegam numa filial, passam por uma balança e o sistema precisa registrar o peso, calcular o custo da carga e atualizar o estoque — tudo de forma automática e confiável.

O desafio está nos detalhes. As balanças físicas oscilam constantemente (o ESP32 envia uma leitura a cada 100ms enquanto o caminhão está em cima), os dispositivos não esperam resposta do servidor (*fire-and-forget*), múltiplas balanças podem operar ao mesmo tempo e o preço de venda dos grãos muda conforme o estoque disponível. Este projeto resolve tudo isso.

---

## Stack

| Camada | Tecnologia |
|--------|-----------|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.5 |
| Banco de dados | PostgreSQL 16 |
| Cache / Buffer | Redis 7 |
| ORM / Migrations | Spring Data JPA + Flyway |
| Autenticação | Spring Security + JWT (JJWT 0.12) |
| Servidor web | Embedded Tomcat |
| Load Balancer | Nginx |
| Containers | Docker + Docker Compose |

---

## Como rodar

```bash
# Uma instância (padrão)
docker compose up --build

# Múltiplas instâncias com load balancer
docker compose up --build --scale app=3
```

A aplicação fica disponível em `http://localhost` (porta 80, via Nginx).

> PostgreSQL na porta `5432` e Redis na porta `6379` também ficam expostos para facilitar inspeção local.

---

## Autenticação

O sistema tem dois perfis de acesso, com fluxos bem distintos:

**ADMIN** — usuários cadastrados diretamente no banco. Fazem login via `POST /auth/admin` com usuário e senha, recebem um JWT e usam ele no cabeçalho `Authorization: Bearer <token>` para acessar todos os endpoints de cadastro, pesagem e relatórios.

**SCALE** — cada balança tem uma API key gerada no momento do cadastro e exibida **uma única vez** para o administrador. O ESP32 usa essa chave para autenticar via `POST /auth/scale` e recebe um JWT próprio. A partir daí, todas as leituras de peso usam esse token.

Em ambos os casos, o JWT gerado é **armazenado no Redis** com TTL configurável. O filtro de autenticação faz dois passos:

1. Valida a assinatura do JWT (sem I/O — só criptografia local)
2. Confirma que o token ainda existe no Redis (permite revogação instantânea)

Isso significa que revogar o acesso de uma balança é imediato: basta remover a chave do Redis. Na próxima requisição, o ESP32 recebe `401` e precisa se re-autenticar.

O BCrypt só roda uma vez — no login. Todo o fluxo de leituras de alta frequência (100ms) toca apenas o Redis, sem custo de CPU adicional.

---

## Estabilização da Balança

Este é o coração do sistema. As balanças físicas oscilam, então não dá pra simplesmente pegar a primeira leitura e salvar. A solução foi implementar um algoritmo de **janela deslizante com Coeficiente de Variação (CV)**.

Funciona assim: cada leitura recebida é empurrada para um buffer no Redis, indexado por `(balança, placa)`. A cada nova leitura, o sistema pega as últimas **N leituras** (padrão: 20) e calcula:

```
média (μ)         = soma dos pesos / N
desvio padrão (σ) = raiz(soma((peso - μ)²) / N)
CV                = (σ / μ) × 100
```

Se o `CV ≤ 0.5%`, o peso está estável e o sistema dispara o evento de pesagem finalizada. Se não, aguarda a próxima leitura e tenta novamente.

Na prática: um caminhão de 30.000 kg com leituras variando entre 29.990 e 30.010 kg tem CV ≈ 0.02%, muito abaixo do limiar. Já leituras oscilando entre 28.000 e 32.000 kg têm CV ≈ 6.7% — o sistema aguarda estabilizar.

Os parâmetros são configuráveis via `application.properties`:
```properties
weighing.stabilization.window-size=20
weighing.stabilization.std-dev-threshold-pct=0.5
```

---

## Processamento Assíncrono

O endpoint `POST /weighings/readings` precisa responder em menos de 50ms, sem importar o que acontece por baixo. Para isso, o fluxo foi dividido em dois pools de threads independentes:

**INTAKE_EXECUTOR** — recebe a leitura, empurra no Redis e dispara a avaliação de estabilização de forma assíncrona. Tudo isso depois que o `202 Accepted` já foi devolvido ao ESP32.

**SESSION_EXECUTOR** — quando o `StabilizationService` detecta que o peso estabilizou, publica um evento interno (`WeighingStabilizedEvent`). Um listener nesse pool separado cria a sessão de pesagem no banco, atualiza o estoque do grão e encerra a transação de transporte.

O resultado: o ESP32 nunca fica esperando. A resposta HTTP é imediata e o trabalho pesado acontece em paralelo, no tempo certo.

---

## Idempotência

Como o ESP32 opera em *fire-and-forget* e pode reenviar leituras, existe o risco de salvar a mesma pesagem duas vezes. A proteção tem duas camadas:

1. Quando a estabilização é detectada, o buffer Redis daquela balança+placa é **limpo imediatamente** antes de publicar o evento. Novas leituras começam um ciclo do zero.

2. Cada sessão de pesagem tem um `idempotency_key` com constraint `UNIQUE` no banco:
```
idempotency_key = scaleId + ":" + licensePlate + ":" + epoch_segundos
```

Se por algum motivo o mesmo evento for processado duas vezes (reinício de serviço, retry de thread), a segunda tentativa encontra a chave duplicada e descarta silenciosamente. O banco garante atomicidade — não existe condição de corrida aqui.

---

## Precificação Dinâmica

O preço de venda de cada grão não é fixo — ele varia conforme o estoque disponível. A lógica é: quanto mais escasso o grão, maior a margem aplicada.

```
margem (%) = maxMargem - (maxMargem - minMargem) × (estoque_atual / estoque_máximo)
```

Com os valores padrão (mín 5%, máx 20%):
- Estoque zerado → margem de 20%
- Estoque no máximo histórico → margem de 5%

Isso é calculado no momento exato da pesagem e salvo como snapshot na sessão. Alterações futuras de preço não afetam pesagens já registradas — importante para auditoria histórica.

---

## Arquitetura: Monólito Modular

O projeto foi construído como um **monólito modular** — uma única aplicação Spring Boot, mas com pacotes organizados como se fossem microsserviços independentes: `auth`, `registry`, `weighing`, `pricing`, `report`.

A escolha foi pragmática: o prazo não permitia o overhead de infraestrutura distribuída. Mas o código já respeita as fronteiras corretas: módulos só se comunicam por interfaces de serviço ou eventos internos, nunca acessando repositórios alheios diretamente.

Numa evolução natural, faria sentido separar pelo menos:

- **Auth Service** — autenticação e gestão de tokens é um domínio completamente independente. Poderia ser um serviço dedicado consumido por todos os outros, com seu próprio banco e Redis.
- **Weighing Service** — a ingestão de leituras e a estabilização têm requisitos de throughput muito diferentes do resto do sistema. Isolar esse fluxo permitiria escalar só esse pedaço conforme a quantidade de balanças cresce.
- **Report Service** — relatórios são leitura pura, sem nenhum efeito colateral. Um serviço separado poderia ter sua própria réplica de leitura do banco, sem competir com as escritas de pesagem.

A extração é possível porque as interfaces já existem. É uma questão de infraestrutura, não de refatoração de lógica.

---

## Load Balancer

O Nginx atua como ponto de entrada único na porta `80`, distribuindo as requisições entre as instâncias da aplicação em round-robin.

Para escalar horizontalmente:
```bash
docker compose up --scale app=3
```

O Nginx resolve o hostname `app` para todas as instâncias via DNS interno do Docker. Como a aplicação é completamente **stateless** (JWT validado em Redis compartilhado + sem estado em memória local), qualquer instância pode atender qualquer requisição sem problemas.

---

## Relatórios

Todos os relatórios são acessíveis via `GET /reports/*` com autenticação ADMIN.

| Endpoint | O que mostra |
|----------|-------------|
| `/reports/profit-by-period` | Receita, custo e lucro agregados por dia, semana ou mês. Aceita filtro por filial. Visão financeira consolidada do período. |
| `/reports/profit-by-branch` | Comparativo de performance entre filiais — quem gerou mais lucro, quantas pesagens, peso total transportado. |
| `/reports/profit-by-grain` | Rentabilidade por tipo de grão — identifica quais grãos geram mais margem e qual o estoque atual de cada um. |
| `/reports/truck-ranking` | Ranking dos caminhões por volume transportado (toneladas). Útil para análise de produtividade da frota. |
| `/reports/scale-audit` | Histórico completo de pesagens por balança num período. Serve para manutenção e auditoria de equipamentos. |
| `/reports/stock-evolution` | Evolução diária do estoque de um grão específico — quanto entrou por dia e o acumulado ao longo do tempo. |
| `/reports/alerts` | Pesagens sem transação ativa (caminhão não identificado) e pesos anômalos acima de 100.000 kg. |
| `/reports/realized-margin` | Margem média realizada no período, com breakdown por tipo de grão. Valida se a precificação dinâmica está funcionando como esperado. |

---

## Variáveis de Ambiente

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `DB_URL` | `jdbc:postgresql://postgres:5432/grainmanager` | URL do PostgreSQL |
| `DB_USERNAME` | `grainmanager` | Usuário do banco |
| `DB_PASSWORD` | `grainmanager` | Senha do banco |
| `REDIS_HOST` | `redis` | Host do Redis |
| `REDIS_PORT` | `6379` | Porta do Redis |
| `JWT_SECRET` | *(base64)* | Chave HMAC-SHA256 — mínimo 32 caracteres |
| `JWT_EXPIRATION_SECONDS` | `86400` | TTL do token (padrão: 24h) |

