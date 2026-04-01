package com.destinodev.ecommerce.domain.payment;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade de Pagamento
 *
 * Representa o processamento de pagamento de um pedido
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payment_order_id", columnList = "order_id"),
        @Index(name = "idx_payment_status", columnList = "status"),
        @Index(name = "idx_payment_gateway_reference_id", columnList = "gateway_reference_id"),
        @Index(name = "idx_payment_created_at", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    /**
     * ID único do pagamento
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_payment_id")
    @SequenceGenerator(name = "seq_payment_id", sequenceName = "seq_payment_id", allocationSize = 1)
    private Long id;

    /**
     * ID do pedido associado (único)
     */
    @Column(nullable = false, unique = true)
    private Long orderId;

    /**
     * Valor do pagamento
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    /**
     * Moeda do pagamento
     */
    @Column(nullable = false, length = 3)
    private String currency = "BRL";

    /**
     * Método de pagamento utilizado
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    /**
     * Status do pagamento
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    /**
     * Mensagem de erro (se houver)
     */
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Token do cartão (criptografado em produção)
     */
    @Column(length = 500)
    private String cardToken;

    /**
     * Últimos 4 dígitos do cartão
     */
    @Column(length = 4)
    private String cardLastFour;

    /**
     * Bandeira do cartão
     */
    @Column(length = 50)
    private String cardBrand;

    /**
     * Referência retornada pelo gateway de pagamento
     */
    @Column(length = 255)
    private String gatewayReferenceId;

    /**
     * Resposta completa do gateway
     */
    @Column(columnDefinition = "TEXT")
    private String gatewayResponse;

    /**
     * URL do comprovante
     */
    @Column(length = 500)
    private String receiptUrl;

    /**
     * Chave do comprovante no S3
     */
    @Column(length = 500)
    private String receiptS3Key;

    /**
     * Valor reembolsado
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    /**
     * Motivo do reembolso
     */
    @Column(columnDefinition = "TEXT")
    private String refundReason;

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
     * Data de autorização
     */
    @Column
    private LocalDateTime authorizedAt;

    /**
     * Data de captura
     */
    @Column
    private LocalDateTime capturedAt;

    /**
     * Data de reembolso
     */
    @Column
    private LocalDateTime refundedAt;

    /**
     * Marca como autorizado
     */
    public void markAsAuthorized() {
        this.status = PaymentStatus.AUTHORIZED;
        this.authorizedAt = LocalDateTime.now();
    }

    /**
     * Marca como capturado
     */
    public void markAsCaptured() {
        this.status = PaymentStatus.CAPTURED;
        this.capturedAt = LocalDateTime.now();
    }

    /**
     * Marca como recusado
     *
     * @param reason motivo da recusa
     */
    public void markAsDeclined(String reason) {
        this.status = PaymentStatus.DECLINED;
        this.errorMessage = reason;
    }

    /**
     * Marca como reembolsado
     *
     * @param reason motivo do reembolso
     */
    public void markAsRefunded(String reason) {
        this.status = PaymentStatus.REFUNDED;
        this.refundedAmount = amount;
        this.refundReason = reason;
        this.refundedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o pagamento foi aprovado
     *
     * @return true se foi aprovado
     */
    public boolean isApproved() {
        return status.equals(PaymentStatus.AUTHORIZED) || status.equals(PaymentStatus.CAPTURED);
    }
}
