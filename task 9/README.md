# Microservices practical

Java 17+ multi-project Gradle application with RabbitMQ, PostgreSQL, Prometheus,
and Grafana. The services are `micro-sender`, `micro-recipient`,
`micro-collector`, and `micro-visualizer`.

## Local run

Requirements: Docker with Compose. Start all services from this directory:

```powershell
docker compose up --build
```

Services:

| Service | URL |
| --- | --- |
| Sender API | `http://localhost:8081/notification` |
| Recipient API | `http://localhost:8082/message` |
| Collector | `http://localhost:8083/actuator/health` |
| Visualizer API | `http://localhost:8084/saved-messages` |
| RabbitMQ management | `http://localhost:15672` (`micro` / `local-only-change-me`) |
| Prometheus | `http://localhost:9090` |
| Grafana | `http://localhost:3000` (`admin` / `local-only-change-me`) |

Post one notification:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/notification `
  -ContentType 'application/json' `
  -Body '{"user":"Ada Lovelace","message":"Hello from the sender"}'
```

The recipient polls RabbitMQ every 2 seconds and persists received messages in
the shared PostgreSQL inbox. `GET /message` claims and returns one message
(HTTP 204 if empty); the collector polls it every 10 seconds and saves returned
messages. The visualizer returns saved messages from PostgreSQL.

The database schema is initialized by `docker/postgres/init/01-schema.sql`.
Compose credentials are local development defaults; set `POSTGRES_PASSWORD`,
`RABBITMQ_PASSWORD`, and `GRAFANA_PASSWORD` before exposing services beyond a
trusted local machine.

## Tests and build

The Gradle wrapper targets Gradle 9.8.1 and compiles to Java 17 bytecode:

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

The Dockerfile builds each module image using the same Gradle version.

## Kubernetes

Use a cluster with a default StorageClass for the PostgreSQL PVC. The manifests
use local-only Secret values that must be replaced for non-local deployments.

Build and load the four images into your local cluster (for example, replace
`kind` commands with `minikube image load` when using Minikube):

```powershell
docker build --build-arg APP_MODULE=micro-sender -t micro-sender:1.0.0 .
docker build --build-arg APP_MODULE=micro-recipient -t micro-recipient:1.0.0 .
docker build --build-arg APP_MODULE=micro-collector -t micro-collector:1.0.0 .
docker build --build-arg APP_MODULE=micro-visualizer -t micro-visualizer:1.0.0 .
minikube image load micro-sender:1.0.0
minikube image load micro-recipient:1.0.0
minikube image load micro-collector:1.0.0
minikube image load micro-visualizer:1.0.0
kubectl apply -f k8s/postgres-schema.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/monitoring.yaml
kubectl -n microservices rollout status statefulset/postgres
kubectl -n microservices get pods
```

`postgres-schema.yaml` creates the namespace and database initialization SQL.
`deployment.yaml` creates a local development Secret, RabbitMQ, PostgreSQL, all
four application Deployments and Services.
`monitoring.yaml` configures Prometheus pod discovery and Grafana provisioning.
Every application pod is annotated for `/actuator/prometheus`, so Prometheus
scrapes each collector replica separately. Access Grafana via
`http://<node-address>:30300` and the visualizer via
`http://<node-address>:30084`; the sender is available at port `30081`.
With Minikube's Docker driver on Windows, use port forwarding when the node IP
isn't reachable from the host:

```powershell
kubectl -n microservices port-forward svc/grafana 3000:3000
kubectl -n microservices port-forward svc/micro-sender 8081:8080
kubectl -n microservices port-forward svc/micro-visualizer 8084:8080
```

### Blue/green rollouts

For the collector-only rollout, build/load the new image tag from the intended
release source and stage both colors beside the current Deployment:

```powershell
docker build --build-arg APP_MODULE=micro-collector -t micro-collector:1.1.0 .
minikube image load micro-collector:1.1.0
kubectl apply -f k8s/blue-green/collector.yaml
kubectl -n microservices rollout status deployment/micro-collector-blue
kubectl -n microservices rollout status deployment/micro-collector-green
kubectl apply -f k8s/blue-green/collector-active-green.yaml
kubectl -n microservices delete deployment micro-collector
```

For the later recipient-and-collector rollout, build/load the corresponding
`micro-recipient:1.1.0` and `micro-collector:1.2.0` release images (the blue
collector stays on the already-loaded `1.0.0` tag). Replace the base Deployments
by staging both colors alongside them, then switch both Services together:

```powershell
docker build --build-arg APP_MODULE=micro-recipient -t micro-recipient:1.1.0 .
docker build --build-arg APP_MODULE=micro-collector -t micro-collector:1.2.0 .
minikube image load micro-recipient:1.1.0
minikube image load micro-collector:1.2.0
kubectl apply -f k8s/blue-green/recipient-and-collector.yaml
kubectl -n microservices rollout status deployment/micro-recipient-blue
kubectl -n microservices rollout status deployment/micro-collector-blue
kubectl -n microservices rollout status deployment/micro-recipient-green
kubectl -n microservices rollout status deployment/micro-collector-green
kubectl apply -f k8s/blue-green/active-green.yaml
kubectl -n microservices delete deployment micro-recipient micro-collector
```

For collector-only rollback, apply `k8s/blue-green/collector-active-blue.yaml`;
for the paired rollout, apply `k8s/blue-green/active-blue.yaml`. Blue and green
pods remain independently visible in Prometheus; the dashboard labels collector
series by pod. Keep the prior Deployment set until the green rollout is verified.

## Runtime verification

The Compose stack and Minikube deployment were exercised locally. The smoke test
posted a notification to the sender and confirmed it was persisted and returned
by the visualizer. Prometheus discovered the application pods, including the
collector replicas; both collector-only and paired recipient/collector
blue/green rollouts reached Ready, with traffic switched to green. The Grafana
dashboard displayed per-pod collector metrics and service availability.

The local blue/green demonstration used separate version tags pointing to the
same built application content. Build the tags from distinct release sources
when demonstrating a functional version change.

Runtime dashboard evidence: [Kubernetes Grafana dashboard](./screenshots/kubernetes-grafana.png).
