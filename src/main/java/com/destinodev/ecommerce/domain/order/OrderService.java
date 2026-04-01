package com.destinodev.ecommerce.domain.order;

import com.destinodev.ecommerce.domain.product.Product;
import com.destinodev.ecommerce.domain.product.ProductService;
import com.destinodev.ecommerce.exception.ResourceNotFoundException;
import com.destinodev.ecommerce.infrastructure.sqs.SqsProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço de Negócio para Pedidos
 *
 * Implementa a lógica de negócio relacionada a pedidos:
 * - CRUD de pedidos
 * - Gerenciamento de status
 * - Integração com fila SQS
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final SqsProducerService sqsProducerService;

    /**
     * Obtém todos os pedidos com paginação
     *
     * @param pageable configuração de paginação
     * @return página de pedidos
     */
    @Transactional(readOnly = true)
    public Page<Order> getAllOrders(Pageable pageable) {
        log.debug("Buscando todos os pedidos com paginação: {}", pageable);
        return orderRepository.findAll(pageable);
    }

    /**
     * Obtém um pedido por ID
     *
     * @param id identificador do pedido
     * @return pedido encontrado
     * @throws ResourceNotFoundException se não encontrar
     */
    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        log.debug("Buscando pedido com ID: {}", id);
        return orderRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Pedido não encontrado com ID: {}", id);
                    return new ResourceNotFoundException("Pedido não encontrado com ID: " + id);
                });
    }

    /**
     * Obtém pedidos de um cliente
     *
     * @param customerId ID do cliente
     * @return lista de pedidos do cliente
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomerId(String customerId) {
        log.debug("Buscando pedidos do cliente: {}", customerId);
        return orderRepository.findByCustomerId(customerId);
    }

    /**
     * Cria um novo pedido
     *
     * @param request dados do novo pedido
     * @return pedido criado
     */
    public Order createOrder(CreateOrderRequest request) {
        log.info("Criando novo pedido para cliente: {}", request.getCustomerId());

        // Validar e reservar produtos
        BigDecimal subtotal = BigDecimal.ZERO;
        Order order = new Order();

        // Preencher dados de entrega
        order.setCustomerId(request.getCustomerId());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setCustomerName(request.getCustomerName());
        order.setShippingAddressStreet(request.getShippingAddressStreet());
        order.setShippingAddressNumber(request.getShippingAddressNumber());
        order.setShippingAddressComplement(request.getShippingAddressComplement());
        order.setShippingAddressCity(request.getShippingAddressCity());
        order.setShippingAddressState(request.getShippingAddressState());
        order.setShippingAddressZipCode(request.getShippingAddressZipCode());
        order.setShippingAddressCountry(request.getShippingAddressCountry());
        order.setShippingCost(request.getShippingCost() != null ? request.getShippingCost() : BigDecimal.ZERO);
        order.setDiscountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING);

        // Processar itens
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getProductById(itemRequest.getProductId());

            // Validar estoque disponível
            if (!product.hasAvailableQuantity(itemRequest.getQuantity())) {
                throw new IllegalArgumentException("Estoque insuficiente para produto: " + product.getName());
            }

            // Criar item de pedido
            OrderItem item = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .productSku(product.getSku())
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(itemRequest.getUnitPrice())
                    .subtotal(itemRequest.getUnitPrice().multiply(new BigDecimal(itemRequest.getQuantity())))
                    .discountAmount(BigDecimal.ZERO)
                    .taxAmount(BigDecimal.ZERO)
                    .build();

            order.addItem(item);
            subtotal = subtotal.add(item.getSubtotal());

            // Reservar quantidade do produto
            productService.reserveQuantity(product.getId(), itemRequest.getQuantity());
        }

        // Calcular total
        order.setSubtotal(subtotal);
        order.setTotalAmount(order.calculateTotal());

        // Salvar pedido
        Order savedOrder = orderRepository.save(order);
        log.info("Pedido criado com sucesso. ID: {}, Total: {}", savedOrder.getId(), savedOrder.getTotalAmount());

        // Enfileirar evento de criação do pedido
        try {
            sqsProducerService.sendOrderCreated(savedOrder.getId());
        } catch (Exception e) {
            log.error("Erro ao enfileirar evento de criação do pedido", e);
        }

        return savedOrder;
    }

    /**
     * Confirma um pedido (muda status para CONFIRMED)
     *
     * @param orderId ID do pedido
     * @return pedido confirmado
     */
    public Order confirmOrder(Long orderId) {
        log.info("Confirmando pedido ID: {}", orderId);

        Order order = getOrderById(orderId);
        order.confirm();

        Order updatedOrder = orderRepository.save(order);
        log.info("Pedido confirmado. ID: {}", updatedOrder.getId());

        return updatedOrder;
    }

    /**
     * Marca um pedido como enviado
     *
     * @param orderId ID do pedido
     * @param trackingNumber número de rastreamento
     * @return pedido atualizado
     */
    public Order shipOrder(Long orderId, String trackingNumber) {
        log.info("Marcando pedido ID: {} como enviado. Rastreamento: {}", orderId, trackingNumber);

        Order order = getOrderById(orderId);
        order.markAsShipped(trackingNumber);

        Order updatedOrder = orderRepository.save(order);
        log.info("Pedido enviado. ID: {}", updatedOrder.getId());

        return updatedOrder;
    }

    /**
     * Marca um pedido como entregue
     *
     * @param orderId ID do pedido
     * @return pedido atualizado
     */
    public Order deliverOrder(Long orderId) {
        log.info("Marcando pedido ID: {} como entregue", orderId);

        Order order = getOrderById(orderId);
        order.markAsDelivered();

        Order updatedOrder = orderRepository.save(order);
        log.info("Pedido entregue. ID: {}", updatedOrder.getId());

        return updatedOrder;
    }

    /**
     * Cancela um pedido
     *
     * @param orderId ID do pedido
     * @param reason motivo do cancelamento
     * @return pedido cancelado
     */
    public Order cancelOrder(Long orderId, String reason) {
        log.info("Cancelando pedido ID: {}. Motivo: {}", orderId, reason);

        Order order = getOrderById(orderId);

        // Liberar quantidades reservadas
        for (OrderItem item : order.getItems()) {
            productService.releaseReservedQuantity(item.getProductId(), item.getQuantity());
        }

        order.cancel(reason);
        Order updatedOrder = orderRepository.save(order);
        log.info("Pedido cancelado. ID: {}", updatedOrder.getId());

        return updatedOrder;
    }

    /**
     * Obtém pedidos pendentes de processamento
     *
     * @return lista de pedidos pendentes
     */
    @Transactional(readOnly = true)
    public List<Order> getPendingOrders() {
        log.debug("Buscando pedidos pendentes");
        return orderRepository.findPendingOrders();
    }

    /**
     * Obtém contagem de pedidos por status
     *
     * @param status status a contar
     * @return quantidade de pedidos com esse status
     */
    @Transactional(readOnly = true)
    public Long countOrdersByStatus(OrderStatus status) {
        log.debug("Contando pedidos com status: {}", status);
        return orderRepository.countByStatus(status);
    }
}
