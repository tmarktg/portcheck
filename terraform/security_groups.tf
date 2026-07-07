# ALB is the only internet-facing thing; everything else only accepts
# traffic from the ALB (or, for RDS, from the backend service).

resource "aws_security_group" "alb" {
  name        = "${var.app_name}-alb"
  description = "Internet-facing ALB for ${var.app_name}"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "HTTP from anywhere"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = { Name = "${var.app_name}-alb" }
}

resource "aws_security_group" "backend" {
  name        = "${var.app_name}-backend"
  description = "Backend ECS tasks for ${var.app_name}"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description     = "App port from ALB only"
    from_port       = 8080
    to_port         = 8080
    protocol        = "tcp"
    security_groups = [aws_security_group.alb.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = { Name = "${var.app_name}-backend" }
}

resource "aws_security_group" "frontend" {
  name        = "${var.app_name}-frontend"
  description = "Frontend ECS tasks for ${var.app_name}"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description     = "HTTP from ALB only"
    from_port       = 80
    to_port         = 80
    protocol        = "tcp"
    security_groups = [aws_security_group.alb.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = { Name = "${var.app_name}-frontend" }
}

resource "aws_security_group" "rds" {
  name        = "${var.app_name}-rds"
  description = "Postgres for ${var.app_name} - reachable only from the backend service"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description     = "Postgres from backend ECS tasks only"
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.backend.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = { Name = "${var.app_name}-rds" }
}
