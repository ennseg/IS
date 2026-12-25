package ru.itmo.is.lab1.s3;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;

import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;
import java.time.Duration;

@ApplicationScoped
public class S3Configuration {

    private S3Client client;
    private String bucket;

    @PostConstruct
    public void init() {

        bucket = System.getenv("S3_BUCKET");

        client = S3Client.builder()
                .endpointOverride(
                        URI.create(System.getenv("S3_ENDPOINT"))
                )
                .region(
                        Region.of(System.getenv("S3_REGION"))
                )
                .credentialsProvider(
                        EnvironmentVariableCredentialsProvider.create()
                )
                .forcePathStyle(true)
                .httpClientBuilder(
                        UrlConnectionHttpClient.builder()
                                .connectionTimeout(Duration.ofSeconds(3))
                                .socketTimeout(Duration.ofSeconds(5))
                )
                .overrideConfiguration(config -> config
                        .apiCallTimeout(Duration.ofSeconds(10))
                )
                .build();
    }

    public S3Client getClient() {
        return client;
    }

    public String getBucket() {
        return bucket;
    }

    @PreDestroy
    public void close() {

        if (client != null) {
            client.close();
        }
    }
}