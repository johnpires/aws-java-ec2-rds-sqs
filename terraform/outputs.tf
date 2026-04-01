# ============================================
# Terraform Outputs
# ============================================

output "vpc_id" {
  description = "VPC ID"
  value       = module.vpc_module.vpc_id
}

output "public_subnets" {
  description = "Public subnet IDs"
  value       = module.vpc_module.public_subnets
}

output "private_subnets" {
  description = "Private subnet IDs"
  value       = module.vpc_module.private_subnets
}

output "database_subnets" {
  description = "Database subnet IDs"
  value       = module.vpc_module.database_subnets
}

# ============================================
# RDS Outputs
# ============================================

output "rds_instance_id" {
  description = "RDS instance ID"
  value       = aws_db_instance.ecommerce.id
}

output "rds_endpoint" {
  description = "RDS database endpoint"
  value       = aws_db_instance.ecommerce.endpoint
  sensitive   = true
}

output "rds_address" {
  description = "RDS database address (hostname)"
  value       = aws_db_instance.ecommerce.address
}

output "rds_port" {
  description = "RDS database port"
  value       = aws_db_instance.ecommerce.port
}

output "rds_database_name" {
  description = "RDS database name"
  value       = aws_db_instance.ecommerce.db_name
}

output "rds_security_group_id" {
  description = "RDS security group ID"
  value       = aws_security_group.rds.id
}

# ============================================
# Application Security Group
# ============================================

output "app_security_group_id" {
  description = "Application security group ID"
  value       = aws_security_group.app.id
}

# ============================================
# SQS Outputs
# ============================================

output "order_queue_url" {
  description = "Order events SQS queue URL"
  value       = aws_sqs_queue.order_events.url
}

output "order_queue_arn" {
  description = "Order events SQS queue ARN"
  value       = aws_sqs_queue.order_events.arn
}

output "payment_queue_url" {
  description = "Payment events SQS queue URL"
  value       = aws_sqs_queue.payment_events.url
}

output "payment_queue_arn" {
  description = "Payment events SQS queue ARN"
  value       = aws_sqs_queue.payment_events.arn
}

output "notification_queue_url" {
  description = "Notification events SQS queue URL"
  value       = aws_sqs_queue.notification_events.url
}

output "notification_queue_arn" {
  description = "Notification events SQS queue ARN"
  value       = aws_sqs_queue.notification_events.arn
}

# ============================================
# SNS Outputs
# ============================================

output "order_topic_arn" {
  description = "Order notifications SNS topic ARN"
  value       = aws_sns_topic.order_notifications.arn
}

output "order_topic_name" {
  description = "Order notifications SNS topic name"
  value       = aws_sns_topic.order_notifications.name
}

output "payment_topic_arn" {
  description = "Payment notifications SNS topic ARN"
  value       = aws_sns_topic.payment_notifications.arn
}

output "payment_topic_name" {
  description = "Payment notifications SNS topic name"
  value       = aws_sns_topic.payment_notifications.name
}

# ============================================
# KMS Outputs
# ============================================

output "rds_kms_key_id" {
  description = "KMS key ID for RDS encryption"
  value       = aws_kms_key.rds.id
}

output "sqs_kms_key_id" {
  description = "KMS key ID for SQS encryption"
  value       = aws_kms_key.sqs.id
}

output "sns_kms_key_id" {
  description = "KMS key ID for SNS encryption"
  value       = aws_kms_key.sns.id
}

# ============================================
# Connection Strings (for reference)
# ============================================

output "database_connection_string" {
  description = "PostgreSQL connection string (for reference)"
  value       = "postgresql://${var.db_username}:****@${aws_db_instance.ecommerce.address}:${aws_db_instance.ecommerce.port}/${aws_db_instance.ecommerce.db_name}"
  sensitive   = true
}
