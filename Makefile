# ============================================
# Makefile - Utilitários de Desenvolvimento
# ============================================

.PHONY: help setup build run test clean docker-build docker-run docker-stop

help:
	@echo "Comandos disponíveis:"
	@echo "  make setup           - Instalar dependências"
	@echo "  make build           - Compilar projeto"
	@echo "  make test            - Executar testes"
	@echo "  make run             - Executar aplicação"
	@echo "  make clean           - Limpar build"
	@echo "  make docker-build    - Buildiar imagem Docker"
	@echo "  make docker-run      - Executar container Docker"
	@echo "  make docker-stop     - Parar containers"
	@echo "  make docker-logs     - Ver logs dos containers"
	@echo "  make db-migrate      - Executar migrations"

# ============================================
# Development
# ============================================

setup:
	@echo "Copiando .env.example para .env..."
	@cp .env.example .env
	@echo "Setup concluído!"
	@echo "Edite o arquivo .env com suas configurações"

build:
	@echo "Compilando projeto Maven..."
	mvn clean package -DskipTests
	@echo "Build concluído!"

test:
	@echo "Executando testes..."
	mvn clean test

run:
	@echo "Iniciando aplicação..."
	mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

clean:
	@echo "Limpando build..."
	mvn clean
	rm -rf build target

# ============================================
# Docker
# ============================================

docker-build:
	@echo "Buildando imagem Docker..."
	docker build -t ecommerce-api:latest .
	@echo "Imagem buildada com sucesso!"

docker-run:
	@echo "Iniciando containers..."
	docker-compose up -d
	@echo "Containers iniciados!"
	@echo "PostgreSQL: localhost:5432"
	@echo "Redis: localhost:6379"
	@echo "LocalStack: localhost:4566"

docker-stop:
	@echo "Parando containers..."
	docker-compose down
	@echo "Containers parados!"

docker-logs:
	@echo "Logs dos containers:"
	docker-compose logs -f

docker-clean:
	@echo "Removendo containers e volumes..."
	docker-compose down -v
	@echo "Containers e volumes removidos!"

# ============================================
# Database
# ============================================

db-migrate:
	@echo "Executando migrations Flyway..."
	mvn flyway:migrate
	@echo "Migrations concluídas!"

db-info:
	@echo "Informações Flyway:"
	mvn flyway:info

# ============================================
# Terraform
# ============================================

terraform-init:
	@echo "Inicializando Terraform..."
	cd terraform && terraform init

terraform-plan:
	@echo "Planejando infraestrutura..."
	cd terraform && terraform plan

terraform-apply:
	@echo "Aplicando infraestrutura..."
	cd terraform && terraform apply

terraform-destroy:
	@echo "Destruindo infraestrutura..."
	cd terraform && terraform destroy

# ============================================
# Utilities
# ============================================

format:
	@echo "Formatando código Java..."
	mvn spotless:apply

lint:
	@echo "Verificando código..."
	mvn checkstyle:check

coverage:
	@echo "Gerando relatório de cobertura..."
	mvn clean test jacoco:report
	@echo "Relatório gerado em: target/site/jacoco/index.html"

help-local-stack:
	@echo "LocalStack útil:"
	@echo "  AWS_ENDPOINT_URL_S3=http://localhost:4566"
	@echo "  AWS_ENDPOINT_URL_SQS=http://localhost:4566"
	@echo "  AWS_ENDPOINT_URL_SNS=http://localhost:4566"
	@echo "  AWS_DEFAULT_REGION=us-east-1"
	@echo "  AWS_ACCESS_KEY_ID=test"
	@echo "  AWS_SECRET_ACCESS_KEY=test"
