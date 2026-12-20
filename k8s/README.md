# Развёртывание в локальном Minikube

Проверенная среда:
- Minikube v1.34.0
- kubectl v1.32.0
- Docker driver
- 4 CPU
- 6144 MB RAM

## 1. Запуск Minikube

minikube start --driver=docker --cpus=4 --memory=6144

## 2. Сборка образов из корня проекта

docker build -f config-server/Dockerfile -t asu-config-server:1.0 .

for module in discovery-server supplier-service order-service delivery-service api-gateway; do
  docker build -f Dockerfile.service --build-arg MODULE="$module" -t "asu-$module:1.0" .
done

## 3. Загрузка образов в Minikube

for image in asu-config-server:1.0 asu-discovery-server:1.0 asu-supplier-service:1.0 asu-order-service:1.0 asu-delivery-service:1.0 asu-api-gateway:1.0; do
  minikube image load "$image"
done

## 4. Развёртывание

kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/full-stack.yaml

kubectl wait --for=condition=Ready pod --all -n asu-delivery --timeout=600s

kubectl get pods -n asu-delivery -o wide

Ожидаемый результат: 11 Pod в состоянии 1/1 Running.

## 5. Доступ к Gateway и Keycloak

В отдельных терминалах:

kubectl port-forward -n asu-delivery svc/api-gateway 28080:8080

kubectl port-forward -n asu-delivery svc/keycloak 28090:8080

Gateway: http://127.0.0.1:28080

Keycloak: http://127.0.0.1:28090/realms/delivery

## 6. Kafka KRaft в одновузловом Minikube

Kafka использует порт брокера 9092 и порт контроллера 9093.
Service открывает оба порта и использует publishNotReadyAddresses: true,
чтобы Kafka могла подключиться к собственному контроллеру до прохождения
readiness probe.

Deployment использует стратегию Recreate, чтобы два экземпляра
одновузлового KRaft-кластера не запускались одновременно.
