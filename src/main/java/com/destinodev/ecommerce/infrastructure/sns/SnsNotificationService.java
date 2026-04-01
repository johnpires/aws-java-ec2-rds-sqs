package com.destinodev.ecommerce.infrastructure.sns;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * Serviço de Notificações SNS
 *
 * Publica eventos e notificações em tópicos SNS
 * Implementa padrões de resiliência
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SnsNotificationService {

    private final SnsClient snsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sns.topic-order-created:}")
    private String orderCreatedTopicArn;

    @Value("${aws.sns.topic-payment-processed:}")
    private String paymentProcessedTopicArn;

    /**
     * Publica notificação de pedido criado
     *
     * @param orderId ID do pedido
     * @param customerEmail email do cliente
     * @param totalAmount valor total do pedido
     */
    @CircuitBreaker(name = "snsService", fallbackMethod = "fallbackPublish")
    @Retry(name = "snsService")
    public void publishOrderCreated(Long orderId, String customerEmail, String totalAmount) {
        log.info("Publicando notificação de pedido criado. ID: {}", orderId);

        Map<String, Object> message = new HashMap<>();
        message.put("orderId", orderId);
        message.put("customerEmail", customerEmail);
        message.put("totalAmount", totalAmount);
        message.put("eventType", "ORDER_CREATED");

        publishToTopic(orderCreatedTopicArn, message, "Novo Pedido Criado");
    }

    /**
     * Publica notificação de pagamento processado
     *
     * @param paymentId ID do pagamento
     * @param orderId ID do pedido
     * @param status status do pagamento
     */
    @CircuitBreaker(name = "snsService", fallbackMethod = "fallbackPublish")
    @Retry(name = "snsService")
    public void publishPaymentProcessed(Long paymentId, Long orderId, String status) {
        log.info("Publicando notificação de pagamento processado. ID: {}, Status: {}", paymentId, status);

        Map<String, Object> message = new HashMap<>();
        message.put("paymentId", paymentId);
        message.put("orderId", orderId);
        message.put("status", status);
        message.put("eventType", "PAYMENT_PROCESSED");

        publishToTopic(paymentProcessedTopicArn, message, "Pagamento Processado - " + status);
    }

    /**
     * Publica mensagem genérica em tópico SNS
     *
     * @param topicArn ARN do tópico
     * @param message conteúdo da mensagem
     * @param subject assunto da mensagem
     */
    private void publishToTopic(String topicArn, Map<String, Object> message, String subject) {
        if (topicArn == null || topicArn.isEmpty()) {
            log.warn("TopicArn não configurado. Mensagem não será publicada");
            return;
        }

        try {
            String messageBody = objectMapper.writeValueAsString(message);

            PublishRequest request = PublishRequest.builder()
                    .topicArn(topicArn)
                    .message(messageBody)
                    .subject(subject)
                    .build();

            PublishResponse response = snsClient.publish(request);

            log.debug("Mensagem publicada com sucesso. MessageId: {}, TopicArn: {}",
                    response.messageId(), topicArn);
        } catch (Exception e) {
            log.error("Erro ao publicar mensagem em SNS", e);
            throw new RuntimeException("Erro ao publicar mensagem em SNS", e);
        }
    }

    /**
     * Fallback em caso de falha
     *
     * @param topicArn ARN do tópico
     * @param message mensagem que falhou
     * @param subject assunto
     * @param exception exceção
     */
    public void fallbackPublish(String topicArn, Map<String, Object> message, String subject, Exception exception) {
        log.error("Fallback ativado para publicação em SNS. TopicArn: {}. Erro: {}", topicArn, exception.getMessage());
        // Em produção, armazenar em banco de dados para reprocessamento
    }
}
