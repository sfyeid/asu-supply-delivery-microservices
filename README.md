# Практическая работа №8 — микросервисная АС поставщиков и доставки

Учебный проект продолжает предметную область предыдущих практических работ. В системе три независимых бизнес-сервиса с раздельными PostgreSQL БД, API Gateway, OAuth2 Resource Server (Keycloak), Spring Cloud Config с локальным Git-репозиторием, Eureka Service Discovery, FeignClient, Resilience4j, Kafka и реактивный Delivery Service на Spring WebFlux.

> Основной сценарий запуска и проверки выполняется через Docker Compose. Дополнительно проект успешно развёрнут и проверен в локальном Minikube: все 11 Pod перешли в состояние `1/1 Running`, а сквозной сценарий создания заказа, обработки события `OrderCreated` через Kafka и прохождения доставки до статуса `DELIVERED` завершился успешно. Развёртывание в Yandex Cloud/VK Cloud не выполнялось.

## Архитектура

```mermaid
flowchart TD
  C[Client / curl] -->|OAuth2 Bearer JWT| G[API Gateway :18080]
  G -->|lb://supplier-service| S[Supplier Service :8083]
  G -->|lb://order-service| O[Order Service :8082]
  G -->|lb://delivery-service| D[Delivery Service WebFlux :8084]
  O -->|Feign + timeout + Retry + Circuit Breaker| S
  O -->|OrderCreated event| K[(Kafka)]
  K -->|at-least-once consumer + idempotency| D
  S --> SDB[(supplier_db)]
  O --> ODB[(order_db)]
  D --> DDB[(delivery_db / R2DBC)]
  CS[Config Server :8888 / Git] -. config .-> G
  CS -. config .-> S
  CS -. config .-> O
  CS -. config .-> D
  E[Eureka :8761] -. discovery .-> G
  E -. discovery .-> S
  E -. discovery .-> O
  E -. discovery .-> D
  KC[Keycloak :18090 / OAuth2] -. JWK .-> G
```

### Bounded contexts and ownership

- **Supplier Service** — каталог поставщиков и товаров, остатки и цена. Единственный владелец `supplier_db`.
- **Order Service** — создание и чтение заказов, синхронная проверка остатка через FeignClient, публикация `OrderCreated`. Единственный владелец `order_db`.
- **Delivery Service** — асинхронное создание доставки из Kafka-события, статусы и SSE. Реактивный HTTP API и R2DBC; единственный владелец `delivery_db`.
- **API Gateway** — единая внешняя точка входа; все бизнес-маршруты требуют OAuth2 JWT.
- **Config Server** получает конфигурацию из локального Git-репозитория `/config-repo`; Git-репозиторий инициализируется при сборке его образа.
- **Eureka** предоставляет Service Discovery; маршруты Gateway и Feign используют имена сервисов, а не адреса контейнеров.
- **Kafka** доставляет `OrderCreated` асинхронно. В событии только eventId, orderId, customer, product, address, total, timestamp и requestId.

## Требования и где они реализованы

| Требование | Реализация |
|---|---|
| OAuth2 | Keycloak realm `delivery`, confidential client `delivery-gateway`; Gateway проверяет JWT по JWK |
| Spring Cloud Config + Git | `config-server`, `config-repo/`; Dockerfile создаёт Git commit локально |
| API Gateway | `api-gateway`, маршруты `/api/suppliers/**`, `/api/orders/**`, `/api/deliveries/**` |
| Service Discovery | Eureka Server (`discovery-server`) |
| Load balancing | Gateway `lb://...` и Spring Cloud LoadBalancer для Feign discovery |
| 3 бизнес-сервиса | Supplier, Order, Delivery |
| FeignClient | Order Service вызывает внутренний endpoint Supplier Service |
| Изоляция данных | 3 отдельных PostgreSQL и 3 тома |
| Асинхронные события | Kafka topic `order-created` |
| Идемпотентность | уникальные ограничения `event_id` и `order_id` в `deliveries`; повтор события не создаёт вторую доставку |
| Fault tolerance | Feign connect/read timeout, Resilience4j Retry + CircuitBreaker, fallback HTTP 503 |
| Контейнеризация | единый `compose.yaml`, все сервисы и инфраструктура стартуют Compose |
| Health checks | Actuator для приложений, pg_isready для БД, healthcheck для Kafka/Keycloak |
| Correlation ID | `X-Request-ID`: Gateway → Servlet filters → Feign interceptor → Kafka header → consumer logs |
| Реактивность | Delivery Service использует WebFlux, Mono, Flux, SSE |

## Требования к среде

- Docker Desktop с Docker Compose V2.
- Для Docker Desktop выделите примерно 6–8 ГБ RAM (Kafka + Keycloak + 6 Spring приложений + PostgreSQL); в Compose заданы memory limits, но первые Maven-сборки также требуют запаса памяти.
- Свободные порты: `18080`, `18090`, `18761`, `18888`, `19092`.
- Интернет при первом `docker compose up --build` для загрузки базовых образов и Maven dependencies.

Java и Maven на Mac не обязательны: образы собираются многостадийно внутри Docker с JDK 21 и Maven 3.9.9.

## Запуск всей системы

Из корневой папки проекта:

```bash
docker compose up --build -d
```

Проверить контейнеры и здоровье:

```bash
docker compose ps
```

Дождитесь `healthy` у баз данных, Kafka, Config Server, Discovery Server, Keycloak и бизнес-сервисов. Первичная сборка может занять несколько минут.

Полезные журналы:

```bash
docker compose logs -f api-gateway order-service supplier-service delivery-service
```

Остановка:

```bash
docker compose down
```

Полная очистка локальных данных (удалит три БД):

```bash
docker compose down -v
```

## OAuth2: получить access token

Для локальной учебной демонстрации realm импортирует confidential client:

- realm: `delivery`
- client: `delivery-gateway`
- client secret: `delivery-secret`
- Keycloak admin: `admin` / `admin-dev-password` (только локальная среда)

Получить токен:

```bash
TOKEN=$(bash scripts/get-token.sh)
echo "$TOKEN" | cut -c1-40
```

Gateway защищает бизнес-маршруты. Без `Authorization: Bearer ...` ожидается `401 Unauthorized`.

## Сквозной сценарий

1. Получить JWT как показано выше.
2. Посмотреть товары (проверить сидированные товары; первый товар получает id `1` в пустой БД):

```bash
curl -i http://localhost:18080/api/suppliers/products   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: demo-prak8-001'
```

3. Создать заказ. Order Service синхронно вызывает Supplier Service по FeignClient, проверяет остаток и сохраняет заказ в `order_db`:

```bash
curl -i -X POST http://localhost:18080/api/orders   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: demo-prak8-001'   -H 'Content-Type: application/json'   -d '{"supplierProductId":1,"quantity":1,"customerName":"Иван Петров","deliveryAddress":"Москва, ул. Тверская, 10"}'
```

4. Order Service публикует событие `OrderCreated` в Kafka. Delivery Service асинхронно принимает событие, записывает доставку в `delivery_db`, логирует eventId и requestId. Подождите 2–4 секунды.
5. Проверить доставку:

```bash
curl -i http://localhost:18080/api/deliveries   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: demo-prak8-001'
```

6. Обновить статусы доставки. Возьмите ID из списка:

```bash
curl -i -X PUT http://localhost:18080/api/deliveries/1/status   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: demo-prak8-001'   -H 'Content-Type: application/json' -d '{"status":"CONFIRMED"}'

curl -i -X PUT http://localhost:18080/api/deliveries/1/status   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: demo-prak8-001'   -H 'Content-Type: application/json' -d '{"status":"IN_TRANSIT"}'

curl -i -X PUT http://localhost:18080/api/deliveries/1/status   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: demo-prak8-001'   -H 'Content-Type: application/json' -d '{"status":"DELIVERED"}'
```

Допустимые переходы: `CREATED → CONFIRMED → IN_TRANSIT → DELIVERED`; до отправки возможна отмена `CANCELLED`.

Всё это можно запустить также одной демонстрационной командой (получение токена, каталог, создание заказа, ожидание Kafka и просмотр доставок):

```bash
bash scripts/demo-e2e.sh
```

## Реактивный сценарий SSE

В одном терминале подпишитесь на события доставки (ID подставить из списка):

```bash
curl -N http://localhost:18080/api/deliveries/1/events   -H "Authorization: Bearer $TOKEN" -H 'Accept: text/event-stream'   -H 'X-Request-ID: demo-sse-001'
```

В другом терминале выполняйте смену статусов командами выше. Клиент получает `SNAPSHOT` и последующие `STATUS_CHANGED` события через Flux. Это WebFlux endpoint Delivery Service.

## Kafka: проверка обмена сообщениями

Публикация подтверждается логом Order Service `Published OrderCreated ...`, получение — логом Delivery Service `[KAFKA] received ...` и `delivery persisted ...`. Посмотреть topic:

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh   --bootstrap-server kafka:9092 --topic order-created --from-beginning --max-messages 3
```

Повторная доставка одного eventId или orderId не создаёт вторую доставку: `event_id` и `order_id` защищены уникальными ограничениями, а consumer сначала проверяет уже обработанное событие.

## Проверка отказоустойчивости

1. Убедитесь, что все сервисы `healthy` и получите `$TOKEN`.
2. Остановите Supplier Service:

```bash
docker compose stop supplier-service
```

3. Создайте заказ повторно:

```bash
curl -i -X POST http://localhost:18080/api/orders   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: failure-prak8-001'   -H 'Content-Type: application/json'   -d '{"supplierProductId":1,"quantity":1,"customerName":"Failure Test","deliveryAddress":"Test address"}'
```

Ожидается ограниченный по времени HTTP `503 Service Unavailable` (Feign timeout + Retry + CircuitBreaker fallback), без бесконечного ожидания.
4. Восстановите Supplier Service:

```bash
docker compose start supplier-service
```

5. Дождитесь `healthy`, затем повторите создание заказа — оно снова должно пройти.

Скрипт для демонстрации:

```bash
bash scripts/failure-demo.sh
```

## Корреляция X-Request-ID

Передайте один и тот же идентификатор при запросе:

```bash
curl -i http://localhost:18080/api/suppliers/products   -H "Authorization: Bearer $TOKEN" -H 'X-Request-ID: trace-prak8-777'
```

Затем просмотрите логи:

```bash
docker compose logs --since=2m api-gateway supplier-service order-service delivery-service | grep 'trace-prak8-777'
```

Request ID прокидывается Gateway в downstream request, Order Service — в Feign вызов Supplier, затем в Kafka headers и consumer logs.

## Service Discovery и балансировка

Eureka Dashboard: `http://localhost:18761/`. Там должны появиться `SUPPLIER-SERVICE`, `ORDER-SERVICE`, `DELIVERY-SERVICE`, `API-GATEWAY`. Gateway routes используют `lb://...`; FeignClient использует Eureka name `supplier-service`, а Spring Cloud LoadBalancer разрешает доступные экземпляры.

Для демонстрации нескольких экземпляров Supplier Service выполните:

```bash
docker compose up -d --scale supplier-service=3
for i in {1..9}; do
  curl -sS http://localhost:18080/api/suppliers/instance -H "Authorization: Bearer $TOKEN"
  echo
done
```

В ответах будут видны разные `instanceId`. Все три экземпляра используют только собственную БД `supplier_db`; другие сервисы к ней не подключаются.

Config Server с Git-backed repository доступен для проверки по адресу `http://localhost:18888/order-service/default` (это инфраструктурный endpoint; бизнес API по-прежнему идёт через Gateway).

## Unit tests

Тесты в каждом бизнес-сервисе проверяют ключевые правила/формирование событий. Запуск локально (требуется Maven 3.9+ и JDK 21):

```bash
mvn clean test
```

Docker build нацелен на запуск без установленного Maven на Mac. Для полноценной CI-сборки рекомендуется прогнать эту команду локально или в CI перед сдачей.

## Важные ограничения и дальнейшее развёртывание

- Основной сценарий запуска — Docker Compose; для локального Kubernetes предусмотрено развёртывание в Minikube.
- Приложен манифест `k8s/full-stack.yaml`, включающий три БД, Kafka, Keycloak, Config Server, Eureka, API Gateway и три бизнес-сервиса. Инструкции по сборке образов и применению манифеста находятся в `k8s/README.md`.
- Minikube-развёртывание фактически проверено: все 11 Pod были в состоянии `1/1 Running`. Сквозной тест подтвердил получение OAuth2-токена, создание заказа, публикацию и обработку события `OrderCreated`, создание доставки и последовательное изменение её статуса до `DELIVERED`.
- Развёртывание в Yandex Cloud/VK Cloud не выполнялось.
- Пароли и client secret в realm/compose — демонстрационные, не для production.
