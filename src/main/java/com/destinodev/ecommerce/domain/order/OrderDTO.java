package com.destinodev.ecommerce.domain.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO (Data Transfer Object) de Pedido
 *
 * Utilizado para transferência de dados da API
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    /**
     * ID do pedido
     */
    private Long id;

    /**
     * ID do cliente
     */
    private String customerId;

    /**
     * Email do cliente
     */
    private String customerEmail;

    /**
     * Nome do cliente
     */
    private String customerName;

    /**
     * Subtotal
     */
    private BigDecimal subtotal;

    /**
     * Custo de envio
     */
    private BigDecimal shippingCost;

    /**
     * Valor de impostos
     */
    private BigDecimal taxAmount;

    /**
     * Desconto
     */
    private BigDecimal discountAmount;

    /**
     * Total do pedido
     */
    private BigDecimal totalAmount;

    /**
     * Status do pedido
     */
    private OrderStatus status;

    /**
     * Número de rastreamento
     */
    private String trackingNumber;

    /**
     * Itens do pedido
     */
    private List<OrderItemDTO> items;

    /**
     * Data de criação
     */
    private LocalDateTime createdAt;

    /**
     * Data da última atualização
     */
    private LocalDateTime updatedAt;

    /**
     * Data de envio
     */
    private LocalDateTime shippedAt;

    /**
     * Data de entrega
     */
    private LocalDateTime deliveredAt;

    /**
     * DTO de Item de Pedido
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemDTO {

        /**
         * ID do item
         */
        private Long id;

        /**
         * ID do produto
         */
        private Long productId;

        /**
         * Nome do produto
         */
        private String productName;

        /**
         * SKU do produto
         */
        private String productSku;

        /**
         * Quantidade
         */
        private Integer quantity;

        /**
         * Preço unitário
         */
        private BigDecimal unitPrice;

        /**
         * Subtotal
         */
        private BigDecimal subtotal;

        /**
         * Desconto
         */
        private BigDecimal discountAmount;

        /**
         * Imposto
         */
        private BigDecimal taxAmount;
    }
}
