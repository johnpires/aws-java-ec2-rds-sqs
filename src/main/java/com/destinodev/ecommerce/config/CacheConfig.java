package com.destinodev.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serialization.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serialization.RedisSerializationContext;
import org.springframework.data.redis.serialization.StringRedisSerializer;

import java.time.Duration;

/**
 * Configuração do Cache Redis
 *
 * Define as estratégias de caching distribuído utilizando Redis:
 * - Serialização JSON para compatibilidade
 * - TTL (Time To Live) padrão de 10 minutos
 * - Namespaces de cache para diferentes entidades
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Configuration
public class CacheConfig {

    /**
     * Configuração do RedisCacheManager
     * Customiza comportamento de cache Redis
     *
     * @param connectionFactory factory de conexão Redis
     * @return gerenciador de cache Redis
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // Configuração padrão para todos os caches
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration
                .defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))  // TTL padrão de 10 minutos
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();  // Não cachear valores null

        return RedisCacheManager.create(
                RedisCacheManager.RedisCacheManagerBuilder
                        .fromConnectionFactory(connectionFactory)
                        .cacheDefaults(defaultConfig)
                        // Configurações específicas por cache
                        .withCacheConfiguration("products",
                                RedisCacheConfiguration.defaultCacheConfig()
                                        .entryTtl(Duration.ofMinutes(30))
                                        .serializeKeysWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(new StringRedisSerializer()))
                                        .serializeValuesWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(new GenericJackson2JsonRedisSerializer())))
                        .withCacheConfiguration("orders",
                                RedisCacheConfiguration.defaultCacheConfig()
                                        .entryTtl(Duration.ofMinutes(15))
                                        .serializeKeysWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(new StringRedisSerializer()))
                                        .serializeValuesWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(new GenericJackson2JsonRedisSerializer())))
                        .withCacheConfiguration("payments",
                                RedisCacheConfiguration.defaultCacheConfig()
                                        .entryTtl(Duration.ofMinutes(5))
                                        .serializeKeysWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(new StringRedisSerializer()))
                                        .serializeValuesWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(new GenericJackson2JsonRedisSerializer())))
                        .build()
        );
    }
}
