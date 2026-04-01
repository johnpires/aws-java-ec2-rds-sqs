package com.destinodev.ecommerce.domain.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para Pedidos
 *
 * Endpoints protegidos para gerenciamento de pedidos
 *
 * Base: /api/v1/orders
 *
 * @author Destinodev
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Orders", description = "Gerenciamento de Pedidos")
public class OrderController {

    private final OrderService orderService;

    /**
     * Lista todos os pedidos com paginação
     *
     * @param pageable configuração de paginação
     * @return página com pedidos
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar todos os pedidos", description = "Retorna lista paginada de todos os pedidos")
    @ApiResponse(responseCode = "200", description = "Pedidos retornados com sucesso")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @Parameter(description = "Configuração de paginação") Pageable pageable) {
        log.debug("GET /api/v1/orders - Listando todos os pedidos");

        Page<Order> orders = orderService.getAllOrders(pageable);
        Page<OrderDTO> dtos = orders.map(this::mapToDTO);

        return ResponseEntity.ok(dtos);
    }

    /**
     * Obtém um pedido específico por ID
     *
     * @param id identificador do pedido
     * @return pedido encontrado
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obter pedido por ID", description = "Retorna os detalhes de um pedido específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado")
    })
    public ResponseEntity<OrderDTO> getOrderById(
            @PathVariable @Parameter(description = "ID do pedido") Long id) {
        log.debug("GET /api/v1/orders/{} - Obtendo pedido", id);

        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(mapToDTO(order));
    }

    /**
     * Obtém pedidos de um cliente
     *
     * @param customerId ID do cliente
     * @return lista de pedidos do cliente
     */
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obter pedidos do cliente", description = "Retorna todos os pedidos de um cliente")
    @ApiResponse(responseCode = "200", description = "Pedidos retornados")
    public ResponseEntity<List<OrderDTO>> getOrdersByCustomerId(
            @PathVariable @Parameter(description = "ID do cliente") String customerId) {
        log.debug("GET /api/v1/orders/customer/{} - Obtendo pedidos do cliente", customerId);

        List<OrderDTO> orders = orderService.getOrdersByCustomerId(customerId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(orders);
    }

    /**
     * Cria um novo pedido
     *
     * @param request dados do novo pedido
     * @return pedido criado
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Criar novo pedido", description = "Cria um novo pedido no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Estoque insuficiente")
    })
    public ResponseEntity<OrderDTO> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/v1/orders - Criando novo pedido");

        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(order));
    }

    /**
     * Confirma um pedido
     *
     * @param orderId ID do pedido
     * @return pedido confirmado
     */
    @PatchMapping("/{orderId}/confirm")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Confirmar pedido", description = "Confirma um pedido pendente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido confirmado"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado")
    })
    public ResponseEntity<OrderDTO> confirmOrder(
            @PathVariable @Parameter(description = "ID do pedido") Long orderId) {
        log.info("PATCH /api/v1/orders/{}/confirm - Confirmando pedido", orderId);

        Order order = orderService.confirmOrder(orderId);
        return ResponseEntity.ok(mapToDTO(order));
    }

    /**
     * Marca um pedido como enviado
     *
     * @param orderId ID do pedido
     * @param trackingNumber número de rastreamento
     * @return pedido atualizado
     */
    @PatchMapping("/{orderId}/ship")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Marcar pedido como enviado", description = "Marca um pedido como enviado")
    @ApiResponse(responseCode = "200", description = "Pedido marcado como enviado")
    public ResponseEntity<OrderDTO> shipOrder(
            @PathVariable @Parameter(description = "ID do pedido") Long orderId,
            @RequestParam @Parameter(description = "Número de rastreamento") String trackingNumber) {
        log.info("PATCH /api/v1/orders/{}/ship - Marcando pedido como enviado", orderId);

        Order order = orderService.shipOrder(orderId, trackingNumber);
        return ResponseEntity.ok(mapToDTO(order));
    }

    /**
     * Marca um pedido como entregue
     *
     * @param orderId ID do pedido
     * @return pedido atualizado
     */
    @PatchMapping("/{orderId}/deliver")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Marcar pedido como entregue", description = "Marca um pedido como entregue")
    @ApiResponse(responseCode = "200", description = "Pedido marcado como entregue")
    public ResponseEntity<OrderDTO> deliverOrder(
            @PathVariable @Parameter(description = "ID do pedido") Long orderId) {
        log.info("PATCH /api/v1/orders/{}/deliver - Marcando pedido como entregue", orderId);

        Order order = orderService.deliverOrder(orderId);
        return ResponseEntity.ok(mapToDTO(order));
    }

    /**
     * Cancela um pedido
     *
     * @param orderId ID do pedido
     * @param reason motivo do cancelamento
     * @return pedido cancelado
     */
    @PatchMapping("/{orderId}/cancel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cancelar pedido", description = "Cancela um pedido existente")
    @ApiResponse(responseCode = "200", description = "Pedido cancelado")
    public ResponseEntity<OrderDTO> cancelOrder(
            @PathVariable @Parameter(description = "ID do pedido") Long orderId,
            @RequestParam @Parameter(description = "Motivo do cancelamento") String reason) {
        log.info("PATCH /api/v1/orders/{}/cancel - Cancelando pedido", orderId);

        Order order = orderService.cancelOrder(orderId, reason);
        return ResponseEntity.ok(mapToDTO(order));
    }

    /**
     * Mapeia entidade Order para DTO
     *
     * @param order entidade de pedido
     * @return DTO do pedido
     */
    private OrderDTO mapToDTO(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .customerEmail(order.getCustomerEmail())
                .customerName(order.getCustomerName())
                .subtotal(order.getSubtotal())
                .shippingCost(order.getShippingCost())
                .taxAmount(order.getTaxAmount())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .trackingNumber(order.getTrackingNumber())
                .items(order.getItems().stream()
                        .map(this::mapItemToDTO)
                        .collect(Collectors.toList()))
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .shippedAt(order.getShippedAt())
                .deliveredAt(order.getDeliveredAt())
                .build();
    }

    /**
     * Mapeia OrderItem para DTO
     *
     * @param item item de pedido
     * @return DTO do item
     */
    private OrderDTO.OrderItemDTO mapItemToDTO(OrderItem item) {
        return OrderDTO.OrderItemDTO.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productSku(item.getProductSku())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .discountAmount(item.getDiscountAmount())
                .taxAmount(item.getTaxAmount())
                .build();
    }
}
