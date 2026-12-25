package ru.itmo.is.lab1.s3;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@ApplicationScoped
public class FileStorage {

    @Inject
    S3Configuration configuration;

    public void upload(String key, byte[] data) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(configuration.getBucket())
                .key(key)
                .contentType("application/json")
                .build();

        configuration.getClient().putObject(
                request,
                RequestBody.fromBytes(data)
        );
    }

    public byte[] download(String key) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(configuration.getBucket())
                .key(key)
                .build();

        return configuration.getClient()
                .getObjectAsBytes(request)
                .asByteArray();
    }

    public void delete(String key) {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(configuration.getBucket())
                .key(key)
                .build();

        configuration.getClient().deleteObject(request);
    }

    public boolean exists(String key) {
        HeadObjectRequest request = HeadObjectRequest.builder()
                .bucket(configuration.getBucket())
                .key(key)
                .build();

        try {

            configuration.getClient().headObject(request);

            return true;

        } catch (S3Exception e) {

            if (e.statusCode() == 404) {
                return false;
            }

            throw e;
        }
    }

}