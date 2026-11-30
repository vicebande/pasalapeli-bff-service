package com.pasalapeli.bff.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * Clientes AWS para exponer informacion de streaming al dashboard del frontend.
 * Utilizan la cadena de credenciales por defecto (variables de entorno ->
 * sistema -> perfil de instancia EC2).
 */
@Configuration
public class StreamingClientsConfig {

    @Bean
    public SnsClient snsClient(@Value("${AWS_REGION:us-east-1}") String region) {
        return SnsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    @Bean
    public SqsClient sqsClient(@Value("${AWS_REGION:us-east-1}") String region) {
        return SqsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}
