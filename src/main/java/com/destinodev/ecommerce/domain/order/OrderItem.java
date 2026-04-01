package com.destinodev.ecommerce.domain.order;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade de Item de Pedido
 *
 * Representa um produto individual dentro de um pedido
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Entity
@Table(name = "order_items", indexes = {
        @Index(name = "idx_order_items_order_id", columnList = "order_id"),
        @Index(name = "idx_order_items_product_id", columnList = "product_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    /**
     * ID único do item
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_order_item_id")
    @SequenceGenerator(name = "seq_order_item_id", sequenceName = "seq_order_item_id", allocationSize = 1)
    private Long id;

    /**
     * Referência ao pedido
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * ID do produto
     */
    @Column(nullable = false)
    private Long productId;

    /**
     * Nome do produto (cópia para histórico)
     */
    @Column(nullable = false, length = 255)
    private String productName;

    /**
     * SKU do produto (cópia para histórico)
     */
    @Column(nullable = false, length = 100)
    private String productSku;

    /**
     * Quantidade de unidades deste produto
     */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Preço unitário no momento da compra
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Subtotal (quantidade * preço unitário)
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    /**
     * Desconto aplicado ao item
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * Imposto sobre o item
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    /**
     * Data de criação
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
     * Calcula o total do item (incluindo impostos e desconto)
     *
     * @return total do item
     */
    public BigDecimal calculateTotal() {
        return subtotal
                .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
                .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
    }
}
