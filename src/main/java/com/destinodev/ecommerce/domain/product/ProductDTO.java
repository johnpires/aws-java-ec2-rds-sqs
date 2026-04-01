package com.destinodev.ecommerce.domain.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) de Produto
 *
 * Utilizado para transferência de dados da API
 * Expõe apenas informações públicas do produto
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    /**
     * ID do produto
     */
    private Long id;

    /**
     * Nome do produto
     */
    private String name;

    /**
     * Descrição do produto
     */
    private String description;

    /**
     * SKU do produto
     */
    private String sku;

    /**
     * Preço de venda
     */
    private BigDecimal price;

    /**
     * Quantidade disponível em estoque
     */
    private Integer availableQuantity;

    /**
     * URL da imagem
     */
    private String imageUrl;

    /**
     * URL da thumbnail
     */
    private String thumbnailUrl;

    /**
     * Categoria do produto
     */
    private String category;

    /**
     * Indicador se está ativo
     */
    private Boolean active;

    /**
     * Indicador se é destaque
     */
    private Boolean featured;

    /**
     * Data de criação
     */
    private LocalDateTime createdAt;

    /**
     * Data da última atualização
     */
    private LocalDateTime updatedAt;
}
