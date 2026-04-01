package com.destinodev.ecommerce.domain.order;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade de Pedido
 *
 * Representa um pedido de compra de um cliente
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_customer_id", columnList = "customer_id"),
        @Index(name = "idx_order_customer_email", columnList = "customer_email"),
        @Index(name = "idx_order_status", columnList = "status"),
        @Index(name = "idx_order_created_at", columnList = "created_at"),
        @Index(name = "idx_order_tracking_number", columnList = "tracking_number")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    /**
     * ID único do pedido
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_order_id")
    @SequenceGenerator(name = "seq_order_id", sequenceName = "seq_order_id", allocationSize = 1)
    private Long id;

    /**
     * ID do cliente
     */
    @Column(nullable = false, length = 100)
    private String customerId;

    /**
     * Email do cliente
     */
    @Column(nullable = false, length = 255)
    private String customerEmail;

    /**
     * Nome do cliente
     */
    @Column(nullable = false, length = 255)
    private String customerName;

    /**
     * Rua do endereço de entrega
     */
    @Column(nullable = false, length = 500)
    private String shippingAddressStreet;

    /**
     * Número do endereço de entrega
     */
    @Column(nullable = false, length = 20)
    private String shippingAddressNumber;

    /**
     * Complemento do endereço (apto, bloco, etc)
     */
    @Column(length = 200)
    private String shippingAddressComplement;

    /**
     * Cidade de entrega
     */
    @Column(nullable = false, length = 100)
    private String shippingAddressCity;

    /**
     * Estado (UF) de entrega
     */
    @Column(nullable = false, length = 2)
    private String shippingAddressState;

    /**
     * CEP de entrega
     */
    @Column(nullable = false, length = 20)
    private String shippingAddressZipCode;

    /**
     * País de entrega
     */
    @Column(nullable = false, length = 100)
    private String shippingAddressCountry = "Brasil";

    /**
     * Subtotal (antes de custos adicionais)
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    /**
     * Custo de envio
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    /**
     * Valor de impostos
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    /**
     * Desconto aplicado
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * Valor total do pedido
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Status atual do pedido
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * Número de rastreamento da transportadora
     */
    @Column(length = 100)
    private String trackingNumber;

    /**
     * Notas adicionais sobre o pedido
     */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /**
     * Motivo do cancelamento (se aplicável)
     */
    @Column(columnDefinition = "TEXT")
    private String cancellationReason;

    /**
     * Itens do pedido
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    /**
     * Data de criação do pedido
     */
    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * Data da última atualização
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Data de envio
     */
    @Column
    private LocalDateTime shippedAt;

    /**
     * Data de entrega
     */
    @Column
    private LocalDateTime deliveredAt;

    /**
     * Data de cancelamento
     */
    @Column
    private LocalDateTime cancelledAt;

    /**
     * Adiciona um item ao pedido
     *
     * @param item item a adicionar
     */
    public void addItem(OrderItem item) {
        item.setOrder(this);
        this.items.add(item);
    }

    /**
     * Calcula o total do pedido
     *
     * @return total calculado
     */
    public BigDecimal calculateTotal() {
        return subtotal
                .add(shippingCost != null ? shippingCost : BigDecimal.ZERO)
                .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
                .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
    }

    /**
     * Confirma o pedido (muda status para CONFIRMED)
     */
    public void confirm() {
        if (!this.status.equals(OrderStatus.PENDING)) {
            throw new IllegalStateException("Apenas pedidos PENDING podem ser confirmados");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    /**
     * Marca o pedido como enviado
     *
     * @param trackingNumber número de rastreamento
     */
    public void markAsShipped(String trackingNumber) {
        this.status = OrderStatus.SHIPPED;
        this.trackingNumber = trackingNumber;
        this.shippedAt = LocalDateTime.now();
    }

    /**
     * Marca o pedido como entregue
     */
    public void markAsDelivered() {
        this.status = OrderStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    /**
     * Cancela o pedido
     *
     * @param reason motivo do cancelamento
     */
    public void cancel(String reason) {
        this.status = OrderStatus.CANCELLED;
        this.cancellationReason = reason;
        this.cancelledAt = LocalDateTime.now();
    }
}
