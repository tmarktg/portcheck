# Running PortCheck on AWS (ECS Fargate + RDS + ALB)

This walks through deploying the full stack to a real AWS account using the
Terraform in `terraform/`: RDS Postgres, two ECS Fargate services
(backend/frontend), and an Application Load Balancer doing the same
path-based routing as `frontend/nginx.conf` (docker-compose) and
`k8s/ingress.yaml` (minikube).

**This is a stretch/demo deployment, not a production one.** To stay
tear-down-able and cheap, it deliberately skips things a real production
setup would have: no NAT Gateway (Fargate tasks run in the default VPC's
public subnets with public IPs instead — avoids the single biggest surprise
AWS bill line-item), no Multi-AZ RDS, no autoscaling, no remote Terraform
state, no custom domain/TLS. See the cost note in "What this costs" before
leaving it running.

## Prerequisites

```bash
aws configure   # or an existing profile / env vars — needs an IAM user/role
                # with permission to manage VPC, RDS, ECS, ECR, ALB, IAM, SSM
terraform -version   # >= 1.9
```

## 1. Review the plan

```bash
cd terraform
terraform init
terraform validate
terraform plan
```

Nothing above touches your AWS account — `init`/`validate`/`plan` are
read-only (plan reads current state to diff against, but makes no changes).

## 2. First apply: everything except ECS/ALB

The ECS services reference `<ecr-repo>:latest`, which doesn't exist until
we push an image — creating them first would just mean a few minutes of the
ECS scheduler retrying a failed image pull. Instead, create the
ECR repos (and RDS, security groups, IAM, SSM parameters) first:

```bash
terraform apply \
  -target=aws_security_group.frontend \
  -target=aws_ecr_repository.backend \
  -target=aws_ecr_repository.frontend \
  -target=aws_ecr_lifecycle_policy.backend \
  -target=aws_ecr_lifecycle_policy.frontend \
  -target=aws_db_instance.this \
  -target=aws_ssm_parameter.db_password \
  -target=aws_ssm_parameter.jwt_secret \
  -target=aws_iam_role_policy.ecs_task_execution_ssm \
  -target=aws_iam_role_policy_attachment.ecs_task_execution_managed
```

RDS instance creation is the slow part here (typically 5-10 minutes).

## 3. Build, tag, and push the images

Same `backend/Dockerfile` and `frontend/Dockerfile` used everywhere else in
this project. On Apple Silicon (or any arm64 host), pass `--platform
linux/amd64` explicitly — Fargate task definitions here default to the
x86_64 CPU architecture, and a native arm64 build won't run on them.

```bash
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION=$(aws configure get region)  # us-east-1 unless you overrode aws_region
BACKEND_REPO=$(terraform output -raw ecr_backend_repository_url)
FRONTEND_REPO=$(terraform output -raw ecr_frontend_repository_url)

aws ecr get-login-password --region "$REGION" \
  | docker login --username AWS --password-stdin "$ACCOUNT_ID.dkr.ecr.$REGION.amazonaws.com"

docker build --platform linux/amd64 -t "$BACKEND_REPO:latest" ../backend
docker build --platform linux/amd64 -t "$FRONTEND_REPO:latest" ../frontend

docker push "$BACKEND_REPO:latest"
docker push "$FRONTEND_REPO:latest"
```

**Note on `frontend/nginx.conf`:** the `/api/`/`/ws/` `proxy_pass` targets use
a `resolver` + variable instead of a static `proxy_pass` URL. This deployment
has no service-discovery record for the hostname `backend` (unlike
docker-compose's embedded DNS or k8s's CoreDNS), and nginx normally resolves
`proxy_pass` hostnames eagerly at startup — without the indirection, the
frontend container would fail to start here (`host not found in upstream
"backend"`). Since the ALB (like the k8s Ingress) intercepts `/api` and `/ws`
before they'd ever reach this container, the lookup is genuinely never
exercised in either of those two deployments; only docker-compose relies on
it for real, and it still works identically there.

## 4. Full apply: ECS cluster, services, ALB

```bash
terraform apply
```

## 5. Wait for the services to become healthy

```bash
aws ecs wait services-stable --cluster portcheck-cluster \
  --services portcheck-backend portcheck-frontend
```

This can take a couple of minutes — Spring Boot's own startup time plus the
ALB health check interval. You can watch events in the meantime:

```bash
aws ecs describe-services --cluster portcheck-cluster \
  --services portcheck-backend portcheck-frontend \
  --query 'services[].{name:serviceName,running:runningCount,desired:desiredCount}'
```

## 6. Verify

```bash
ALB_DNS=$(terraform output -raw alb_dns_name)
curl -i "http://$ALB_DNS/api/v1/manifests"
```

Open `http://$ALB_DNS/` in a browser and walk the same acceptance path as
every earlier phase: log in (`jsmith` / `portcheck-demo-2026`) → File
Manifest → see it flagged → attempt CLEAR as the officer (403) → log in as
`mgarcia` → CLEAR succeeds.

## 7. Tear down

```bash
terraform destroy
```

Confirm nothing billable is left behind:

```bash
aws ecs list-clusters
aws rds describe-db-instances --query 'DBInstances[].DBInstanceIdentifier'
```

---

## What this costs

| Resource | Free Tier? | Approx. cost if left running |
| --- | --- | --- |
| RDS `db.t4g.micro`, single-AZ, 20GB gp3 | Yes, for new/eligible accounts (750 hrs/month) | ~$12-13/month if not free-tier eligible |
| ECS Fargate (2 tasks × 256 CPU/512MB) | **No** — Fargate has no Free Tier allowance | ~$18/month for both tasks running continuously |
| Application Load Balancer | **No** — ALB hours aren't part of Free Tier | ~$16/month + negligible LCU charges at demo traffic |
| ECR image storage | Yes, first 500MB/month for 12 months | negligible for 2 small images |
| Data transfer, CloudWatch Logs | Yes, generous free allowances | negligible at demo scale |

**Bottom line:** deploying, verifying, and tearing down promptly (an hour or
two) costs a few cents to low tens of cents. Leaving it running would cost
roughly **$30-45/month**, driven entirely by the ALB and Fargate compute —
neither of which has a Free Tier allowance, unlike RDS. Always run
`terraform destroy` when you're done.

## What's deployed

| File | Purpose |
| --- | --- |
| `versions.tf` / `variables.tf` / `data.tf` | Provider setup, defaults, default-VPC lookup |
| `security_groups.tf` | ALB (public 80), backend (8080 from ALB only), frontend (80 from ALB only), RDS (5432 from backend only) |
| `ecr.tf` | Backend/frontend image repos + a lifecycle policy keeping the last 5 images |
| `rds.tf` | Single-AZ Postgres 16, `publicly_accessible = false`, password via `random_password` |
| `ssm.tf` | DB password + JWT secret as SecureString parameters (free, unlike Secrets Manager) |
| `iam.tf` | ECS task execution role — managed policy for ECR pull/CloudWatch Logs, plus an inline policy for reading the two SSM parameters |
| `ecs.tf` | Cluster, log groups, task definitions, and services for backend/frontend |
| `alb.tf` | Internet-facing ALB: `/api/*` and `/ws/*` → backend target group, everything else → frontend target group |
| `outputs.tf` | ALB DNS name, ECR repo URLs, RDS endpoint |
