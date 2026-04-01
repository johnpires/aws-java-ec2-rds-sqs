package com.destinodev.ecommerce.infrastructure.s3;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;
import java.net.URL;
import java.time.Duration;

/**
 * Serviço de Armazenamento em S3
 *
 * Responsável por upload e download de arquivos no S3
 * Implementa padrões de resiliência
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class S3StorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-products:ecommerce-products}")
    private String productsBucketName;

    @Value("${aws.s3.bucket-invoices:ecommerce-invoices}")
    private String invoicesBucketName;

    @Value("${aws.s3.region:us-east-1}")
    private String region;

    /**
     * Upload de arquivo para S3 (bucket de produtos)
     *
     * @param key identificador único do arquivo
     * @param contentType tipo do conteúdo (ex: image/jpeg)
     * @param fileContent bytes do arquivo
     * @return URL de acesso do arquivo
     */
    @CircuitBreaker(name = "s3Service", fallbackMethod = "fallbackUploadFile")
    @Retry(name = "s3Service")
    public String uploadProductImage(String key, String contentType, byte[] fileContent) {
        log.info("Fazendo upload de imagem de produto. Bucket: {}, Key: {}", productsBucketName, key);

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(productsBucketName)
                    .key(key)
                    .contentType(contentType)
                    .acl(ObjectCannedACL.PUBLIC_READ)
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(fileContent));

            String fileUrl = buildS3Url(productsBucketName, key);
            log.info("Arquivo uploadado com sucesso. URL: {}", fileUrl);

            return fileUrl;
        } catch (S3Exception e) {
            log.error("Erro ao fazer upload de imagem", e);
            throw e;
        }
    }

    /**
     * Upload de arquivo para S3 (bucket de notas fiscais)
     *
     * @param key identificador único do arquivo
     * @param contentType tipo do conteúdo
     * @param fileContent bytes do arquivo
     * @return URL de acesso do arquivo
     */
    @CircuitBreaker(name = "s3Service", fallbackMethod = "fallbackUploadFile")
    @Retry(name = "s3Service")
    public String uploadInvoice(String key, String contentType, byte[] fileContent) {
        log.info("Fazendo upload de nota fiscal. Bucket: {}, Key: {}", invoicesBucketName, key);

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(invoicesBucketName)
                    .key(key)
                    .contentType(contentType)
                    .serverSideEncryption(ServerSideEncryption.AES256)
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(fileContent));

            String fileUrl = buildS3Url(invoicesBucketName, key);
            log.info("Nota fiscal uploadada com sucesso. URL: {}", fileUrl);

            return fileUrl;
        } catch (S3Exception e) {
            log.error("Erro ao fazer upload de nota fiscal", e);
            throw e;
        }
    }

    /**
     * Download de arquivo do S3
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     * @return bytes do arquivo
     */
    @CircuitBreaker(name = "s3Service", fallbackMethod = "fallbackDownloadFile")
    @Retry(name = "s3Service")
    public byte[] downloadFile(String bucketName, String key) {
        log.info("Fazendo download de arquivo. Bucket: {}, Key: {}", bucketName, key);

        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            return s3Client.getObject(request).readAllBytes();
        } catch (S3Exception e) {
            log.error("Erro ao fazer download de arquivo", e);
            throw e;
        } catch (Exception e) {
            log.error("Erro ao ler arquivo do S3", e);
            throw new RuntimeException("Erro ao ler arquivo", e);
        }
    }

    /**
     * Deleta arquivo do S3
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     */
    @CircuitBreaker(name = "s3Service", fallbackMethod = "fallbackDeleteFile")
    @Retry(name = "s3Service")
    public void deleteFile(String bucketName, String key) {
        log.info("Deletando arquivo. Bucket: {}, Key: {}", bucketName, key);

        try {
            DeleteObjectRequest request = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(request);
            log.info("Arquivo deletado com sucesso. Key: {}", key);
        } catch (S3Exception e) {
            log.error("Erro ao deletar arquivo", e);
            throw e;
        }
    }

    /**
     * Gera URL pré-assinada para acesso temporário
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     * @param durationMinutes duração em minutos
     * @return URL pré-assinada
     */
    public String generatePresignedUrl(String bucketName, String key, int durationMinutes) {
        log.info("Gerando URL pré-assinada. Bucket: {}, Key: {}, Duração: {} min", bucketName, key, durationMinutes);

        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            // Nota: em produção, seria necessário usar presigner real do AWS SDK
            // Por enquanto, retornar URL simples
            return buildS3Url(bucketName, key);
        } catch (Exception e) {
            log.error("Erro ao gerar URL pré-assinada", e);
            throw new RuntimeException("Erro ao gerar URL pré-assinada", e);
        }
    }

    /**
     * Verifica se arquivo existe
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     * @return true se existe
     */
    public boolean fileExists(String bucketName, String key) {
        log.debug("Verificando existência de arquivo. Bucket: {}, Key: {}", bucketName, key);

        try {
            HeadObjectRequest request = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.headObject(request);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            log.error("Erro ao verificar existência de arquivo", e);
            throw e;
        }
    }

    /**
     * Constrói URL do arquivo no S3
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     * @return URL do arquivo
     */
    private String buildS3Url(String bucketName, String key) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
    }

    /**
     * Fallback para upload em caso de falha
     *
     * @param key identificador do arquivo
     * @param contentType tipo do conteúdo
     * @param fileContent bytes do arquivo
     * @param exception exceção
     * @return URL simulada
     */
    public String fallbackUploadFile(String key, String contentType, byte[] fileContent, Exception exception) {
        log.warn("Fallback ativado para upload. Key: {}. Erro: {}", key, exception.getMessage());
        // Em produção, armazenar localmente ou em banco de dados para processamento posterior
        return "fallback://" + key;
    }

    /**
     * Fallback para download em caso de falha
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     * @param exception exceção
     * @return array vazio
     */
    public byte[] fallbackDownloadFile(String bucketName, String key, Exception exception) {
        log.warn("Fallback ativado para download. Key: {}. Erro: {}", key, exception.getMessage());
        return new byte[0];
    }

    /**
     * Fallback para delete em caso de falha
     *
     * @param bucketName nome do bucket
     * @param key identificador do arquivo
     * @param exception exceção
     */
    public void fallbackDeleteFile(String bucketName, String key, Exception exception) {
        log.warn("Fallback ativado para delete. Key: {}. Erro: {}", key, exception.getMessage());
    }
}
