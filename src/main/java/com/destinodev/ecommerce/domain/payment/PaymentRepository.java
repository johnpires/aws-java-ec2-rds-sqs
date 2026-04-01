package com.destinodev.ecommerce.domain.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository de Pagamento
 *
 * Interface para acesso a dados de pagamentos no banco de dados
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Busca pagamento por ID do pedido
     *
     * @param orderId ID do pedido
     * @return opcional com o pagamento
     */
    Optional<Payment> findByOrderId(Long orderId);

    /**
     * Busca pagamento por referência do gateway
     *
     * @param gatewayReferenceId referência do gateway
     * @return opcional com o pagamento
     */
    Optional<Payment> findByGatewayReferenceId(String gatewayReferenceId);

    /**
     * Conta pagamentos por status
     *
     * @param status status do pagamento
     * @return quantidade de pagamentos
     */
    Long countByStatus(PaymentStatus status);
}
