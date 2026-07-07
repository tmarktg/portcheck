resource "random_password" "db" {
  length  = 24
  special = false # avoid characters the JDBC URL / task def env would need escaping
}

resource "aws_db_subnet_group" "this" {
  name       = "${var.app_name}-db-subnets"
  subnet_ids = data.aws_subnets.default.ids

  tags = { Name = "${var.app_name}-db-subnets" }
}

# Single-AZ, Free-Tier-eligible instance class. publicly_accessible = false
# keeps it unreachable from the internet even though it shares subnets with
# an Internet Gateway (the security group only opens 5432 to the backend's SG).
resource "aws_db_instance" "this" {
  identifier     = "${var.app_name}-db"
  engine         = "postgres"
  engine_version = "16"

  instance_class         = var.db_instance_class
  allocated_storage      = var.db_allocated_storage
  storage_type           = "gp3"
  db_name                = var.db_name
  username               = var.db_username
  password               = random_password.db.result
  db_subnet_group_name   = aws_db_subnet_group.this.name
  vpc_security_group_ids = [aws_security_group.rds.id]

  multi_az                = false
  publicly_accessible     = false
  skip_final_snapshot     = true
  deletion_protection     = false
  backup_retention_period = 0
  apply_immediately       = true

  tags = { Name = "${var.app_name}-db" }
}
