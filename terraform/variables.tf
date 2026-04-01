# ============================================
# Terraform Variables
# ============================================

variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "us-east-1"
}

variable "environment" {
  description = "Environment name"
  type        = string
  default     = "dev"

  validation {
    condition     = contains(["dev", "staging", "production"], var.environment)
    error_message = "Environment deve ser dev, staging ou production."
  }
}

variable "project_name" {
  description = "Project name"
  type        = string
  default     = "ecommerce"
}

# ============================================
# VPC Configuration
# ============================================

variable "vpc_cidr" {
  description = "CIDR block for VPC"
  type        = string
  default     = "10.0.0.0/16"
}

variable "public_subnets" {
  description = "Public subnets CIDR blocks"
  type        = list(string)
  default     = ["10.0.1.0/24", "10.0.2.0/24"]
}

variable "private_subnets" {
  description = "Private subnets CIDR blocks"
  type        = list(string)
  default     = ["10.0.10.0/24", "10.0.11.0/24"]
}

variable "availability_zones" {
  description = "Availability zones"
  type        = list(string)
  default     = ["us-east-1a", "us-east-1b"]
}

# ============================================
# RDS Configuration
# ============================================

variable "db_name" {
  description = "Database name"
  type        = string
  default     = "ecommerce_db"
}

variable "db_username" {
  description = "Database master username"
  type        = string
  default     = "ecommerce_user"
  sensitive   = true
}

variable "db_password" {
  description = "Database master password"
  type        = string
  sensitive   = true

  validation {
    condition     = length(var.db_password) >= 8
    error_message = "Password deve ter no mínimo 8 caracteres."
  }
}

variable "db_instance_class" {
  description = "RDS instance class"
  type        = string
  default     = "db.t3.micro"

  validation {
    condition     = contains(["db.t3.micro", "db.t3.small", "db.t3.medium", "db.t3.large"], var.db_instance_class)
    error_message = "Instance class inválida."
  }
}

variable "db_allocated_storage" {
  description = "Allocated storage in GB"
  type        = number
  default     = 20

  validation {
    condition     = var.db_allocated_storage >= 20 && var.db_allocated_storage <= 65536
    error_message = "Storage deve estar entre 20 e 65536 GB."
  }
}

variable "db_backup_retention_days" {
  description = "Backup retention days"
  type        = number
  default     = 7

  validation {
    condition     = var.db_backup_retention_days >= 1 && var.db_backup_retention_days <= 35
    error_message = "Retention deve estar entre 1 e 35 dias."
  }
}

variable "db_multi_az" {
  description = "Enable Multi-AZ deployment"
  type        = bool
  default     = false
}

# ============================================
# ElastiCache Configuration
# ============================================

variable "cache_node_type" {
  description = "ElastiCache node type"
  type        = string
  default     = "cache.t3.micro"
}

variable "cache_num_cache_nodes" {
  description = "Number of cache nodes"
  type        = number
  default     = 1

  validation {
    condition     = var.cache_num_cache_nodes >= 1 && var.cache_num_cache_nodes <= 100
    error_message = "Num cache nodes deve estar entre 1 e 100."
  }
}

# ============================================
# Tags
# ============================================

variable "tags" {
  description = "Common tags for all resources"
  type        = map(string)
  default = {
    Project = "ecommerce"
    Author  = "Destinodev"
  }
}
