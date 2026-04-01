# ============================================
# SQS Queues Configuration
# ============================================

# Order Events Queue
resource "aws_sqs_queue" "order_events" {
  name                      = "${var.project_name}-order-events-${var.environment}"
  delay_seconds             = 0
  max_message_size          = 262144  # 256 KB
  message_retention_seconds = 1209600 # 14 days
  receive_wait_time_seconds = 20      # Long polling

  visibility_timeout_seconds = 300    # 5 minutes

  kms_master_key_id = aws_kms_key.sqs.id

  tags = {
    Name = "${var.project_name}-order-events"
  }
}

resource "aws_sqs_queue_policy" "order_events" {
  queue_url = aws_sqs_queue.order_events.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Principal = "*"
        Action = [
          "sqs:SendMessage",
          "sqs:ReceiveMessage",
          "sqs:DeleteMessage"
        ]
        Resource = aws_sqs_queue.order_events.arn
      }
    ]
  })
}

# Payment Events Queue
resource "aws_sqs_queue" "payment_events" {
  name                      = "${var.project_name}-payment-events-${var.environment}"
  delay_seconds             = 0
  max_message_size          = 262144
  message_retention_seconds = 1209600
  receive_wait_time_seconds = 20
  visibility_timeout_seconds = 300

  kms_master_key_id = aws_kms_key.sqs.id

  tags = {
    Name = "${var.project_name}-payment-events"
  }
}

resource "aws_sqs_queue_policy" "payment_events" {
  queue_url = aws_sqs_queue.payment_events.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Principal = "*"
        Action = [
          "sqs:SendMessage",
          "sqs:ReceiveMessage",
          "sqs:DeleteMessage"
        ]
        Resource = aws_sqs_queue.payment_events.arn
      }
    ]
  })
}

# Notification Events Queue
resource "aws_sqs_queue" "notification_events" {
  name                      = "${var.project_name}-notification-events-${var.environment}"
  delay_seconds             = 0
  max_message_size          = 262144
  message_retention_seconds = 1209600
  receive_wait_time_seconds = 20
  visibility_timeout_seconds = 300

  kms_master_key_id = aws_kms_key.sqs.id

  tags = {
    Name = "${var.project_name}-notification-events"
  }
}

# ============================================
# KMS Key for SQS Encryption
# ============================================

resource "aws_kms_key" "sqs" {
  description             = "KMS key for SQS encryption"
  deletion_window_in_days = 7
  enable_key_rotation     = true

  tags = {
    Name = "${var.project_name}-sqs-key"
  }
}

resource "aws_kms_alias" "sqs" {
  name          = "alias/${var.project_name}-sqs"
  target_key_id = aws_kms_key.sqs.key_id
}

# ============================================
# CloudWatch Alarms for SQS
# ============================================

resource "aws_cloudwatch_metric_alarm" "order_queue_dlq" {
  alarm_name          = "${var.project_name}-order-queue-dlq"
  comparison_operator = "GreaterThanOrEqualToThreshold"
  evaluation_periods  = "1"
  metric_name         = "ApproximateNumberOfMessagesVisible"
  namespace           = "AWS/SQS"
  period              = "300"
  statistic           = "Average"
  threshold           = "10"
  alarm_description   = "Alert when order queue has messages"
  alarm_actions       = []

  dimensions = {
    QueueName = aws_sqs_queue.order_events.name
  }
}

# ============================================
# SNS Topics
# ============================================

resource "aws_sns_topic" "order_notifications" {
  name              = "${var.project_name}-order-notifications-${var.environment}"
  kms_master_key_id = aws_kms_key.sns.id

  tags = {
    Name = "${var.project_name}-order-notifications"
  }
}

resource "aws_sns_topic" "payment_notifications" {
  name              = "${var.project_name}-payment-notifications-${var.environment}"
  kms_master_key_id = aws_kms_key.sns.id

  tags = {
    Name = "${var.project_name}-payment-notifications"
  }
}

# ============================================
# KMS Key for SNS Encryption
# ============================================

resource "aws_kms_key" "sns" {
  description             = "KMS key for SNS encryption"
  deletion_window_in_days = 7
  enable_key_rotation     = true

  tags = {
    Name = "${var.project_name}-sns-key"
  }
}

resource "aws_kms_alias" "sns" {
  name          = "alias/${var.project_name}-sns"
  target_key_id = aws_kms_key.sns.key_id
}

# ============================================
# Outputs
# ============================================

output "order_queue_url" {
  description = "Order events queue URL"
  value       = aws_sqs_queue.order_events.url
}

output "order_queue_arn" {
  description = "Order events queue ARN"
  value       = aws_sqs_queue.order_events.arn
}

output "payment_queue_url" {
  description = "Payment events queue URL"
  value       = aws_sqs_queue.payment_events.url
}

output "payment_queue_arn" {
  description = "Payment events queue ARN"
  value       = aws_sqs_queue.payment_events.arn
}

output "order_topic_arn" {
  description = "Order notifications topic ARN"
  value       = aws_sns_topic.order_notifications.arn
}

output "payment_topic_arn" {
  description = "Payment notifications topic ARN"
  value       = aws_sns_topic.payment_notifications.arn
}
