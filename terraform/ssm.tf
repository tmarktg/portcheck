resource "random_password" "jwt_secret" {
  length  = 48
  special = false
}

# SecureString standard parameters — free, unlike Secrets Manager
# (~$0.40/secret/month). Same purpose as k8s/secret.yaml's DB_PASSWORD/JWT_SECRET.
resource "aws_ssm_parameter" "db_password" {
  name  = "/${var.app_name}/db-password"
  type  = "SecureString"
  value = random_password.db.result
}

resource "aws_ssm_parameter" "jwt_secret" {
  name  = "/${var.app_name}/jwt-secret"
  type  = "SecureString"
  value = random_password.jwt_secret.result
}
