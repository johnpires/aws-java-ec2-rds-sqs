package com.destinodev.ecommerce.infrastructure.sqs;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import java.util.List;
import java.util.Map;

/**
 * Serviço Consumidor de Mensagens SQS
 *
 * Processa eventos da fila SQS
 * Executa em intervalos regulares
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SqsConsumerService {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.queue-order-events:order-events}")
    private String orderEventsQueueName;

    @Value("${aws.sqs.queue-payment-events:payment-events}")
    private String paymentEventsQueueName;

    @Value("${aws.sqs.wait-time:20}")
    private Integer waitTime;

    /**
     * Processa mensagens da fila de pedidos
     * Executado a cada 60 segundos
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 5000)
    public void consumeOrderEvents() {
        log.debug("Consumindo mensagens da fila de pedidos");

        try {
            List<Message> messages = receiveMessages(orderEventsQueueName, 10);

            for (Message message : messages) {
                try {
                    processOrderEvent(message);
                    deleteMessage(orderEventsQueueName, message.receiptHandle());
                } catch (Exception e) {
                    log.error("Erro ao processar mensagem de pedido", e);
                    // Mensagem voltará para fila após timeout de visibilidade
                }
            }
        } catch (Exception e) {
            log.error("Erro ao consumir mensagens de pedidos", e);
        }
    }

    /**
     * Processa mensagens da fila de pagamentos
     * Executado a cada 60 segundos
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 5000)
    public void consumePaymentEvents() {
        log.debug("Consumindo mensagens da fila de pagamentos");

        try {
            List<Message> messages = receiveMessages(paymentEventsQueueName, 10);

            for (Message message : messages) {
                try {
                    processPaymentEvent(message);
                    deleteMessage(paymentEventsQueueName, message.receiptHandle());
                } catch (Exception e) {
                    log.error("Erro ao processar mensagem de pagamento", e);
                    // Mensagem voltará para fila após timeout de visibilidade
                }
            }
        } catch (Exception e) {
            log.error("Erro ao consumir mensagens de pagamentos", e);
        }
    }

    /**
     * Processa evento de pedido
     *
     * @param message mensagem SQS
     */
    private void processOrderEvent(Message message) {
        try {
            Map<String, Object> event = objectMapper.readValue(
                    message.body(),
                    com.fasterxml.jackson.databind.type.TypeFactory.defaultInstance()
                            .constructMapType(Map.class, String.class, Object.class)
            );

            String eventType = (String) event.get("eventType");
            Long orderId = Long.valueOf(event.get("orderId").toString());

            log.info("Processando evento de pedido. Tipo: {}, ID: {}", eventType, orderId);

            switch (eventType) {
                case "ORDER_CREATED":
                    handleOrderCreated(orderId);
                    break;
                case "ORDER_CONFIRMED":
                    handleOrderConfirmed(orderId);
                    break;
                default:
                    log.warn("Tipo de evento desconhecido: {}", eventType);
            }
        } catch (Exception e) {
            log.error("Erro ao processar evento de pedido", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Processa evento de pagamento
     *
     * @param message mensagem SQS
     */
    private void processPaymentEvent(Message message) {
        try {
            Map<String, Object> event = objectMapper.readValue(
                    message.body(),
                    com.fasterxml.jackson.databind.type.TypeFactory.defaultInstance()
                            .constructMapType(Map.class, String.class, Object.class)
            );

            String eventType = (String) event.get("eventType");
            Long paymentId = Long.valueOf(event.get("paymentId").toString());
            String status = (String) event.get("status");

            log.info("Processando evento de pagamento. Tipo: {}, ID: {}, Status: {}", eventType, paymentId, status);

            if ("PAYMENT_PROCESSED".equals(eventType)) {
                handlePaymentProcessed(paymentId, status);
            }
        } catch (Exception e) {
            log.error("Erro ao processar evento de pagamento", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Handler para pedido criado
     *
     * @param orderId ID do pedido
     */
    private void handleOrderCreated(Long orderId) {
        log.info("Manipulando evento ORDER_CREATED para pedido: {}", orderId);
        // Aqui seria implementada a lógica de negócio
        // Ex: enviar notificação ao cliente, preparar envio, etc
    }

    /**
     * Handler para pedido confirmado
     *
     * @param orderId ID do pedido
     */
    private void handleOrderConfirmed(Long orderId) {
        log.info("Manipulando evento ORDER_CONFIRMED para pedido: {}", orderId);
        // Aqui seria implementada a lógica de negócio
    }

    /**
     * Handler para pagamento processado
     *
     * @param paymentId ID do pagamento
     * @param status status do pagamento
     */
    private void handlePaymentProcessed(Long paymentId, String status) {
        log.info("Manipulando evento PAYMENT_PROCESSED. ID: {}, Status: {}", paymentId, status);
        // Aqui seria implementada a lógica de negócio
        // Ex: atualizar pedido, gerar nota fiscal, etc
    }

    /**
     * Recebe mensagens da fila
     *
     * @param queueName nome da fila
     * @param maxMessages máximo de mensagens
     * @return lista de mensagens
     */
    private List<Message> receiveMessages(String queueName, Integer maxMessages) {
        ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                .queueUrl(getQueueUrl(queueName))
                .maxNumberOfMessages(maxMessages)
                .waitTimeSeconds(waitTime)
                .attributeNames("All")
                .messageAttributeNames("All")
                .build();

        ReceiveMessageResponse response = sqsClient.receiveMessage(request);
        return response.messages() != null ? response.messages() : List.of();
    }

    /**
     * Deleta mensagem processada da fila
     *
     * @param queueName nome da fila
     * @param receiptHandle identificador de recebimento
     */
    private void deleteMessage(String queueName, String receiptHandle) {
        DeleteMessageRequest request = DeleteMessageRequest.builder()
                .queueUrl(getQueueUrl(queueName))
                .receiptHandle(receiptHandle)
                .build();

        sqsClient.deleteMessage(request);
        log.debug("Mensagem deletada da fila: {}", queueName);
    }

    /**
     * Obtém URL da fila SQS
     *
     * @param queueName nome da fila
     * @return URL da fila
     */
    private String getQueueUrl(String queueName) {
        return "http://localhost:4566/000000000000/" + queueName;
    }
}
