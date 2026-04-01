# ============================================
# RDS PostgreSQL Configuration
# ============================================

resource "aws_db_subnet_group" "ecommerce" {
  name       = "${var.project_name}-db-subnet-group"
  subnet_ids = module.vpc_module.database_subnets

  tags = {
    Name = "${var.project_name}-db-subnet-group"
  }
}

resource "aws_security_group" "rds" {
  name        = "${var.project_name}-rds-sg"
  description = "Security group for RDS database"
  vpc_id      = module.vpc_module.vpc_id

  ingress {
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.app.id]
    description     = "PostgreSQL from application"
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-rds-sg"
  }
}

resource "aws_db_instance" "ecommerce" {
  identifier              = "${var.project_name}-db"
  engine                  = "postgres"
  engine_version          = "15.3"
  instance_class          = var.db_instance_class
  allocated_storage       = var.db_allocated_storage
  storage_type            = "gp3"
  storage_encrypted       = true
  kms_key_id              = aws_kms_key.rds.arn

  db_name                 = var.db_name
  username                = var.db_username
  password                = var.db_password

  db_subnet_group_name    = aws_db_subnet_group.ecommerce.name
  vpc_security_group_ids  = [aws_security_group.rds.id]

  multi_az                = var.db_multi_az
  backup_retention_period = var.db_backup_retention_days
  backup_window           = "03:00-04:00"
  maintenance_window      = "sun:04:00-sun:05:00"

  enable_cloudwatch_logs_exports = ["postgresql"]
  enable_iam_database_authentication = true
  copy_tags_to_snapshot   = true

  deletion_protection     = var.environment == "production" ? true : false
  skip_final_snapshot     = var.environment == "dev" ? true : false
  final_snapshot_identifier = var.environment != "dev" ? "${var.project_name}-final-snapshot-${data.aws_caller_identity.current.account_id}" : null

  apply_immediately       = var.environment == "dev" ? true : false

  tags = {
    Name = "${var.project_name}-db"
  }

  depends_on = [aws_security_group.rds]
}

# ============================================
# KMS Key for Encryption
# ============================================

resource "aws_kms_key" "rds" {
  description             = "KMS key for RDS encryption"
  deletion_window_in_days = 7
  enable_key_rotation     = true

  tags = {
    Name = "${var.project_name}-rds-key"
  }
}

resource "aws_kms_alias" "rds" {
  name          = "alias/${var.project_name}-rds"
  target_key_id = aws_kms_key.rds.key_id
}

# ============================================
# Application Security Group
# ============================================

resource "aws_security_group" "app" {
  name        = "${var.project_name}-app-sg"
  description = "Security group for application"
  vpc_id      = module.vpc_module.vpc_id

  ingress {
    from_port   = 8080
    to_port     = 8080
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
    description = "Application port"
  }

  ingress {
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
    description = "HTTPS"
  }

  ingress {
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
    description = "HTTP"
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-app-sg"
  }
}

# ============================================
# Data Sources
# ============================================

data "aws_caller_identity" "current" {}

# ============================================
# Outputs
# ============================================

output "db_instance_id" {
  description = "RDS instance ID"
  value       = aws_db_instance.ecommerce.id
}

output "db_endpoint" {
  description = "RDS endpoint"
  value       = aws_db_instance.ecommerce.endpoint
  sensitive   = true
}

output "db_address" {
  description = "RDS database address"
  value       = aws_db_instance.ecommerce.address
}

output "db_port" {
  description = "RDS database port"
  value       = aws_db_instance.ecommerce.port
}

output "app_security_group_id" {
  description = "Application security group ID"
  value       = aws_security_group.app.id
}
