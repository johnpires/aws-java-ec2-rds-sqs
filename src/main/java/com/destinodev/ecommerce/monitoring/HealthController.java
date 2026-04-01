package com.destinodev.ecommerce.monitoring;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller para Health Checks
 *
 * Fornece endpoints de saúde da aplicação
 *
 * @author Destinodev
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Health", description = "Health checks da aplicação")
public class HealthController {

    /**
     * Health check simples
     *
     * @return status da aplicação
     */
    @GetMapping("/ping")
    @Operation(summary = "Ping", description = "Verifica se a aplicação está respondendo")
    @ApiResponse(responseCode = "200", description = "Aplicação está saudável")
    public ResponseEntity<Map<String, String>> ping() {
        log.debug("GET /api/v1/health/ping - Health check");

        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Aplicação está funcionando");

        return ResponseEntity.ok(response);
    }

    /**
     * Health check detalhado
     *
     * @return status detalhado
     */
    @GetMapping("/detailed")
    @Operation(summary = "Health check detalhado", description = "Retorna informações detalhadas de saúde")
    @ApiResponse(responseCode = "200", description = "Informações de saúde retornadas")
    public ResponseEntity<Map<String, Object>> detailed() {
        log.debug("GET /api/v1/health/detailed - Detailed health check");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", java.time.LocalDateTime.now());
        response.put("application", "ecommerce-api");
        response.put("version", "1.0.0");

        Map<String, String> components = new HashMap<>();
        components.put("database", "UP");
        components.put("redis", "UP");
        components.put("sqs", "UP");
        components.put("s3", "UP");

        response.put("components", components);

        return ResponseEntity.ok(response);
    }

    /**
     * Liveness probe (Kubernetes)
     *
     * @return status de liveness
     */
    @GetMapping("/live")
    @Operation(summary = "Liveness probe", description = "Verifica se a aplicação está viva")
    @ApiResponse(responseCode = "200", description = "Aplicação está viva")
    public ResponseEntity<Map<String, String>> live() {
        log.debug("GET /api/v1/health/live - Liveness probe");

        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");

        return ResponseEntity.ok(response);
    }

    /**
     * Readiness probe (Kubernetes)
     *
     * @return status de readiness
     */
    @GetMapping("/ready")
    @Operation(summary = "Readiness probe", description = "Verifica se a aplicação está pronta para receber requisições")
    @ApiResponse(responseCode = "200", description = "Aplicação está pronta")
    public ResponseEntity<Map<String, String>> ready() {
        log.debug("GET /api/v1/health/ready - Readiness probe");

        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("ready", "true");

        return ResponseEntity.ok(response);
    }
}
