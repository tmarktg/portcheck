variable "aws_region" {
  description = "AWS region to deploy into."
  type        = string
  default     = "us-east-1"
}

variable "app_name" {
  description = "Name prefix applied to all resources."
  type        = string
  default     = "portcheck"
}

variable "db_instance_class" {
  description = "RDS instance class. db.t4g.micro/db.t3.micro are Free Tier eligible for new accounts."
  type        = string
  default     = "db.t4g.micro"
}

variable "db_allocated_storage" {
  description = "RDS allocated storage in GB (Free Tier covers up to 20GB)."
  type        = number
  default     = 20
}

variable "db_name" {
  description = "Postgres database name."
  type        = string
  default     = "portcheck"
}

variable "db_username" {
  description = "Postgres master username."
  type        = string
  default     = "portcheck"
}

variable "container_cpu" {
  description = "Fargate task CPU units (256 = smallest available size)."
  type        = number
  default     = 256
}

variable "container_memory" {
  description = "Fargate task memory in MB (512 = smallest paired with 256 CPU units)."
  type        = number
  default     = 512
}

variable "jwt_expiration_minutes" {
  description = "JWT token expiration, in minutes."
  type        = number
  default     = 60
}
