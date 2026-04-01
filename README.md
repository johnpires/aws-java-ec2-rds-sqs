# E-commerce Backend com Spring Boot + AWS

Um projeto completo de backend para e-commerce integrado com serviços AWS, desenvolvido como projeto final do curso AWS com Java.

## Sobre o Projeto

Este é um projeto educational que demonstra como construir uma aplicação de e-commerce escalável utilizando:
- **Framework**: Spring Boot 3.2
- **Linguagem**: Java 17+
- **Banco de Dados**: PostgreSQL (RDS)
- **Cache**: Redis (ElastiCache)
- **Fila de Mensagens**: SQS
- **Armazenamento**: S3
- **Notificações**: SNS
- **Monitoramento**: CloudWatch com Micrometer
- **Resiliência**: Resilience4j
- **Migrations**: Flyway
- **Containerização**: Docker & Docker Compose
- **Infraestrutura como Código**: Terraform

## Arquitetura

```
┌─────────────┐
│   Cliente   │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────────┐
│   API REST (Spring Boot)        │
│  EC2 Instance / Container       │
│                                 │
│  ┌─────────────────────────────┐│
│  │  Controllers                ││
│  │  - ProductController        ││
│  │  - OrderController          ││
│  │  - PaymentController        ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │  Services (Negócio)         ││
│  │  - ProductService           ││
│  │  - OrderService             ││
│  │  - PaymentService           ││
│  └─────────────────────────────┘│
│                                 │
│  ┌─────────────────────────────┐│
│  │  Infraestrutura             ││
│  │  - S3StorageService         ││
│  │  - SqsProducerService       ││
│  │  - SqsConsumerService       ││
│  │  - RedisCacheService        ││
│  │  - SnsNotificationService   ││
│  └─────────────────────────────┘│
└──────┬──────────────┬──────────────┬──────────────┬──────────┘
       │              │              │              │
       ▼              ▼              ▼              ▼
   ┌────────┐  ┌──────────┐  ┌─────────┐  ┌──────────────┐
   │   RDS  │  │ Redis    │  │   SQS   │  │      S3      │
   │  PG    │  │ Cache    │  │ Queues  │  │  Storage     │
   └────────┘  └──────────┘  └─────────┘  └──────────────┘

CloudWatch ◄─── Metrics & Logs ───────────────────────────────┐
```

## Fluxo de Negócio

### 1. Criação de Produto
- Cliente envia dados do produto
- API valida e salva no PostgreSQL
- Cache Redis é invalidado
- CloudWatch registra a ação

### 2. Criação de Pedido
- Cliente cria pedido com itens
- API valida estoque
- Pedido é persistido no PostgreSQL
- Mensagem é enfileirada no SQS
- SNS notifica sistemas assíncronos
- Resposta retorna ao cliente

### 3. Processamento de Pagamento
- Sistema de pagamento processa transação
- Resultado é armazenado
- SQS consome evento de pagamento
- S3 armazena comprovante
- Redis cache é atualizado
- CloudWatch registra métrica

## Tecnologias Utilizadas

### Backend
- **Spring Boot 3.2**: Framework web
- **Spring Data JPA**: ORM com Hibernate
- **Spring Data Redis**: Integração com Redis
- **Spring Security**: Autenticação e autorização
- **Spring Actuator**: Métricas e health checks

### AWS Services
- **EC2**: Hospedagem da aplicação
- **RDS**: Banco de dados PostgreSQL gerenciado
- **ElastiCache**: Cache distribuído com Redis
- **SQS**: Fila de mensagens para processamento assíncrono
- **S3**: Armazenamento de objetos
- **SNS**: Notificações e pub/sub
- **CloudWatch**: Monitoramento e logs
- **ECS**: Orquestração de containers

### Dependências Principais
- **AWS SDK v2**: Integração com serviços AWS
- **PostgreSQL Driver**: Conexão com banco de dados
- **Resilience4j**: Padrões de resiliência (retry, circuit breaker)
- **Micrometer**: Métricas para CloudWatch
- **Flyway**: Migrations de banco de dados
- **Lombok**: Redução de boilerplate
- **MapStruct**: Mapping entre DTOs e entidades

### Desenvolvimento
- **Docker & Docker Compose**: Ambientes locais
- **Terraform**: Infraestrutura AWS como código
- **LocalStack**: Emulação de serviços AWS localmente

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- AWS CLI configurada
- Terraform (para deploy em produção)

## Instalação

### 1. Clonar o Repositório

```bash
git clone https://github.com/seu-usuario/aws-java-ec2-rds-sqs.git
cd aws-java-ec2-rds-sqs
```

### 2. Configurar Variáveis de Ambiente

```bash
cp .env.example .env
```

Editar `.env` com suas credenciais AWS:

```bash
# AWS Configuration
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=sua_chave_acesso
AWS_SECRET_ACCESS_KEY=sua_chave_secreta

# RDS PostgreSQL
POSTGRES_DB=ecommerce_db
POSTGRES_USER=ecommerce_user
POSTGRES_PASSWORD=sua_senha_segura
POSTGRES_HOST=localhost
POSTGRES_PORT=5432

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# SQS
SQS_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/123456789/order-queue
SQS_REGION=us-east-1

# S3
S3_BUCKET_NAME=ecommerce-bucket-seu-id
S3_REGION=us-east-1

# SNS
SNS_TOPIC_ARN=arn:aws:sns:us-east-1:123456789:order-notifications

# Aplicação
APP_PROFILE=dev
SERVER_PORT=8080
```

### 3. Executar com Docker Compose

```bash
docker-compose up -d
```

Este comando inicia:
- PostgreSQL
- Redis
- LocalStack (SQS, S3, SNS emulados)

### 4. Compilar o Projeto

```bash
mvn clean package -DskipTests
```

### 5. Executar a Aplicação

**Desenvolvimento (com Docker Compose):**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**Produção (AWS):**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=production"
```

## Uso da API

### Produtos

**Listar Produtos**
```bash
curl http://localhost:8080/api/v1/products
```

**Criar Produto**
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Dell",
    "description": "Laptop de alta performance",
    "price": 3500.00,
    "quantity": 10
  }'
```

**Obter Produto por ID**
```bash
curl http://localhost:8080/api/v1/products/1
```

### Pedidos

**Criar Pedido**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust_123",
    "items": [
      {
        "productId": 1,
        "quantity": 2,
        "price": 3500.00
      }
    ]
  }'
```

**Listar Pedidos**
```bash
curl http://localhost:8080/api/v1/orders
```

**Obter Status do Pedido**
```bash
curl http://localhost:8080/api/v1/orders/1
```

### Pagamentos

**Processar Pagamento**
```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "amount": 7000.00,
    "method": "CREDIT_CARD",
    "cardToken": "tok_xxx"
  }'
```

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Métricas

```bash
curl http://localhost:8080/actuator/metrics
```

## Estrutura do Projeto

```
aws-java-ec2-rds-sqs/
├── src/
│   ├── main/
│   │   ├── java/com/destinodev/ecommerce/
│   │   │   ├── EcommerceApplication.java
│   │   │   ├── config/
│   │   │   │   ├── AwsConfig.java
│   │   │   │   ├── CacheConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── domain/
│   │   │   │   ├── product/
│   │   │   │   │   ├── Product.java
│   │   │   │   │   ├── ProductRepository.java
│   │   │   │   │   ├── ProductService.java
│   │   │   │   │   ├── ProductController.java
│   │   │   │   │   ├── ProductDTO.java
│   │   │   │   │   └── CreateProductRequest.java
│   │   │   │   ├── order/
│   │   │   │   │   ├── Order.java
│   │   │   │   │   ├── OrderItem.java
│   │   │   │   │   ├── OrderRepository.java
│   │   │   │   │   ├── OrderService.java
│   │   │   │   │   ├── OrderController.java
│   │   │   │   │   ├── OrderDTO.java
│   │   │   │   │   ├── OrderStatus.java
│   │   │   │   │   └── CreateOrderRequest.java
│   │   │   │   └── payment/
│   │   │   │       ├── Payment.java
│   │   │   │       ├── PaymentService.java
│   │   │   │       └── PaymentProcessor.java
│   │   │   ├── infrastructure/
│   │   │   │   ├── s3/
│   │   │   │   │   └── S3StorageService.java
│   │   │   │   ├── sqs/
│   │   │   │   │   ├── SqsProducerService.java
│   │   │   │   │   └── SqsConsumerService.java
│   │   │   │   ├── sns/
│   │   │   │   │   └── SnsNotificationService.java
│   │   │   │   └── cache/
│   │   │   │       └── RedisCacheService.java
│   │   │   ├── monitoring/
│   │   │   │   ├── MetricsService.java
│   │   │   │   └── HealthController.java
│   │   │   └── exception/
│   │   │       ├── ResourceNotFoundException.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-production.yml
│   │       └── db/migration/
│   │           ├── V1__create_products.sql
│   │           ├── V2__create_orders.sql
│   │           └── V3__create_payments.sql
│   └── test/java/com/destinodev/ecommerce/
│       └── (testes unitários e integração)
├── terraform/
│   ├── main.tf
│   ├── variables.tf
│   ├── outputs.tf
│   ├── vpc.tf
│   ├── rds.tf
│   ├── ecs.tf
│   └── sqs.tf
├── docker/
│   └── Dockerfile
├── docker-compose.yml
├── pom.xml
├── .gitignore
├── .env.example
└── README.md
```

## Padrões de Projeto

### Circuit Breaker
Implementado com Resilience4j para falhas em chamadas AWS:
```java
@CircuitBreaker(name = "s3Service", fallbackMethod = "fallbackUpload")
public void uploadFile(String bucket, String key, byte[] content) {
    // Upload para S3
}
```

### Retry
Tentativas automáticas com backoff exponencial:
```java
@Retry(name = "sqsService", maxAttempts = 3)
public void sendMessage(String queueUrl, String message) {
    // Enviar para SQS
}
```

### Caching
Cache distribuído com Redis:
```java
@Cacheable(value = "products", key = "#id")
public Product getProductById(Long id) {
    // Buscar do banco se não estiver em cache
}
```

### Event-Driven
Processamento assíncrono com SQS/SNS:
```java
// Producer - Enfileira evento
sqsProducerService.sendOrderCreated(orderId);

// Consumer - Processa evento
@SqsListener("${sqs.queue.order-events}")
public void handleOrderEvent(OrderEvent event) {
    // Processar evento
}
```

## Deploy em Produção

### Com Terraform

```bash
cd terraform
terraform init
terraform plan
terraform apply
```

Isso provisionará:
- VPC com subnets públicas/privadas
- RDS PostgreSQL
- ElastiCache Redis
- SQS queues
- S3 buckets
- ECS cluster
- CloudWatch logs e métricas

### Com Docker (EC2)

1. SSH na instância EC2
2. Clonar repositório
3. Configurar `.env` com credenciais AWS reais
4. Executar: `docker build -t ecommerce-api . && docker run -d -p 8080:8080 --env-file .env ecommerce-api`

## Monitoramento

### CloudWatch Dashboards
A aplicação automaticamente envia métricas para CloudWatch:
- Requisições HTTP (count, latência)
- Uso de banco de dados (conexões, queries)
- Cache hits/misses
- Eventos SQS/SNS processados
- Erros e exceções

### Health Checks
```bash
curl http://localhost:8080/actuator/health
```

Retorna status de:
- Aplicação
- Banco de dados
- Redis
- AWS services

### Logs
Logs estruturados em JSON, facilmente pesquisáveis no CloudWatch

## Desenvolvimento

### Testes Unitários
```bash
mvn test
```

### Testes de Integração
```bash
mvn verify
```

### Code Coverage
```bash
mvn clean test jacoco:report
```

## Variáveis de Ambiente Importantes

| Variável | Descrição | Exemplo |
|----------|-----------|---------|
| `AWS_REGION` | Região AWS | `us-east-1` |
| `POSTGRES_HOST` | Host do banco | `localhost` |
| `POSTGRES_PORT` | Porta do banco | `5432` |
| `REDIS_HOST` | Host do Redis | `localhost` |
| `SQS_QUEUE_URL` | URL da fila SQS | URL completa |
| `S3_BUCKET_NAME` | Nome do bucket S3 | `ecommerce-bucket` |
| `SPRING_PROFILES_ACTIVE` | Perfil ativo | `dev` ou `production` |

## Troubleshooting

### Erro de Conexão com RDS
- Verificar variáveis de ambiente
- Validar security group (inbound port 5432)
- Testar conexão: `psql -h host -U user -d db`

### Redis Connection Refused
- Verificar se Redis está rodando: `docker ps`
- Validar credenciais e porta

### SQS Message Not Received
- Verificar queue URL
- Validar IAM permissions
- Checar logs no CloudWatch

### S3 Upload Failures
- Validar bucket name e região
- Checar IAM policy
- Testar com AWS CLI: `aws s3 ls s3://bucket-name`

## Recursos Adicionais

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [AWS SDK for Java](https://docs.aws.amazon.com/sdk-for-java/)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Resilience4j](https://resilience4j.readme.io/)
- [Docker Documentation](https://docs.docker.com/)
- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)

## Licença

Este projeto é disponibilizado como material educacional da Destinodev.

## Contribuições

Contribuições são bem-vindas! Por favor:
1. Faça um fork
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## Autores

- Desenvolvimento inicial: Cursistas de AWS com Java

## Suporte

Para dúvidas ou sugestões, abra uma issue no repositório.

---

**Última atualização**: 26 de Março de 2026
