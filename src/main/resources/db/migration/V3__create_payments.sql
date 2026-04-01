-- ============================================
-- V3__create_payments.sql
-- Criação das tabelas de Pagamentos
-- ============================================

-- Criar tipos de dados
CREATE TYPE payment_status_enum AS ENUM (
    'PENDING',        -- Aguardando processamento
    'PROCESSING',     -- Em processamento
    'AUTHORIZED',     -- Autorizado
    'CAPTURED',       -- Capturado/Confirmado
    'DECLINED',       -- Recusado
    'EXPIRED',        -- Expirado
    'REFUNDED',       -- Reembolsado
    'CANCELLED'       -- Cancelado
);

CREATE TYPE payment_method_enum AS ENUM (
    'CREDIT_CARD',    -- Cartão de Crédito
    'DEBIT_CARD',     -- Cartão de Débito
    'BANK_TRANSFER',  -- Transferência Bancária
    'PIX',            -- PIX
    'BOLETO',         -- Boleto Bancário
    'WALLET'          -- Carteira Digital
);

-- Criar sequências para IDs
CREATE SEQUENCE seq_payment_id START 1 INCREMENT 1;
CREATE SEQUENCE seq_payment_transaction_id START 1 INCREMENT 1;

-- Tabela de Pagamentos
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT PRIMARY KEY DEFAULT nextval('seq_payment_id'),

    -- Referência ao Pedido
    order_id BIGINT NOT NULL UNIQUE,

    -- Informações do Pagamento
    amount DECIMAL(19, 2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'BRL',
    payment_method payment_method_enum NOT NULL,

    -- Status
    status payment_status_enum NOT NULL DEFAULT 'PENDING',
    error_message TEXT,

    -- Detalhes de Cartão (criptografados em produção)
    card_token VARCHAR(500),
    card_last_four VARCHAR(4),
    card_brand VARCHAR(50),

    -- Gateway de Pagamento
    gateway_reference_id VARCHAR(255),
    gateway_response TEXT,

    -- Comprovante
    receipt_url VARCHAR(500),
    receipt_s3_key VARCHAR(500),

    -- Reembolso
    refunded_amount DECIMAL(19, 2) DEFAULT 0 CHECK (refunded_amount >= 0),
    refund_reason TEXT,

    -- Auditoria
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    authorized_at TIMESTAMP WITH TIME ZONE,
    captured_at TIMESTAMP WITH TIME ZONE,
    refunded_at TIMESTAMP WITH TIME ZONE,

    -- Constraint
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT
);

-- Índices para melhorar performance
CREATE INDEX idx_payment_order_id ON payments(order_id);
CREATE INDEX idx_payment_status ON payments(status);
CREATE INDEX idx_payment_gateway_reference_id ON payments(gateway_reference_id);
CREATE INDEX idx_payment_created_at ON payments(created_at);

-- Comentários nas colunas
COMMENT ON TABLE payments IS 'Tabela de Pagamentos dos Pedidos';
COMMENT ON COLUMN payments.order_id IS 'ID do pedido associado';
COMMENT ON COLUMN payments.payment_method IS 'Método de pagamento utilizado';
COMMENT ON COLUMN payments.status IS 'Status atual do pagamento';
COMMENT ON COLUMN payments.gateway_reference_id IS 'ID retornado pelo gateway de pagamento';
COMMENT ON COLUMN payments.receipt_s3_key IS 'Chave do arquivo de comprovante armazenado no S3';

-- Tabela de Transações de Pagamento (auditoria e detalhes)
CREATE TABLE IF NOT EXISTS payment_transactions (
    id BIGINT PRIMARY KEY DEFAULT nextval('seq_payment_transaction_id'),

    -- Referência ao Pagamento
    payment_id BIGINT NOT NULL,

    -- Tipo de Transação
    transaction_type VARCHAR(50) NOT NULL,  -- AUTHORIZATION, CAPTURE, REFUND, etc.
    transaction_status VARCHAR(50) NOT NULL,

    -- Valores
    amount DECIMAL(19, 2) NOT NULL CHECK (amount > 0),
    fee_amount DECIMAL(19, 2) DEFAULT 0 CHECK (fee_amount >= 0),

    -- Detalhes
    gateway_transaction_id VARCHAR(255),
    response_code VARCHAR(10),
    response_message TEXT,

    -- Auditoria
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraint
    CONSTRAINT fk_payment_transaction_payment FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE
);

-- Índices para melhorar performance
CREATE INDEX idx_payment_transaction_payment_id ON payment_transactions(payment_id);
CREATE INDEX idx_payment_transaction_type ON payment_transactions(transaction_type);
CREATE INDEX idx_payment_transaction_created_at ON payment_transactions(created_at);

-- Comentários nas colunas
COMMENT ON TABLE payment_transactions IS 'Tabela de auditoria de transações de pagamento';
COMMENT ON COLUMN payment_transactions.payment_id IS 'Referência ao pagamento';
COMMENT ON COLUMN payment_transactions.transaction_type IS 'Tipo de transação: AUTHORIZATION, CAPTURE, REFUND, etc.';

-- Trigger para atualizar updated_at automaticamente na tabela payments
CREATE OR REPLACE FUNCTION update_payment_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_payment_updated_at
BEFORE UPDATE ON payments
FOR EACH ROW
EXECUTE FUNCTION update_payment_updated_at();

-- View para resumo de pagamentos
CREATE OR REPLACE VIEW v_payment_summary AS
SELECT
    p.id as payment_id,
    o.id as order_id,
    o.customer_id,
    o.customer_name,
    p.amount,
    p.payment_method,
    p.status,
    COUNT(DISTINCT pt.id) as transaction_count,
    MAX(pt.created_at) as last_transaction_at,
    p.created_at,
    p.updated_at
FROM payments p
LEFT JOIN orders o ON p.order_id = o.id
LEFT JOIN payment_transactions pt ON p.id = pt.payment_id
GROUP BY p.id, o.id, o.customer_id, o.customer_name, p.amount, p.payment_method, p.status, p.created_at, p.updated_at;

COMMENT ON VIEW v_payment_summary IS 'View resumida de pagamentos com informações de transações';

-- View para problemas de pagamento (em análise)
CREATE OR REPLACE VIEW v_payment_issues AS
SELECT
    p.id,
    o.id as order_id,
    o.customer_id,
    o.customer_name,
    p.amount,
    p.status,
    p.error_message,
    p.created_at,
    AGE(NOW(), p.created_at) as time_pending
FROM payments p
LEFT JOIN orders o ON p.order_id = o.id
WHERE p.status IN ('PENDING', 'PROCESSING', 'DECLINED')
AND p.created_at < NOW() - INTERVAL '24 hours'
ORDER BY p.created_at ASC;

COMMENT ON VIEW v_payment_issues IS 'View de pagamentos com problemas em aberto há mais de 24 horas';
