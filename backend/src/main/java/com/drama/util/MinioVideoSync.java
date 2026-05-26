package com.drama.util;

import com.drama.entity.Video;
import com.drama.repository.VideoRepository;
import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import io.minio.Result;
import io.minio.messages.Item;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MinIO视频同步工具
 * 自动将MinIO中的视频文件同步到数据库
 */
@Component
public class MinioVideoSync {

    private final MinioClient minioClient;
    private final MinioProperties properties;
    private final VideoRepository videoRepository;

    public MinioVideoSync(MinioClient minioClient, MinioProperties properties, VideoRepository videoRepository) {
        this.minioClient = minioClient;
        this.properties = properties;
        this.videoRepository = videoRepository;
    }

    /**
     * 同步MinIO videos文件夹中的所有视频到数据库
     */
    public void syncVideosFromMinio() {
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                    .bucket(properties.getBucket())
                    .prefix("videos/")
                    .recursive(true)
                    .build()
            );

            int count = 0;
            for (Result<Item> result : results) {
                Item item = result.get();
                String objectName = item.objectName();

                // 跳过文件夹本身
                if (objectName.equals("videos/") || !objectName.endsWith(".mp4")) {
                    continue;
                }

                // 生成完整URL
                String videoUrl = properties.getPublicUrl() + "/" + properties.getBucket() + "/" + objectName;

                // 从文件名提取标题
                String filename = objectName.substring(objectName.lastIndexOf("/") + 1);
                String title = "视频_" + filename.replaceAll("\\.[^.]+$", "");

                // 检查是否已存在
                if (videoRepository.findByVideoUrl(videoUrl) == null) {
                    Video video = new Video();
                    video.setTitle(title);
                    video.setVideoUrl(videoUrl);
                    video.setDuration(120); // 默认时长，可后续更新
                    video.setCreatedAt(LocalDateTime.now());

                    videoRepository.save(video);
                    count++;
                    System.out.println("同步视频: " + title + " -> " + videoUrl);
                }
            }

            System.out.println("同步完成，共添加 " + count + " 个视频");

        } catch (Exception e) {
            System.err.println("同步失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}