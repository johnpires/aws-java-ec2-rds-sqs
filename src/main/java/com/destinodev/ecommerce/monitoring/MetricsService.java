package com.destinodev.ecommerce.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Serviço de Métricas e Monitoramento
 *
 * Registra métricas customizadas para CloudWatch
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MetricsService {

    private final MeterRegistry meterRegistry;

    /**
     * Incrementa contador de produtos criados
     */
    public void incrementProductCreated() {
        Counter.builder("products.created.total")
                .description("Total de produtos criados")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: produto criado");
    }

    /**
     * Incrementa contador de pedidos criados
     */
    public void incrementOrderCreated() {
        Counter.builder("orders.created.total")
                .description("Total de pedidos criados")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: pedido criado");
    }

    /**
     * Registra valor de pedido total
     *
     * @param amount valor do pedido
     */
    public void recordOrderTotal(double amount) {
        meterRegistry.gauge("orders.total.amount", amount);
        log.debug("Métrica: valor de pedido registrado - {}", amount);
    }

    /**
     * Incrementa contador de pagamentos processados
     */
    public void incrementPaymentProcessed() {
        Counter.builder("payments.processed.total")
                .description("Total de pagamentos processados")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: pagamento processado");
    }

    /**
     * Incrementa contador de pagamentos com sucesso
     */
    public void incrementPaymentSuccess() {
        Counter.builder("payments.success.total")
                .description("Total de pagamentos bem-sucedidos")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: pagamento bem-sucedido");
    }

    /**
     * Incrementa contador de pagamentos falhados
     */
    public void incrementPaymentFailed() {
        Counter.builder("payments.failed.total")
                .description("Total de pagamentos falhados")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: pagamento falhado");
    }

    /**
     * Registra tempo de processamento de requisição
     *
     * @param endpoint endpoint acessado
     * @param durationMs duração em millisegundos
     */
    public void recordRequestDuration(String endpoint, long durationMs) {
        Timer.builder("http.requests.duration")
                .description("Duração das requisições HTTP")
                .tag("endpoint", endpoint)
                .register(meterRegistry)
                .record(durationMs, java.util.concurrent.TimeUnit.MILLISECONDS);
        log.debug("Métrica: duração de requisição - {} ms para {}", durationMs, endpoint);
    }

    /**
     * Registra número de itens em pedido
     *
     * @param itemCount número de itens
     */
    public void recordOrderItemCount(int itemCount) {
        meterRegistry.gauge("orders.items.count", itemCount);
        log.debug("Métrica: itens em pedido - {}", itemCount);
    }

    /**
     * Incrementa contador de erros
     *
     * @param errorType tipo de erro
     */
    public void incrementError(String errorType) {
        Counter.builder("errors.total")
                .description("Total de erros")
                .tag("type", errorType)
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: erro registrado - {}", errorType);
    }

    /**
     * Incrementa contador de eventos SQS publicados
     */
    public void incrementSqsEventPublished() {
        Counter.builder("sqs.events.published")
                .description("Total de eventos publicados no SQS")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: evento SQS publicado");
    }

    /**
     * Incrementa contador de eventos SQS consumidos
     */
    public void incrementSqsEventConsumed() {
        Counter.builder("sqs.events.consumed")
                .description("Total de eventos consumidos do SQS")
                .register(meterRegistry)
                .increment();
        log.debug("Métrica: evento SQS consumido");
    }

    /**
     * Registra tamanho de cache
     *
     * @param cacheSize tamanho do cache
     */
    public void recordCacheSize(long cacheSize) {
        meterRegistry.gauge("cache.size", cacheSize);
        log.debug("Métrica: tamanho de cache - {}", cacheSize);
    }

    /**
     * Incrementa contador de hits de cache
     */
    public void incrementCacheHit() {
        Counter.builder("cache.hits.total")
                .description("Total de cache hits")
                .register(meterRegistry)
                .increment();
    }

    /**
     * Incrementa contador de misses de cache
     */
    public void incrementCacheMiss() {
        Counter.builder("cache.misses.total")
                .description("Total de cache misses")
                .register(meterRegistry)
                .increment();
    }
}
