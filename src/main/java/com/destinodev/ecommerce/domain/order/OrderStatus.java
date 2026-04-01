package com.destinodev.ecommerce.domain.order;

/**
 * Enum dos status possíveis de um Pedido
 *
 * @author Destinodev
 * @version 1.0.0
 */
public enum OrderStatus {
    /**
     * Pedido aguardando confirmação de pagamento
     */
    PENDING("Aguardando Confirmação"),

    /**
     * Pedido confirmado e aguardando processamento
     */
    CONFIRMED("Confirmado"),

    /**
     * Pedido em processamento
     */
    PROCESSING("Em Processamento"),

    /**
     * Pedido foi enviado
     */
    SHIPPED("Enviado"),

    /**
     * Pedido foi entregue
     */
    DELIVERED("Entregue"),

    /**
     * Pedido foi cancelado
     */
    CANCELLED("Cancelado"),

    /**
     * Pedido foi reembolsado
     */
    REFUNDED("Reembolsado");

    /**
     * Descrição do status em português
     */
    private final String description;

    /**
     * Construtor
     *
     * @param description descrição do status
     */
    OrderStatus(String description) {
        this.description = description;
    }

    /**
     * Obtém a descrição do status
     *
     * @return descrição
     */
    public String getDescription() {
        return description;
    }
}
