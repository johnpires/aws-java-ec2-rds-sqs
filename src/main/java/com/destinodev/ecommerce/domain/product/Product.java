package com.destinodev.ecommerce.domain.product;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade de Produto
 *
 * Representa um produto disponível no e-commerce
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_product_sku", columnList = "sku"),
        @Index(name = "idx_product_name", columnList = "name"),
        @Index(name = "idx_product_category", columnList = "category"),
        @Index(name = "idx_product_active", columnList = "active"),
        @Index(name = "idx_product_created_at", columnList = "created_at"),
        @Index(name = "idx_product_updated_at", columnList = "updated_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /**
     * ID único do produto
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_product_id")
    @SequenceGenerator(name = "seq_product_id", sequenceName = "seq_product_id", allocationSize = 1)
    private Long id;

    /**
     * Nome do produto
     */
    @Column(nullable = false, length = 255)
    private String name;

    /**
     * Descrição detalhada do produto
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * SKU (Stock Keeping Unit) - código único de inventário
     */
    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    /**
     * Preço de venda do produto
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    /**
     * Preço de custo (para análise de margem)
     */
    @Column(precision = 19, scale = 2)
    private BigDecimal costPrice;

    /**
     * Quantidade em estoque
     */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Quantidade reservada em pedidos pendentes
     */
    @Column(nullable = false)
    private Integer reservedQuantity = 0;

    /**
     * URL da imagem principal do produto
     */
    @Column(length = 500)
    private String imageUrl;

    /**
     * URL da thumbnail para listagens
     */
    @Column(length = 500)
    private String thumbnailUrl;

    /**
     * Chave do arquivo armazenado no S3
     */
    @Column(length = 500)
    private String s3Key;

    /**
     * Indica se o produto está ativo/visível
     */
    @Column(nullable = false)
    private Boolean active = true;

    /**
     * Indica se o produto é destaque
     */
    @Column(nullable = false)
    private Boolean featured = false;

    /**
     * Categoria do produto
     */
    @Column(length = 100)
    private String category;

    /**
     * Tags para busca e filtro (separadas por vírgula)
     */
    @Column(length = 500)
    private String tags;

    /**
     * Data de criação do registro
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
     * Data de exclusão lógica (soft delete)
     */
    @Column
    private LocalDateTime deletedAt;

    /**
     * Calcula a quantidade disponível (em estoque - reservada)
     *
     * @return quantidade disponível
     */
    public Integer getAvailableQuantity() {
        return quantity - (reservedQuantity != null ? reservedQuantity : 0);
    }

    /**
     * Verifica se há quantidade disponível
     *
     * @param requestedQuantity quantidade solicitada
     * @return true se há quantidade suficiente
     */
    public boolean hasAvailableQuantity(Integer requestedQuantity) {
        return getAvailableQuantity() >= requestedQuantity;
    }

    /**
     * Reserva quantidade do produto
     *
     * @param quantityToReserve quantidade a reservar
     */
    public void reserveQuantity(Integer quantityToReserve) {
        if (!hasAvailableQuantity(quantityToReserve)) {
            throw new IllegalArgumentException("Quantidade insuficiente em estoque");
        }
        this.reservedQuantity = (reservedQuantity != null ? reservedQuantity : 0) + quantityToReserve;
    }

    /**
     * Libera quantidade reservada
     *
     * @param quantityToRelease quantidade a liberar
     */
    public void releaseReservedQuantity(Integer quantityToRelease) {
        this.reservedQuantity = Math.max(0, (reservedQuantity != null ? reservedQuantity : 0) - quantityToRelease);
    }

    /**
     * Reduz o estoque (após confirmação de pedido)
     *
     * @param quantityToRemove quantidade a remover
     */
    public void reduceQuantity(Integer quantityToRemove) {
        this.quantity = Math.max(0, quantity - quantityToRemove);
        this.reservedQuantity = Math.max(0, (reservedQuantity != null ? reservedQuantity : 0) - quantityToRemove);
    }

    /**
     * Calcula a margem de lucro (em porcentagem)
     *
     * @return percentual de margem
     */
    public BigDecimal getMarginPercentage() {
        if (costPrice == null || costPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return price.subtract(costPrice)
                .multiply(new BigDecimal(100))
                .divide(price, 2, java.math.RoundingMode.HALF_UP);
    }
}
