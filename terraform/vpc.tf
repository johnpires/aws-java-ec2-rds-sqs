# ============================================
# VPC Module
# ============================================

module "vpc_module" {
  source = "terraform-aws-modules/vpc/aws"
  version = "5.1.0"

  name = "${var.project_name}-vpc"
  cidr = var.vpc_cidr

  azs              = var.availability_zones
  public_subnets  = var.public_subnets
  private_subnets = var.private_subnets

  database_subnets = var.private_subnets

  enable_nat_gateway = true
  enable_vpn_gateway = false
  enable_dns_hostnames = true
  enable_dns_support = true

  create_database_subnet_group = true

  tags = merge(
    var.tags,
    {
      Name = "${var.project_name}-vpc"
    }
  )
}

# ============================================
# Outputs
# ============================================

output "vpc_id" {
  description = "VPC ID"
  value       = module.vpc_module.vpc_id
}

output "public_subnets" {
  description = "Public subnets"
  value       = module.vpc_module.public_subnets
}

output "private_subnets" {
  description = "Private subnets"
  value       = module.vpc_module.private_subnets
}

output "db_subnet_group_name" {
  description = "Database subnet group name"
  value       = module.vpc_module.database_subnet_group_name
}
