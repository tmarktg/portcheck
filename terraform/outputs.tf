output "alb_dns_name" {
  description = "Public URL for the app (http://<this>/)."
  value       = aws_lb.this.dns_name
}

output "ecr_backend_repository_url" {
  value = aws_ecr_repository.backend.repository_url
}

output "ecr_frontend_repository_url" {
  value = aws_ecr_repository.frontend.repository_url
}

output "rds_endpoint" {
  description = "RDS endpoint (host:port) — not reachable from outside the VPC."
  value       = aws_db_instance.this.endpoint
}
