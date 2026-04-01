package com.destinodev.ecommerce.domain.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request para criação de um novo Pedido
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
public class CreateOrderRequest {

    /**
     * ID do cliente (obrigatório)
     */
    @NotBlank(message = "ID do cliente é obrigatório")
    private String customerId;

    /**
     * Email do cliente (obrigatório)
     */
    @NotBlank(message = "Email do cliente é obrigatório")
    @Email(message = "Email deve ser válido")
    private String customerEmail;

    /**
     * Nome do cliente (obrigatório)
     */
    @NotBlank(message = "Nome do cliente é obrigatório")
    @Size(min = 3, max = 255, message = "Nome deve ter entre 3 e 255 caracteres")
    private String customerName;

    /**
     * Rua do endereço de entrega (obrigatório)
     */
    @NotBlank(message = "Rua é obrigatória")
    @Size(max = 500, message = "Rua não pode ultrapassar 500 caracteres")
    private String shippingAddressStreet;

    /**
     * Número do endereço (obrigatório)
     */
    @NotBlank(message = "Número é obrigatório")
    @Size(max = 20, message = "Número não pode ultrapassar 20 caracteres")
    private String shippingAddressNumber;

    /**
     * Complemento do endereço (opcional)
     */
    @Size(max = 200, message = "Complemento não pode ultrapassar 200 caracteres")
    private String shippingAddressComplement;

    /**
     * Cidade de entrega (obrigatório)
     */
    @NotBlank(message = "Cidade é obrigatória")
    @Size(max = 100, message = "Cidade não pode ultrapassar 100 caracteres")
    private String shippingAddressCity;

    /**
     * Estado (UF) de entrega (obrigatório)
     */
    @NotBlank(message = "Estado é obrigatório")
    @Size(min = 2, max = 2, message = "Estado deve ter exatamente 2 caracteres")
    private String shippingAddressState;

    /**
     * CEP de entrega (obrigatório)
     */
    @NotBlank(message = "CEP é obrigatório")
    @Size(max = 20, message = "CEP não pode ultrapassar 20 caracteres")
    private String shippingAddressZipCode;

    /**
     * País de entrega (obrigatório)
     */
    @NotBlank(message = "País é obrigatório")
    @Size(max = 100, message = "País não pode ultrapassar 100 caracteres")
    private String shippingAddressCountry = "Brasil";

    /**
     * Custo de envio (opcional)
     */
    @PositiveOrZero(message = "Custo de envio não pode ser negativo")
    private BigDecimal shippingCost = BigDecimal.ZERO;

    /**
     * Desconto aplicado (opcional)
     */
    @PositiveOrZero(message = "Desconto não pode ser negativo")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * Notas adicionais (opcional)
     */
    @Size(max = 2000, message = "Notas não pode ultrapassar 2000 caracteres")
    private String notes;

    /**
     * Itens do pedido (obrigatório, mínimo 1)
     */
    @NotEmpty(message = "Pedido deve conter pelo menos um item")
    @Valid
    private List<OrderItemRequest> items;

    /**
     * DTO para item de pedido no request
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemRequest {

        /**
         * ID do produto (obrigatório)
         */
        @NotNull(message = "ID do produto é obrigatório")
        @Positive(message = "ID do produto deve ser positivo")
        private Long productId;

        /**
         * Quantidade (obrigatório)
         */
        @NotNull(message = "Quantidade é obrigatória")
        @Positive(message = "Quantidade deve ser maior que zero")
        private Integer quantity;

        /**
         * Preço unitário (obrigatório)
         */
        @NotNull(message = "Preço unitário é obrigatório")
        @Positive(message = "Preço deve ser maior que zero")
        private BigDecimal unitPrice;
    }
}
