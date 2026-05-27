package com.drama.config;

import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig implements ApplicationListener<ApplicationReadyEvent> {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public MinioConfig(MinioProperties properties) {
        this.properties = properties;
        this.minioClient = MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();
    }

    @Bean
    public MinioClient minioClient() {
        return minioClient;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            // Set bucket policy to allow public read access
            String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"AWS": "*"},
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(properties.getBucket());

            minioClient.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                    .bucket(properties.getBucket())
                    .config(policy)
                    .build()
            );

            System.out.println("MinIO bucket policy set successfully for public read access");
        } catch (Exception e) {
            System.err.println("Failed to set MinIO bucket policy: " + e.getMessage());
            // Don't fail startup if policy setting fails - bucket might already be public
        }
    }
}