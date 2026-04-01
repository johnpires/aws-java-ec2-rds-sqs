package com.destinodev.ecommerce.domain.payment;

/**
 * Enum dos status possíveis de um Pagamento
 *
 * @author Destinodev
 * @version 1.0.0
 */
public enum PaymentStatus {
    /**
     * Pagamento aguardando processamento
     */
    PENDING("Aguardando Processamento"),

    /**
     * Pagamento em processamento
     */
    PROCESSING("Em Processamento"),

    /**
     * Pagamento autorizado
     */
    AUTHORIZED("Autorizado"),

    /**
     * Pagamento capturado/confirmado
     */
    CAPTURED("Capturado"),

    /**
     * Pagamento recusado
     */
    DECLINED("Recusado"),

    /**
     * Pagamento expirou
     */
    EXPIRED("Expirado"),

    /**
     * Pagamento reembolsado
     */
    REFUNDED("Reembolsado"),

    /**
     * Pagamento cancelado
     */
    CANCELLED("Cancelado");

    /**
     * Descrição do status
     */
    private final String description;

    /**
     * Construtor
     *
     * @param description descrição do status
     */
    PaymentStatus(String description) {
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
