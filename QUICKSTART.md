# Quick Start Guide - AWS Java E-commerce Backend

Guia rápido para começar com o projeto de e-commerce com Spring Boot e AWS.

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- Git

## Instalação Rápida (5 minutos)

### 1. Clone e Configure

```bash
git clone <seu-repositorio>
cd aws-java-ec2-rds-sqs
cp .env.example .env
```

### 2. Inicie os Serviços Locais

```bash
docker-compose up -d
```

Isto inicia:
- PostgreSQL (porta 5432)
- Redis (porta 6379)
- LocalStack (porta 4566)
- pgAdmin (porta 5050)
- Redis Commander (porta 8081)

### 3. Compile e Execute

```bash
# Compilar
mvn clean package -DskipTests

# Executar a aplicação
mvn spring-boot:run
```

Ou use o Makefile:

```bash
make docker-run
make build
make run
```

## Acessando a Aplicação

- **API**: http://localhost:8080/api/v1
- **Swagger/OpenAPI**: http://localhost:8080/swagger-ui.html
- **Actuator**: http://localhost:8080/actuator
- **Health**: http://localhost:8080/actuator/health
- **pgAdmin**: http://localhost:5050 (admin@admin.com / admin)
- **Redis Commander**: http://localhost:8081

## Testando a API

### 1. Listar Produtos

```bash
curl http://localhost:8080/api/v1/products
```

### 2. Criar Produto

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Dell XPS",
    "description": "Laptop de alta performance",
    "sku": "LAPTOP-DELL-001",
    "price": 3500.00,
    "quantity": 10,
    "category": "Eletrônicos"
  }'
```

### 3. Criar Pedido

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "customerId": "cust_123",
    "customerEmail": "cliente@example.com",
    "customerName": "João Silva",
    "shippingAddressStreet": "Rua Principal",
    "shippingAddressNumber": "123",
    "shippingAddressCity": "São Paulo",
    "shippingAddressState": "SP",
    "shippingAddressZipCode": "01310-100",
    "items": [
      {
        "productId": 1,
        "quantity": 2,
        "unitPrice": 3500.00
      }
    ]
  }'
```

## Database

### Acessar PostgreSQL

```bash
# Via pgAdmin: http://localhost:5050
# Ou via linha de comando:
docker exec -it ecommerce-postgres psql -U ecommerce_user -d ecommerce_db
```

### Ver Migrations

```bash
mvn flyway:info
```

## Cache Redis

### Acessar Redis

```bash
# Via Redis Commander: http://localhost:8081
# Ou via redis-cli:
docker exec -it ecommerce-redis redis-cli

# Ver chaves
> KEYS *

# Ver valor de uma chave
> GET chave
```

## Logs

```bash
# Ver logs da aplicação
docker-compose logs -f

# Ver logs de um serviço específico
docker-compose logs -f postgres
docker-compose logs -f redis
docker-compose logs -f localstack
```

## Troubleshooting

### Porta já em uso

```bash
# Matar processo na porta (exemplo: 8080)
lsof -i :8080
kill -9 <PID>

# Ou mudar a porta no .env
SERVER_PORT=8081
```

### Erro de conexão com banco de dados

```bash
# Verificar se PostgreSQL está rodando
docker ps | grep postgres

# Reiniciar
docker-compose restart postgres
```

### Erro ao conectar em Redis

```bash
# Verificar Redis
docker ps | grep redis

# Limpar dados do Redis
docker-compose exec redis redis-cli FLUSHALL
```

## Estrutura do Projeto

```
├── src/main/java/com/destinodev/ecommerce/
│   ├── config/              # Configurações (AWS, Cache, Security)
│   ├── domain/              # Lógica de negócio
│   │   ├── product/
│   │   ├── order/
│   │   └── payment/
│   ├── infrastructure/      # Serviços AWS
│   │   ├── s3/
│   │   ├── sqs/
│   │   ├── sns/
│   │   └── cache/
│   ├── monitoring/          # Métricas e Health
│   └── exception/           # Tratamento de erros
├── src/main/resources/
│   ├── db/migration/        # Flyway migrations
│   └── application.yml      # Configurações
├── terraform/               # Infraestrutura como código
└── docker-compose.yml       # Serviços locais
```

## Próximos Passos

1. **Adicionar Autenticação**: Implementar JWT ou OAuth2
2. **Testes**: Executar `mvn test` para rodar testes
3. **Deployment**: Usar Terraform para provisionar AWS
4. **CI/CD**: Configurar GitHub Actions ou GitLab CI
5. **Monitoring**: Integrar com CloudWatch/Datadog
6. **Cache**: Implementar estratégias de cache mais avançadas

## Comandos Úteis

```bash
# Compilar sem testes
mvn clean package -DskipTests

# Executar apenas testes
mvn test

# Compilar e ver dependency tree
mvn dependency:tree

# Executar linting/formatação
mvn spotless:apply

# Gerar relatório de cobertura
mvn clean test jacoco:report

# Verificar dependências desatualizadas
mvn versions:display-dependency-updates

# Deploy com Terraform
cd terraform
terraform init
terraform plan
terraform apply
```

## Recursos

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [AWS SDK for Java](https://docs.aws.amazon.com/sdk-for-java/)
- [Docker Documentation](https://docs.docker.com/)
- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Redis Documentation](https://redis.io/documentation)

## Support

Para dúvidas, abra uma issue no repositório ou contacte a equipe Destinodev.

---

**Boa sorte e bom desenvolvimento!** 🚀
