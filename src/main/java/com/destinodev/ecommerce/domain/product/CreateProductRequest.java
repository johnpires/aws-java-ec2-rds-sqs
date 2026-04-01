package com.destinodev.ecommerce.domain.product;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request para criação de um novo Produto
 *
 * Validações de negócio e formato
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductRequest {

    /**
     * Nome do produto (obrigatório)
     */
    @NotBlank(message = "Nome do produto é obrigatório")
    @Size(min = 3, max = 255, message = "Nome deve ter entre 3 e 255 caracteres")
    private String name;

    /**
     * Descrição do produto (opcional)
     */
    @Size(max = 2000, message = "Descrição não pode ultrapassar 2000 caracteres")
    private String description;

    /**
     * SKU do produto (obrigatório, único)
     */
    @NotBlank(message = "SKU é obrigatório")
    @Size(min = 3, max = 100, message = "SKU deve ter entre 3 e 100 caracteres")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "SKU deve conter apenas letras maiúsculas, números e hífens")
    private String sku;

    /**
     * Preço de venda (obrigatório)
     */
    @NotNull(message = "Preço é obrigatório")
    @Positive(message = "Preço deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "Preço deve ter no máximo 10 dígitos inteiros e 2 decimais")
    private BigDecimal price;

    /**
     * Preço de custo (opcional)
     */
    @PositiveOrZero(message = "Preço de custo não pode ser negativo")
    private BigDecimal costPrice;

    /**
     * Quantidade inicial em estoque (obrigatório)
     */
    @NotNull(message = "Quantidade é obrigatória")
    @PositiveOrZero(message = "Quantidade não pode ser negativa")
    private Integer quantity;

    /**
     * Categoria do produto (opcional)
     */
    @Size(max = 100, message = "Categoria não pode ultrapassar 100 caracteres")
    private String category;

    /**
     * Tags para filtro (opcional)
     */
    @Size(max = 500, message = "Tags não pode ultrapassar 500 caracteres")
    private String tags;

    /**
     * Se o produto deve ser ativo (padrão: true)
     */
    private Boolean active = true;

    /**
     * Se o produto é destaque (padrão: false)
     */
    private Boolean featured = false;
}
