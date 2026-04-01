package com.destinodev.ecommerce.infrastructure.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Serviço de Cache Redis
 *
 * Fornece operações de cache distribuído com Redis
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RedisCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Armazena valor em cache
     *
     * @param key chave do cache
     * @param value valor a armazenar
     * @param timeoutMinutes tempo de expiração em minutos
     */
    public void set(String key, Object value, long timeoutMinutes) {
        try {
            redisTemplate.opsForValue().set(key, value, timeoutMinutes, TimeUnit.MINUTES);
            log.debug("Valor armazenado em cache. Key: {}, TTL: {} min", key, timeoutMinutes);
        } catch (Exception e) {
            log.error("Erro ao armazenar valor em cache", e);
        }
    }

    /**
     * Armazena valor em cache com TTL padrão (10 minutos)
     *
     * @param key chave do cache
     * @param value valor a armazenar
     */
    public void set(String key, Object value) {
        set(key, value, 10);
    }

    /**
     * Obtém valor do cache
     *
     * @param key chave do cache
     * @return valor armazenado ou null
     */
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                log.debug("Valor obtido do cache. Key: {}", key);
            } else {
                log.debug("Valor não encontrado em cache. Key: {}", key);
            }
            return value;
        } catch (Exception e) {
            log.error("Erro ao obter valor do cache", e);
            return null;
        }
    }

    /**
     * Obtém valor do cache com type casting
     *
     * @param key chave do cache
     * @param type classe de destino
     * @return valor convertido ou null
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        try {
            Object value = get(key);
            if (value != null && type.isInstance(value)) {
                return (T) value;
            }
            return null;
        } catch (Exception e) {
            log.error("Erro ao obter e converter valor do cache", e);
            return null;
        }
    }

    /**
     * Remove valor do cache
     *
     * @param key chave do cache
     * @return true se foi deletado
     */
    public Boolean delete(String key) {
        try {
            Boolean deleted = redisTemplate.delete(key);
            if (Boolean.TRUE.equals(deleted)) {
                log.debug("Valor deletado do cache. Key: {}", key);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Erro ao deletar valor do cache", e);
            return false;
        }
    }

    /**
     * Verifica se chave existe em cache
     *
     * @param key chave do cache
     * @return true se existe
     */
    public Boolean hasKey(String key) {
        try {
            Boolean hasKey = redisTemplate.hasKey(key);
            log.debug("Verificação de chave em cache. Key: {}, Existe: {}", key, hasKey);
            return hasKey;
        } catch (Exception e) {
            log.error("Erro ao verificar chave em cache", e);
            return false;
        }
    }

    /**
     * Limpa todo o cache
     */
    public void flushAll() {
        try {
            redisTemplate.getConnectionFactory()
                    .getConnection()
                    .flushAll();
            log.info("Cache completamente limpo");
        } catch (Exception e) {
            log.error("Erro ao limpar cache", e);
        }
    }

    /**
     * Incrementa valor numérico em cache
     *
     * @param key chave do cache
     * @param delta incremento
     * @return novo valor
     */
    public Long increment(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            log.debug("Valor incrementado em cache. Key: {}, Delta: {}, Novo Valor: {}", key, delta, result);
            return result;
        } catch (Exception e) {
            log.error("Erro ao incrementar valor em cache", e);
            return null;
        }
    }

    /**
     * Decrementa valor numérico em cache
     *
     * @param key chave do cache
     * @param delta decremento
     * @return novo valor
     */
    public Long decrement(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            log.debug("Valor decrementado em cache. Key: {}, Delta: {}, Novo Valor: {}", key, delta, result);
            return result;
        } catch (Exception e) {
            log.error("Erro ao decrementar valor em cache", e);
            return null;
        }
    }

    /**
     * Define tempo de expiração para chave
     *
     * @param key chave do cache
     * @param timeoutMinutes tempo em minutos
     * @return true se foi definido
     */
    public Boolean expire(String key, long timeoutMinutes) {
        try {
            Boolean expired = redisTemplate.expire(key, timeoutMinutes, TimeUnit.MINUTES);
            log.debug("Expiração definida para chave. Key: {}, TTL: {} min", key, timeoutMinutes);
            return expired;
        } catch (Exception e) {
            log.error("Erro ao definir expiração para chave", e);
            return false;
        }
    }

    /**
     * Obtém tempo de expiração restante
     *
     * @param key chave do cache
     * @return tempo em segundos, -1 se sem expiração, -2 se não existe
     */
    public Long getExpire(String key) {
        try {
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            log.debug("TTL obtido para chave. Key: {}, TTL: {} seg", key, ttl);
            return ttl;
        } catch (Exception e) {
            log.error("Erro ao obter TTL da chave", e);
            return null;
        }
    }
}
