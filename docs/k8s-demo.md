# Running PortCheck on minikube

This walks through deploying the full stack (Postgres, backend, frontend)
to a local minikube cluster using the manifests in `k8s/`.

## Prerequisites

```bash
brew install minikube
```

(`kubectl` and Docker are assumed already installed — Docker Desktop or
equivalent, since we build the images locally.)

## 1. Start the cluster and enable Ingress

```bash
minikube start
minikube addons enable ingress
```

Wait for the ingress controller to come up:

```bash
kubectl wait --namespace ingress-nginx \
  --for=condition=ready pod \
  --selector=app.kubernetes.io/component=controller \
  --timeout=120s
```

## 2. Build the images and load them into minikube

minikube runs its own Docker daemon, separate from the host's, so images
built normally aren't visible to it — `minikube image load` copies them in
without needing a registry.

```bash
docker build -t portcheck-backend:latest ./backend
docker build -t portcheck-frontend:latest ./frontend

minikube image load portcheck-backend:latest
minikube image load portcheck-frontend:latest
```

## 3. Apply the manifests

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/postgres-deployment.yaml
kubectl apply -f k8s/backend-deployment.yaml
kubectl apply -f k8s/frontend-deployment.yaml
kubectl apply -f k8s/ingress.yaml
```

## 4. Wait for everything to come up

```bash
kubectl get pods -n portcheck -w
```

The backend pod may restart once or twice while it waits for Postgres to
become reachable — Kubernetes' normal crash-and-retry handles this; there's
no init-container gate in this demo setup. Once all three pods show
`Running`/`1/1 Ready`:

```bash
kubectl get all -n portcheck
```

## 5. Reach it through the Ingress

Point a hostname at minikube's IP (the Ingress rule is host-based, for
`portcheck.local`):

```bash
echo "$(minikube ip) portcheck.local" | sudo tee -a /etc/hosts
```

On Docker-driver minikube on macOS, the cluster IP isn't directly routable
from the host, so use `minikube tunnel` in a separate terminal instead (it
binds Ingress-exposed ports on `127.0.0.1`):

```bash
minikube tunnel
```

Then, with the tunnel running, add `127.0.0.1 portcheck.local` to
`/etc/hosts` instead of `minikube ip`.

## 6. Verify

The Ingress only routes `/api` and `/ws` to the backend and `/` to the
frontend (mirroring `frontend/nginx.conf`'s reverse-proxy rules in
docker-compose, which likewise never expose `/actuator` at the edge) — so
`/actuator/health` isn't reachable through `portcheck.local` itself. Check
pod-level health directly instead:

```bash
kubectl get pods -n portcheck
kubectl exec -n portcheck deploy/backend -- curl -s http://localhost:8080/actuator/health
```

Then verify the app through the Ingress:

```bash
curl -i http://portcheck.local/api/v1/manifests
```

Open `http://portcheck.local/` in a browser and walk the same acceptance
path as every earlier phase: log in (`jsmith` / `portcheck-demo-2026`) →
File Manifest → see it flagged → attempt CLEAR as the officer (403) → log
in as `mgarcia` → CLEAR succeeds.

## 7. Tear down

```bash
kubectl delete namespace portcheck
minikube delete
```

---

## What's deployed

| Manifest | Purpose |
| --- | --- |
| `namespace.yaml` | Isolates everything under the `portcheck` namespace |
| `configmap.yaml` | Non-secret config: DB host/port/name, JWT expiration |
| `secret.yaml` | DB credentials, JWT signing secret (dev-only placeholder values) |
| `postgres-deployment.yaml` | Single-replica Postgres + PVC + ClusterIP Service |
| `backend-deployment.yaml` | Spring Boot backend, liveness/readiness via Actuator's Kubernetes health groups (`/actuator/health/liveness`, `/actuator/health/readiness`), resource limits |
| `frontend-deployment.yaml` | nginx-served Angular build, resource limits |
| `ingress.yaml` | `/api`, `/ws` → backend Service; `/` → frontend Service |
