package com.destinodev.ecommerce.domain.payment;

import com.destinodev.ecommerce.exception.ResourceNotFoundException;
import com.destinodev.ecommerce.infrastructure.sqs.SqsProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Serviço de Negócio para Pagamentos
 *
 * Implementa a lógica de negócio relacionada a pagamentos:
 * - CRUD de pagamentos
 * - Processamento de transações
 * - Integração com gateway de pagamento
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProcessor paymentProcessor;
    private final SqsProducerService sqsProducerService;

    /**
     * Interface de repository de Payment (será criada separadamente)
     */
    public interface PaymentRepository extends org.springframework.data.jpa.repository.JpaRepository<Payment, Long> {
        Optional<Payment> findByOrderId(Long orderId);
    }

    /**
     * Obtém um pagamento por ID
     *
     * @param id identificador do pagamento
     * @return pagamento encontrado
     * @throws ResourceNotFoundException se não encontrar
     */
    @Transactional(readOnly = true)
    public Payment getPaymentById(Long id) {
        log.debug("Buscando pagamento com ID: {}", id);
        return paymentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Pagamento não encontrado com ID: {}", id);
                    return new ResourceNotFoundException("Pagamento não encontrado com ID: " + id);
                });
    }

    /**
     * Obtém pagamento de um pedido
     *
     * @param orderId ID do pedido
     * @return pagamento do pedido
     * @throws ResourceNotFoundException se não encontrar
     */
    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {
        log.debug("Buscando pagamento do pedido: {}", orderId);
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> {
                    log.warn("Pagamento não encontrado para o pedido: {}", orderId);
                    return new ResourceNotFoundException("Pagamento não encontrado para o pedido: " + orderId);
                });
    }

    /**
     * Cria um novo pagamento e processa a transação
     *
     * @param payment dados do pagamento
     * @return pagamento processado
     */
    public Payment processPayment(Payment payment) {
        log.info("Processando pagamento para pedido: {}", payment.getOrderId());

        // Definir status como processando
        payment.setStatus(PaymentStatus.PROCESSING);
        Payment savedPayment = paymentRepository.save(payment);

        try {
            // Processar com gateway de pagamento
            Payment processedPayment = paymentProcessor.processPayment(savedPayment);
            log.info("Pagamento processado com sucesso. ID: {}, Status: {}", processedPayment.getId(), processedPayment.getStatus());

            // Salvar resultado do processamento
            Payment updatedPayment = paymentRepository.save(processedPayment);

            // Enfileirar evento de pagamento
            try {
                sqsProducerService.sendPaymentProcessed(updatedPayment.getId(), updatedPayment.getStatus());
            } catch (Exception e) {
                log.error("Erro ao enfileirar evento de pagamento", e);
            }

            return updatedPayment;
        } catch (Exception e) {
            log.error("Erro ao processar pagamento", e);
            payment.markAsDeclined(e.getMessage());
            return paymentRepository.save(payment);
        }
    }

    /**
     * Reembolsa um pagamento
     *
     * @param paymentId ID do pagamento
     * @param reason motivo do reembolso
     * @return pagamento reembolsado
     */
    public Payment refundPayment(Long paymentId, String reason) {
        log.info("Reembolsando pagamento ID: {}", paymentId);

        Payment payment = getPaymentById(paymentId);

        if (!payment.isApproved()) {
            throw new IllegalStateException("Apenas pagamentos aprovados podem ser reembolsados");
        }

        payment.markAsRefunded(reason);
        Payment updatedPayment = paymentRepository.save(payment);

        log.info("Pagamento reembolsado com sucesso. ID: {}", updatedPayment.getId());

        return updatedPayment;
    }

    /**
     * Cancela um pagamento
     *
     * @param paymentId ID do pagamento
     * @return pagamento cancelado
     */
    public Payment cancelPayment(Long paymentId) {
        log.info("Cancelando pagamento ID: {}", paymentId);

        Payment payment = getPaymentById(paymentId);
        payment.setStatus(PaymentStatus.CANCELLED);

        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Pagamento cancelado. ID: {}", updatedPayment.getId());

        return updatedPayment;
    }
}
