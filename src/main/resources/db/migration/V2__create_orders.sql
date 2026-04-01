-- ============================================
-- V2__create_orders.sql
-- Criação das tabelas de Pedidos e Itens de Pedido
-- ============================================

-- Criar tipos de dados
CREATE TYPE order_status_enum AS ENUM (
    'PENDING',         -- Aguardando confirmação de pagamento
    'CONFIRMED',       -- Pedido confirmado
    'PROCESSING',      -- Em processamento
    'SHIPPED',         -- Enviado
    'DELIVERED',       -- Entregue
    'CANCELLED',       -- Cancelado
    'REFUNDED'         -- Reembolsado
);

-- Criar sequências para IDs
CREATE SEQUENCE seq_order_id START 1 INCREMENT 1;
CREATE SEQUENCE seq_order_item_id START 1 INCREMENT 1;

-- Tabela de Pedidos
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY DEFAULT nextval('seq_order_id'),

    -- Informações do Cliente
    customer_id VARCHAR(100) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    customer_name VARCHAR(255) NOT NULL,

    -- Endereço de Entrega
    shipping_address_street VARCHAR(500) NOT NULL,
    shipping_address_number VARCHAR(20) NOT NULL,
    shipping_address_complement VARCHAR(200),
    shipping_address_city VARCHAR(100) NOT NULL,
    shipping_address_state VARCHAR(2) NOT NULL,
    shipping_address_zip_code VARCHAR(20) NOT NULL,
    shipping_address_country VARCHAR(100) NOT NULL DEFAULT 'Brasil',

    -- Valores
    subtotal DECIMAL(19, 2) NOT NULL CHECK (subtotal >= 0),
    shipping_cost DECIMAL(19, 2) NOT NULL DEFAULT 0 CHECK (shipping_cost >= 0),
    tax_amount DECIMAL(19, 2) NOT NULL DEFAULT 0 CHECK (tax_amount >= 0),
    discount_amount DECIMAL(19, 2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0),
    total_amount DECIMAL(19, 2) NOT NULL CHECK (total_amount >= 0),

    -- Status
    status order_status_enum NOT NULL DEFAULT 'PENDING',
    tracking_number VARCHAR(100),

    -- Notas
    notes TEXT,
    cancellation_reason TEXT,

    -- Auditoria
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    shipped_at TIMESTAMP WITH TIME ZONE,
    delivered_at TIMESTAMP WITH TIME ZONE,
    cancelled_at TIMESTAMP WITH TIME ZONE
);

-- Índices para melhorar performance
CREATE INDEX idx_order_customer_id ON orders(customer_id);
CREATE INDEX idx_order_customer_email ON orders(customer_email);
CREATE INDEX idx_order_status ON orders(status);
CREATE INDEX idx_order_created_at ON orders(created_at);
CREATE INDEX idx_order_tracking_number ON orders(tracking_number);

-- Comentários nas colunas
COMMENT ON TABLE orders IS 'Tabela de Pedidos do E-commerce';
COMMENT ON COLUMN orders.customer_id IS 'ID único do cliente';
COMMENT ON COLUMN orders.status IS 'Status atual do pedido';
COMMENT ON COLUMN orders.tracking_number IS 'Número de rastreamento da transportadora';

-- Tabela de Itens de Pedido
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT PRIMARY KEY DEFAULT nextval('seq_order_item_id'),

    -- Referência ao Pedido
    order_id BIGINT NOT NULL,

    -- Informações do Produto
    product_id BIGINT NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    product_sku VARCHAR(100) NOT NULL,

    -- Quantidade e Preço
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(19, 2) NOT NULL CHECK (unit_price > 0),
    subtotal DECIMAL(19, 2) NOT NULL CHECK (subtotal >= 0),
    discount_amount DECIMAL(19, 2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0),
    tax_amount DECIMAL(19, 2) NOT NULL DEFAULT 0 CHECK (tax_amount >= 0),

    -- Auditoria
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- Índices para melhorar performance
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_id ON order_items(product_id);

-- Comentários nas colunas
COMMENT ON TABLE order_items IS 'Tabela de Itens de Pedido - cada linha representa um produto em um pedido';
COMMENT ON COLUMN order_items.order_id IS 'Referência ao pedido (chave estrangeira)';
COMMENT ON COLUMN order_items.product_id IS 'ID do produto pedido';
COMMENT ON COLUMN order_items.quantity IS 'Quantidade de unidades deste produto no pedido';

-- Trigger para atualizar updated_at automaticamente na tabela orders
CREATE OR REPLACE FUNCTION update_order_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_order_updated_at
BEFORE UPDATE ON orders
FOR EACH ROW
EXECUTE FUNCTION update_order_updated_at();

-- Trigger para atualizar updated_at automaticamente na tabela order_items
CREATE OR REPLACE FUNCTION update_order_item_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_order_item_updated_at
BEFORE UPDATE ON order_items
FOR EACH ROW
EXECUTE FUNCTION update_order_item_updated_at();

-- View para resumo de pedidos
CREATE OR REPLACE VIEW v_order_summary AS
SELECT
    o.id,
    o.customer_id,
    o.customer_name,
    o.customer_email,
    o.status,
    COUNT(oi.id) as item_count,
    SUM(oi.quantity) as total_quantity,
    o.total_amount,
    o.created_at,
    o.updated_at
FROM orders o
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id, o.customer_id, o.customer_name, o.customer_email, o.status, o.total_amount, o.created_at, o.updated_at;

COMMENT ON VIEW v_order_summary IS 'View resumida de pedidos com totalizações';
