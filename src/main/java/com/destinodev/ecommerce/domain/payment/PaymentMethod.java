package com.destinodev.ecommerce.domain.payment;

/**
 * Enum dos métodos de pagamento suportados
 *
 * @author Destinodev
 * @version 1.0.0
 */
public enum PaymentMethod {
    /**
     * Cartão de Crédito
     */
    CREDIT_CARD("Cartão de Crédito"),

    /**
     * Cartão de Débito
     */
    DEBIT_CARD("Cartão de Débito"),

    /**
     * Transferência Bancária
     */
    BANK_TRANSFER("Transferência Bancária"),

    /**
     * PIX (Pagamento instantâneo brasileiro)
     */
    PIX("PIX"),

    /**
     * Boleto Bancário
     */
    BOLETO("Boleto Bancário"),

    /**
     * Carteira Digital
     */
    WALLET("Carteira Digital");

    /**
     * Descrição do método
     */
    private final String description;

    /**
     * Construtor
     *
     * @param description descrição do método
     */
    PaymentMethod(String description) {
        this.description = description;
    }

    /**
     * Obtém a descrição do método
     *
     * @return descrição
     */
    public String getDescription() {
        return description;
    }
}
