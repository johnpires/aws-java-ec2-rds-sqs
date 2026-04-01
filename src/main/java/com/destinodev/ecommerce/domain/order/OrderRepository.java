package com.destinodev.ecommerce.domain.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository de Pedido
 *
 * Interface para acesso a dados de pedidos no banco de dados
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Busca pedidos por ID do cliente
     *
     * @param customerId ID do cliente
     * @return lista de pedidos do cliente
     */
    List<Order> findByCustomerId(String customerId);

    /**
     * Busca pedidos por email do cliente
     *
     * @param customerEmail email do cliente
     * @return lista de pedidos do cliente
     */
    List<Order> findByCustomerEmail(String customerEmail);

    /**
     * Busca pedidos por status
     *
     * @param status status do pedido
     * @return lista de pedidos com esse status
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Busca um pedido por número de rastreamento
     *
     * @param trackingNumber número de rastreamento
     * @return opcional com o pedido
     */
    Optional<Order> findByTrackingNumber(String trackingNumber);

    /**
     * Busca pedidos criados em um período
     *
     * @param startDate data inicial
     * @param endDate data final
     * @return lista de pedidos do período
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findOrdersByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * Conta pedidos por status
     *
     * @param status status do pedido
     * @return quantidade de pedidos com esse status
     */
    Long countByStatus(OrderStatus status);

    /**
     * Busca pedidos pendentes de processamento
     *
     * @return lista de pedidos pendentes
     */
    @Query("SELECT o FROM Order o WHERE o.status IN ('PENDING', 'CONFIRMED', 'PROCESSING')")
    List<Order> findPendingOrders();

    /**
     * Busca pedidos não entregues
     *
     * @return lista de pedidos não entregues
     */
    @Query("SELECT o FROM Order o WHERE o.status NOT IN ('DELIVERED', 'CANCELLED', 'REFUNDED')")
    List<Order> findUndeliveredOrders();
}
