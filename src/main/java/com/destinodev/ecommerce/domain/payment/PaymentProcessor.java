package com.destinodev.ecommerce.domain.payment;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Processador de Pagamentos
 *
 * Responsável por integração com gateway de pagamento
 * Implementa padrões de resiliência (retry, circuit breaker)
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProcessor {

    /**
     * Processa um pagamento com o gateway
     *
     * Implementa:
     * - Circuit Breaker: previne cascata de falhas
     * - Retry: tenta novamente em caso de falha temporária
     *
     * @param payment pagamento a processar
     * @return pagamento processado com status atualizado
     */
    @CircuitBreaker(name = "paymentProcessor", fallbackMethod = "fallbackProcessPayment")
    @Retry(name = "paymentProcessor", fallbackMethod = "fallbackProcessPayment")
    public Payment processPayment(Payment payment) {
        log.info("Iniciando processamento de pagamento. ID: {}, Valor: {}", payment.getId(), payment.getAmount());

        try {
            // Aqui seria feita integração com gateway real (Stripe, Adyen, etc)
            // Por enquanto, simular sucesso
            payment.markAsAuthorized();
            payment.markAsCaptured();
            payment.setGatewayReferenceId("SIM-" + payment.getId() + "-" + System.currentTimeMillis());

            log.info("Pagamento autorizado e capturado com sucesso. ID: {}, Ref: {}",
                    payment.getId(), payment.getGatewayReferenceId());

            return payment;
        } catch (Exception e) {
            log.error("Erro ao processar pagamento", e);
            payment.markAsDeclined("Erro ao processar: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Método fallback em caso de falha no circuit breaker
     *
     * @param payment pagamento que falhou
     * @param exception exceção original
     * @return pagamento com status de erro
     */
    public Payment fallbackProcessPayment(Payment payment, Exception exception) {
        log.warn("Fallback ativado para pagamento ID: {}. Erro: {}", payment.getId(), exception.getMessage());
        payment.markAsDeclined("Gateway temporariamente indisponível. Tente novamente mais tarde.");
        return payment;
    }

    /**
     * Valida dados de pagamento antes do processamento
     *
     * @param payment pagamento a validar
     * @throws IllegalArgumentException se dados inválidos
     */
    public void validatePaymentData(Payment payment) {
        if (payment.getAmount() == null || payment.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Valor do pagamento deve ser maior que zero");
        }

        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Método de pagamento é obrigatório");
        }

        if (payment.getOrderId() == null) {
            throw new IllegalArgumentException("ID do pedido é obrigatório");
        }

        log.debug("Dados de pagamento validados com sucesso. ID: {}", payment.getId());
    }
}
