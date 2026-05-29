package com.drama.util;

import com.drama.config.MinioProperties;
import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import io.minio.Result;
import io.minio.messages.Item;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * MinIO视频同步工具
 * 自动将MinIO中的视频文件同步到数据库
 *
 * 路径结构：videos/{短剧名}/{集数}.mp4
 * 例如：videos/天下第一纨绔/第1集.mp4
 */
@Component
public class MinioVideoSync {

    private final MinioClient minioClient;
    private final MinioProperties properties;
    private final VideoRepository videoRepository;
    private final SeriesRepository seriesRepository;

    public MinioVideoSync(MinioClient minioClient, MinioProperties properties,
                          VideoRepository videoRepository, SeriesRepository seriesRepository) {
        this.minioClient = minioClient;
        this.properties = properties;
        this.videoRepository = videoRepository;
        this.seriesRepository = seriesRepository;
    }

    /**
     * 同步MinIO videos文件夹中的所有视频到数据库
     * 自动识别短剧文件夹结构并创建Series和Video记录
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

            int seriesCount = 0;
            int videoCount = 0;
            Map<String, Series> seriesMap = new HashMap<>();

            for (Result<Item> result : results) {
                Item item = result.get();
                String objectName = item.objectName();

                // 跳过文件夹本身，只处理视频文件
                if (!objectName.endsWith(".mp4") && !objectName.endsWith(".mkv")
                    && !objectName.endsWith(".avi") && !objectName.endsWith(".mov")) {
                    continue;
                }

                // 解析路径：videos/{短剧名}/{集数}.mp4
                String[] parts = objectName.split("/");
                if (parts.length < 3) {
                    System.out.println("跳过无效路径: " + objectName);
                    continue;
                }

                String seriesTitle = parts[1]; // 短剧名
                String filename = parts[parts.length - 1]; // 文件名（含集数）

                // 生成完整URL，对路径的每个部分分别编码以支持中文
                StringBuilder encodedPath = new StringBuilder();
                for (int i = 0; i < parts.length; i++) {
                    if (i > 0) encodedPath.append("/");
                    encodedPath.append(URLEncoder.encode(parts[i], StandardCharsets.UTF_8.toString()));
                }
                String videoUrl = properties.getPublicUrl() + "/" + properties.getBucket() + "/" + encodedPath.toString();

                // 查找或创建Series
                Series series = seriesMap.get(seriesTitle);
                if (series == null) {
                    series = seriesRepository.findByTitle(seriesTitle);
                    if (series == null) {
                        series = new Series();
                        series.setTitle(seriesTitle);
                        series.setStatus("ongoing");
                        series.setCreatedAt(LocalDateTime.now());
                        series.setUpdatedAt(LocalDateTime.now());
                        seriesRepository.save(series);
                        seriesCount++;
                        System.out.println("创建短剧: " + seriesTitle);
                    }
                    seriesMap.put(seriesTitle, series);
                }

                // 提取集数编号
                Integer episodeNumber = extractEpisodeNumber(filename);
                String videoTitle = seriesTitle + " - 第" + episodeNumber + "集";

                // 检查视频是否已存在
                if (videoRepository.findByVideoUrl(videoUrl) == null) {
                    // 获取视频的真实时长
                    Long videoDuration = extractVideoDuration(videoUrl);

                    Video video = new Video();
                    video.setTitle(videoTitle);
                    video.setVideoUrl(videoUrl);
                    video.setSeriesId(series.getId());
                    video.setEpisode(episodeNumber);
                    video.setDuration(videoDuration); // 使用真实时长
                    video.setStatus("active");
                    video.setCreatedAt(LocalDateTime.now());

                    videoRepository.save(video);
                    videoCount++;
                    System.out.println("同步视频: " + videoTitle + " -> " + videoUrl + " (时长: " + videoDuration + "秒)");
                }
            }

            // 更新Series的总集数
            for (Series series : seriesMap.values()) {
                int totalEpisodes = videoRepository.findBySeriesId(series.getId()).size();
                series.setTotalEpisodes(totalEpisodes);
                series.setUpdatedAt(LocalDateTime.now());
                seriesRepository.save(series);
            }

            System.out.println("同步完成：创建 " + seriesCount + " 个短剧，添加 " + videoCount + " 个视频");

        } catch (Exception e) {
            System.err.println("同步失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 从视频URL提取真实时长
     */
    private Long extractVideoDuration(String videoUrl) {
        try {
            FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(videoUrl);
            grabber.start();
            long duration = grabber.getLengthInTime() / 1000000; // 转换为秒
            grabber.close();
            return duration > 0 ? duration : 120L; // 如果无法获取，返回默认120秒
        } catch (Exception e) {
            System.err.println("无法提取视频时长: " + e.getMessage());
            return 120L; // 默认时长
        }
    }

    /**
     * 修复数据库中已有的视频URL，对中文路径进行URL编码
     */
    public void fixVideoUrls() {
        try {
            var videos = videoRepository.findAll();
            int fixedCount = 0;

            for (Video video : videos) {
                String oldUrl = video.getVideoUrl();
                if (oldUrl == null || !oldUrl.contains("%")) {
                    // URL未编码，需要修复
                    String objectPath = oldUrl.replace(properties.getPublicUrl() + "/" + properties.getBucket() + "/", "");
                    String[] parts = objectPath.split("/");

                    StringBuilder encodedPath = new StringBuilder();
                    for (int i = 0; i < parts.length; i++) {
                        if (i > 0) encodedPath.append("/");
                        encodedPath.append(URLEncoder.encode(parts[i], StandardCharsets.UTF_8.toString()));
                    }

                    String newUrl = properties.getPublicUrl() + "/" + properties.getBucket() + "/" + encodedPath.toString();
                    video.setVideoUrl(newUrl);
                    videoRepository.save(video);
                    fixedCount++;
                    System.out.println("修复URL: " + oldUrl + " -> " + newUrl);
                }
            }

            System.out.println("修复完成：共修复 " + fixedCount + " 个视频URL");

        } catch (Exception e) {
            System.err.println("修复URL失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 从文件名提取集数编号
     * 例如："第1集.mp4" -> 1, "第10集.mp4" -> 10, "EP01.mp4" -> 1
     */
    private Integer extractEpisodeNumber(String filename) {
        try {
            // 移除扩展名
            String name = filename.replaceAll("\\.[^.]+$", "");

            // 尝试匹配"第X集"格式
            if (name.contains("第") && name.contains("集")) {
                String numStr = name.substring(name.indexOf("第") + 1, name.indexOf("集"));
                return Integer.parseInt(numStr.trim());
            }

            // 尝试匹配"EPXX"格式
            if (name.toUpperCase().startsWith("EP")) {
                String numStr = name.substring(2);
                return Integer.parseInt(numStr.trim());
            }

            // 尝试匹配纯数字
            String numStr = name.replaceAll("[^0-9]", "");
            if (!numStr.isEmpty()) {
                return Integer.parseInt(numStr);
            }

            return 1; // 默认第1集

        } catch (Exception e) {
            return 1;
        }
    }

    /**
     * 更新所有视频的真实时长
     */
    public void updateAllVideoDurations() {
        try {
            var videos = videoRepository.findAll();
            int updatedCount = 0;

            for (Video video : videos) {
                if (video.getVideoUrl() == null) {
                    continue;
                }

                try {
                    Long realDuration = extractVideoDuration(video.getVideoUrl());
                    video.setDuration(realDuration);
                    videoRepository.save(video);
                    updatedCount++;
                    System.out.println("更新视频时长: " + video.getTitle() + " -> " + realDuration + "秒");
                } catch (Exception e) {
                    System.err.println("更新视频时长失败: " + video.getTitle() + " - " + e.getMessage());
                }
            }

            System.out.println("时长更新完成：共更新 " + updatedCount + " 个视频");

        } catch (Exception e) {
            System.err.println("时长更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}