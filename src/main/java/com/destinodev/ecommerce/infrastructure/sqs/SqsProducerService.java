package com.destinodev.ecommerce.infrastructure.sqs;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Serviço Produtor de Mensagens SQS
 *
 * Enfileira eventos para processamento assíncrono
 * Implementa padrões de resiliência
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SqsProducerService {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.queue-order-events:order-events}")
    private String orderEventsQueueName;

    @Value("${aws.sqs.queue-payment-events:payment-events}")
    private String paymentEventsQueueName;

    @Value("${aws.sqs.queue-notification-events:notification-events}")
    private String notificationEventsQueueName;

    /**
     * Enfileira evento de criação de pedido
     *
     * @param orderId ID do pedido criado
     */
    @CircuitBreaker(name = "sqsService", fallbackMethod = "fallbackSendMessage")
    @Retry(name = "sqsService")
    public void sendOrderCreated(Long orderId) {
        log.info("Enfileirando evento de criação de pedido. ID: {}", orderId);

        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ORDER_CREATED");
        event.put("orderId", orderId);
        event.put("timestamp", LocalDateTime.now());

        sendMessage(orderEventsQueueName, event);
    }

    /**
     * Enfileira evento de confirmação de pedido
     *
     * @param orderId ID do pedido confirmado
     */
    @CircuitBreaker(name = "sqsService", fallbackMethod = "fallbackSendMessage")
    @Retry(name = "sqsService")
    public void sendOrderConfirmed(Long orderId) {
        log.info("Enfileirando evento de confirmação de pedido. ID: {}", orderId);

        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ORDER_CONFIRMED");
        event.put("orderId", orderId);
        event.put("timestamp", LocalDateTime.now());

        sendMessage(orderEventsQueueName, event);
    }

    /**
     * Enfileira evento de processamento de pagamento
     *
     * @param paymentId ID do pagamento
     * @param status status do pagamento
     */
    @CircuitBreaker(name = "sqsService", fallbackMethod = "fallbackSendMessage")
    @Retry(name = "sqsService")
    public void sendPaymentProcessed(Long paymentId, Object status) {
        log.info("Enfileirando evento de pagamento processado. ID: {}, Status: {}", paymentId, status);

        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "PAYMENT_PROCESSED");
        event.put("paymentId", paymentId);
        event.put("status", status.toString());
        event.put("timestamp", LocalDateTime.now());

        sendMessage(paymentEventsQueueName, event);
    }

    /**
     * Enfileira evento de notificação
     *
     * @param notification dados da notificação
     */
    @CircuitBreaker(name = "sqsService", fallbackMethod = "fallbackSendMessage")
    @Retry(name = "sqsService")
    public void sendNotification(Map<String, Object> notification) {
        log.info("Enfileirando evento de notificação");

        notification.put("timestamp", LocalDateTime.now());
        sendMessage(notificationEventsQueueName, notification);
    }

    /**
     * Envia mensagem para fila SQS
     *
     * @param queueName nome da fila
     * @param message mensagem em formato de mapa
     */
    private void sendMessage(String queueName, Map<String, Object> message) {
        try {
            // Converter para JSON
            String messageBody = objectMapper.writeValueAsString(message);

            // Construir request
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(getQueueUrl(queueName))
                    .messageBody(messageBody)
                    .build();

            // Enviar para SQS
            SendMessageResponse response = sqsClient.sendMessage(request);

            log.debug("Mensagem enfileirada com sucesso. MessageId: {}, QueueName: {}",
                    response.messageId(), queueName);
        } catch (Exception e) {
            log.error("Erro ao enfileirar mensagem na fila: {}", queueName, e);
            throw new RuntimeException("Erro ao enfileirar mensagem", e);
        }
    }

    /**
     * Obtém URL da fila SQS
     * Em produção, isso seria obtido do AWS ou de cache
     *
     * @param queueName nome da fila
     * @return URL da fila
     */
    private String getQueueUrl(String queueName) {
        // Construir URL local (LocalStack)
        return "http://localhost:4566/000000000000/" + queueName;
        // Em produção: aws-sqs.<region>.amazonaws.com/<account-id>/<queue-name>
    }

    /**
     * Fallback em caso de falha
     *
     * @param queueName nome da fila
     * @param message mensagem que falhou
     * @param exception exceção
     */
    public void fallbackSendMessage(String queueName, Map<String, Object> message, Exception exception) {
        log.error("Fallback ativado para fila: {}. Erro: {}", queueName, exception.getMessage());
        // Em produção, armazenar em banco de dados para reprocessamento
    }
}
