package com.destinodev.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.elasticache.ElastiCacheClient;
import software.amazon.awssdk.services.rds.RdsClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;

/**
 * Configuração dos clientes AWS SDK v2
 *
 * Define beans para todos os serviços AWS utilizados na aplicação:
 * - SQS (Simple Queue Service) - Filas de mensagens
 * - S3 (Simple Storage Service) - Armazenamento de objetos
 * - SNS (Simple Notification Service) - Notificações e pub/sub
 * - CloudWatch - Monitoramento e logs
 * - RDS - Banco de dados relacional
 * - EC2 - Instâncias de computação
 * - ElastiCache - Cache distribuído
 *
 * @author Destinodev
 * @version 1.0.0
 */
@Configuration
public class AwsConfig {

    @Value("${aws.region:us-east-1}")
    private String awsRegion;

    @Value("${aws.access-key-id:}")
    private String accessKeyId;

    @Value("${aws.secret-access-key:}")
    private String secretAccessKey;

    @Value("${aws.sqs.endpoint-override:}")
    private String sqsEndpointOverride;

    @Value("${aws.s3.endpoint-override:}")
    private String s3EndpointOverride;

    @Value("${aws.sns.endpoint-override:}")
    private String snsEndpointOverride;

    /**
     * Bean para cliente SQS (Simple Queue Service)
     * Usado para enviar e receber mensagens em filas
     *
     * @return cliente SQS configurado
     */
    @Bean
    public SqsClient sqsClient() {
        var builder = SqsClient.builder()
                .region(Region.of(awsRegion));

        // Suporte para endpoints customizados (LocalStack em desenvolvimento)
        if (sqsEndpointOverride != null && !sqsEndpointOverride.isEmpty()) {
            builder.endpointOverride(URI.create(sqsEndpointOverride));
        }

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }

    /**
     * Bean para cliente S3 (Simple Storage Service)
     * Usado para upload e download de arquivos
     *
     * @return cliente S3 configurado
     */
    @Bean
    public S3Client s3Client() {
        var builder = S3Client.builder()
                .region(Region.of(awsRegion))
                .forcePathStyle(true);  // Necessário para LocalStack

        // Suporte para endpoints customizados
        if (s3EndpointOverride != null && !s3EndpointOverride.isEmpty()) {
            builder.endpointOverride(URI.create(s3EndpointOverride));
        }

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }

    /**
     * Bean para cliente SNS (Simple Notification Service)
     * Usado para publicar notificações e eventos
     *
     * @return cliente SNS configurado
     */
    @Bean
    public SnsClient snsClient() {
        var builder = SnsClient.builder()
                .region(Region.of(awsRegion));

        // Suporte para endpoints customizados
        if (snsEndpointOverride != null && !snsEndpointOverride.isEmpty()) {
            builder.endpointOverride(URI.create(snsEndpointOverride));
        }

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }

    /**
     * Bean para cliente CloudWatch
     * Usado para enviar métricas e logs personalizados
     *
     * @return cliente CloudWatch configurado
     */
    @Bean
    public CloudWatchClient cloudWatchClient() {
        var builder = CloudWatchClient.builder()
                .region(Region.of(awsRegion));

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }

    /**
     * Bean para cliente RDS
     * Usado para gerenciar instâncias de banco de dados
     *
     * @return cliente RDS configurado
     */
    @Bean
    public RdsClient rdsClient() {
        var builder = RdsClient.builder()
                .region(Region.of(awsRegion));

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }

    /**
     * Bean para cliente EC2
     * Usado para gerenciar instâncias de computação
     *
     * @return cliente EC2 configurado
     */
    @Bean
    public Ec2Client ec2Client() {
        var builder = Ec2Client.builder()
                .region(Region.of(awsRegion));

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }

    /**
     * Bean para cliente ElastiCache
     * Usado para gerenciar cache distribuído
     *
     * @return cliente ElastiCache configurado
     */
    @Bean
    public ElastiCacheClient elastiCacheClient() {
        var builder = ElastiCacheClient.builder()
                .region(Region.of(awsRegion));

        // Configurar credenciais apenas se fornecidas
        if (accessKeyId != null && !accessKeyId.isEmpty() && secretAccessKey != null && !secretAccessKey.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)
            ));
        }

        return builder.build();
    }
}
