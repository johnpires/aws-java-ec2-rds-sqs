-- ============================================
-- V1__create_products.sql
-- Criação da tabela de Produtos
-- ============================================

-- Criar sequência para IDs
CREATE SEQUENCE seq_product_id START 1 INCREMENT 1;

-- Tabela de Produtos
CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY DEFAULT nextval('seq_product_id'),

    -- Informações Básicas
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sku VARCHAR(100) UNIQUE NOT NULL,

    -- Precificação
    price DECIMAL(19, 2) NOT NULL CHECK (price > 0),
    cost_price DECIMAL(19, 2) CHECK (cost_price >= 0),

    -- Estoque
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    reserved_quantity INT NOT NULL DEFAULT 0 CHECK (reserved_quantity >= 0),

    -- Imagem e Mídia
    image_url VARCHAR(500),
    thumbnail_url VARCHAR(500),
    s3_key VARCHAR(500),  -- Chave do arquivo no S3

    -- Status
    active BOOLEAN NOT NULL DEFAULT true,
    featured BOOLEAN NOT NULL DEFAULT false,

    -- Categorias e Tags
    category VARCHAR(100),
    tags VARCHAR(500),

    -- Auditoria
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP WITH TIME ZONE
);

-- Índices para melhorar performance
CREATE INDEX idx_product_sku ON products(sku);
CREATE INDEX idx_product_name ON products(name);
CREATE INDEX idx_product_category ON products(category);
CREATE INDEX idx_product_active ON products(active);
CREATE INDEX idx_product_created_at ON products(created_at);
CREATE INDEX idx_product_updated_at ON products(updated_at);

-- Comentários nas colunas para documentação
COMMENT ON TABLE products IS 'Tabela de Produtos do E-commerce';
COMMENT ON COLUMN products.id IS 'ID único do produto';
COMMENT ON COLUMN products.sku IS 'Stock Keeping Unit - Código único de inventário';
COMMENT ON COLUMN products.price IS 'Preço de venda do produto';
COMMENT ON COLUMN products.quantity IS 'Quantidade em estoque';
COMMENT ON COLUMN products.reserved_quantity IS 'Quantidade reservada em pedidos pendentes';
COMMENT ON COLUMN products.s3_key IS 'Chave do arquivo de imagem armazenado no S3';
COMMENT ON COLUMN products.active IS 'Flag indicando se o produto está ativo/visível';
COMMENT ON COLUMN products.featured IS 'Flag indicando se o produto é destaque';
COMMENT ON COLUMN products.created_at IS 'Data e hora de criação do registro';
COMMENT ON COLUMN products.updated_at IS 'Data e hora da última atualização do registro';
COMMENT ON COLUMN products.deleted_at IS 'Data e hora da exclusão lógica do registro (soft delete)';

-- Trigger para atualizar updated_at automaticamente
CREATE OR REPLACE FUNCTION update_product_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_product_updated_at
BEFORE UPDATE ON products
FOR EACH ROW
EXECUTE FUNCTION update_product_updated_at();

-- Inserir alguns produtos de exemplo (apenas para desenvolvimento)
INSERT INTO products (name, description, sku, price, cost_price, quantity, category, active, featured)
VALUES
    ('Laptop Dell XPS 13', 'Laptop de alta performance com processador Intel i7', 'DELL-XPS-13-001', 3500.00, 2500.00, 10, 'Eletrônicos', true, true),
    ('Mouse Logitech MX', 'Mouse sem fio de precisão', 'LOGI-MX-001', 150.00, 80.00, 50, 'Acessórios', true, false),
    ('Teclado Mecânico RGB', 'Teclado mecânico com RGB de 104 teclas', 'KEY-MECH-RGB-001', 350.00, 200.00, 30, 'Acessórios', true, false),
    ('Monitor LG 27 4K', 'Monitor 4K de 27 polegadas', 'LG-27-4K-001', 1200.00, 800.00, 15, 'Eletrônicos', true, true),
    ('Headphone Sony WH-1000', 'Headphone com cancelamento de ruído', 'SONY-WH-1000-001', 1500.00, 900.00, 25, 'Acessórios', true, false)
ON CONFLICT (sku) DO NOTHING;
