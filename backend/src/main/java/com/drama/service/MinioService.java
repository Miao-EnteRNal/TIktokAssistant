package com.drama.service;

import com.drama.config.MinioProperties;  // 使用我们自己的配置类
import io.minio.*;
import io.minio.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class MinioService {

    private static final Logger logger = LoggerFactory.getLogger(MinioService.class);

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public MinioService(MinioClient minioClient, MinioProperties properties) {
        this.minioClient = minioClient;
        this.properties = properties;
        initBucket();
    }

    private void initBucket() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(properties.getBucket())
                    .build());

            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(properties.getBucket())
                        .build());
                logger.info("Created MinIO bucket: {}", properties.getBucket());

                // Set bucket policy to allow public read
                String policy = """
                    {
                        "Version": "2012-10-17",
                        "Statement": [
                            {
                                "Effect": "Allow",
                                "Principal": {"AWS": ["*"]},
                                "Action": ["s3:GetObject"],
                                "Resource": ["arn:aws:s3:::%s/*"]
                            }
                        ]
                    }
                    """.formatted(properties.getBucket());

                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                        .bucket(properties.getBucket())
                        .config(policy)
                        .build());
                logger.info("Set public read policy for bucket: {}", properties.getBucket());
            }
        } catch (Exception e) {
            logger.error("Failed to initialize MinIO bucket: {}", e.getMessage());
        }
    }

    /**
     * Upload a file to MinIO
     *
     * @param file the file to upload
     * @param folder the folder path (e.g., "videos", "avatars")
     * @return the public URL of the uploaded file
     */
    public String uploadFile(MultipartFile file, String folder) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String objectName = folder + "/" + UUID.randomUUID() + extension;

            try (InputStream inputStream = file.getInputStream()) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(properties.getBucket())
                        .object(objectName)
                        .stream(inputStream, file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build());
            }

            logger.info("Uploaded file to MinIO: {}", objectName);

            // Return public URL
            return properties.getPublicUrl() + "/" + properties.getBucket() + "/" + objectName;

        } catch (Exception e) {
            logger.error("Failed to upload file to MinIO: {}", e.getMessage());
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    /**
     * Upload a file to MinIO from InputStream
     *
     * @param inputStream the input stream to upload
     * @param size the size of the file in bytes
     * @param contentType the content type (e.g., "image/jpeg")
     * @param objectName the object name/path in MinIO
     * @return the public URL of the uploaded file
     */
    public String uploadFile(InputStream inputStream, long size, String contentType, String objectName) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectName)
                    .stream(inputStream, size, -1)
                    .contentType(contentType)
                    .build());

            logger.info("Uploaded file to MinIO: {}", objectName);

            // Return public URL
            return properties.getPublicUrl() + "/" + properties.getBucket() + "/" + objectName;

        } catch (Exception e) {
            logger.error("Failed to upload file to MinIO: {}", e.getMessage());
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    /**
     * Upload a video file to MinIO
     *
     * @param file the video file
     * @return the public URL of the uploaded video
     */
    public String uploadVideo(MultipartFile file) {
        return uploadFile(file, "videos");
    }

    /**
     * Upload an avatar image to MinIO
     *
     * @param file the avatar image
     * @return the public URL of the uploaded avatar
     */
    public String uploadAvatar(MultipartFile file) {
        return uploadFile(file, "avatars");
    }

    /**
     * Delete a file from MinIO
     *
     * @param objectUrl the full URL of the object
     */
    public void deleteFile(String objectUrl) {
        try {
            // Extract object name from URL
            String bucketPrefix = properties.getPublicUrl() + "/" + properties.getBucket() + "/";
            if (objectUrl.startsWith(bucketPrefix)) {
                String objectName = objectUrl.substring(bucketPrefix.length());

                minioClient.removeObject(RemoveObjectArgs.builder()
                        .bucket(properties.getBucket())
                        .object(objectName)
                        .build());

                logger.info("Deleted file from MinIO: {}", objectName);
            }
        } catch (Exception e) {
            logger.error("Failed to delete file from MinIO: {}", e.getMessage());
        }
    }

    /**
     * Get a presigned URL for temporary access (valid for 7 days)
     *
     * @param objectName the object name
     * @return the presigned URL
     */
    public String getPresignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(properties.getBucket())
                    .object(objectName)
                    .expiry(7, TimeUnit.DAYS)
                    .build());
        } catch (Exception e) {
            logger.error("Failed to get presigned URL: {}", e.getMessage());
            return null;
        }
    }
}
