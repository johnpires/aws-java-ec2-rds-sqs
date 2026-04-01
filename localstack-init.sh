#!/bin/bash

# ============================================
# LocalStack Initialization Script
# Cria recursos AWS para desenvolvimento local
# ============================================

set -e

echo "=== Inicializando LocalStack ==="

# AWS Region
export AWS_DEFAULT_REGION=us-east-1

# ============================================
# Create S3 Buckets
# ============================================

echo "Creating S3 buckets..."
awslocal s3 mb s3://ecommerce-products || true
awslocal s3 mb s3://ecommerce-invoices || true

echo "S3 buckets created"

# ============================================
# Create SQS Queues
# ============================================

echo "Creating SQS queues..."

awslocal sqs create-queue \
    --queue-name order-events \
    --attributes '{"VisibilityTimeout":"300","MessageRetentionPeriod":"1209600"}' \
    || true

awslocal sqs create-queue \
    --queue-name payment-events \
    --attributes '{"VisibilityTimeout":"300","MessageRetentionPeriod":"1209600"}' \
    || true

awslocal sqs create-queue \
    --queue-name notification-events \
    --attributes '{"VisibilityTimeout":"300","MessageRetentionPeriod":"1209600"}' \
    || true

echo "SQS queues created"

# ============================================
# Create SNS Topics
# ============================================

echo "Creating SNS topics..."

awslocal sns create-topic --name order-created || true
awslocal sns create-topic --name payment-processed || true

echo "SNS topics created"

# ============================================
# Create CloudWatch Log Groups
# ============================================

echo "Creating CloudWatch log groups..."

awslocal logs create-log-group --log-group-name /aws/rds/instance/ecommerce-db || true
awslocal logs create-log-group --log-group-name /aws/ecs/ecommerce || true

echo "CloudWatch log groups created"

echo "=== LocalStack initialization completed ==="
