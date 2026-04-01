# ============================================
# Terraform Main Configuration
# ============================================

terraform {
  required_version = ">= 1.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }

  # Descomente para usar backend remoto (S3 + DynamoDB)
  # backend "s3" {
  #   bucket         = "seu-bucket-terraform"
  #   key            = "ecommerce/terraform.tfstate"
  #   region         = "us-east-1"
  #   encrypt        = true
  #   dynamodb_table = "terraform-locks"
  # }
}

# Provider AWS
provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Environment = var.environment
      Project     = "ecommerce"
      ManagedBy   = "Terraform"
      CreatedAt   = timestamp()
    }
  }
}

# ============================================
# VPC
# ============================================

module "vpc" {
  source = "./vpc"

  project_name       = var.project_name
  environment        = var.environment
  vpc_cidr           = var.vpc_cidr
  public_subnets    = var.public_subnets
  private_subnets   = var.private_subnets
  availability_zones = var.availability_zones
}

# ============================================
# RDS PostgreSQL
# ============================================

module "rds" {
  source = "./rds"

  project_name            = var.project_name
  environment             = var.environment
  vpc_id                  = module.vpc.vpc_id
  db_subnet_group_name    = module.vpc.db_subnet_group_name
  db_name                 = var.db_name
  db_username             = var.db_username
  db_password             = var.db_password
  db_instance_class       = var.db_instance_class
  allocated_storage       = var.db_allocated_storage
  backup_retention_days   = var.db_backup_retention_days
  multi_az                = var.db_multi_az
  enable_enhanced_monitoring = true

  depends_on = [module.vpc]
}

# ============================================
# SQS Queues
# ============================================

module "sqs" {
  source = "./sqs"

  project_name = var.project_name
  environment  = var.environment
}

# ============================================
# Outputs
# ============================================

output "vpc_id" {
  description = "VPC ID"
  value       = module.vpc.vpc_id
}

output "rds_endpoint" {
  description = "RDS endpoint"
  value       = module.rds.db_endpoint
  sensitive   = true
}

output "sqs_order_queue_url" {
  description = "SQS Order Queue URL"
  value       = module.sqs.order_queue_url
}

output "sqs_payment_queue_url" {
  description = "SQS Payment Queue URL"
  value       = module.sqs.payment_queue_url
}
