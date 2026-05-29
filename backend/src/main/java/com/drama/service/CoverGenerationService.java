package com.drama.service;

import com.drama.entity.Series;
import com.drama.entity.Video;
import com.drama.repository.SeriesRepository;
import com.drama.repository.VideoRepository;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

@Service
public class CoverGenerationService {

    private static final Logger logger = LoggerFactory.getLogger(CoverGenerationService.class);

    @Value("${cover.extraction.target-second:5}")
    private int targetExtractionSecond;

    @Autowired
    private SeriesRepository seriesRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private MinioService minioService;

    /**
     * 为所有缺少封面的短剧生成封面
     */
    public int generateMissingCovers() {
        List<Series> allSeries = seriesRepository.findAll();
        logger.info("数据库中共有 {} 个短剧", allSeries.size());

        List<Series> seriesWithoutCovers = allSeries.stream()
                .filter(s -> s.getCoverUrl() == null || s.getCoverUrl().isEmpty())
                .toList();

        logger.info("其中 {} 个短剧缺少封面", seriesWithoutCovers.size());

        int generated = 0;
        for (Series series : seriesWithoutCovers) {
            logger.info("开始为短剧 {} (ID: {}) 生成封面", series.getTitle(), series.getId());
            try {
                if (generateCoverForSeries(series.getId())) {
                    generated++;
                    logger.info("成功为短剧 {} 生成封面", series.getTitle());
                } else {
                    logger.warn("短剧 {} 封面生成返回false", series.getTitle());
                }
            } catch (Exception e) {
                logger.error("生成封面失败 for series {}: {}", series.getId(), e.getMessage(), e);
            }
        }

        logger.info("封面生成完成，共生成 {} 个封面", generated);
        return generated;
    }

    /**
     * 为指定短剧生成封面
     */
    public boolean generateCoverForSeries(Long seriesId) throws Exception {
        // 查找所有视频
        List<Video> videos = videoRepository.findBySeriesId(seriesId);
        logger.info("短剧ID {} 共有 {} 个视频", seriesId, videos.size());

        // 优先查找第1集，如果没有则使用最小的集数
        Video targetVideo = videos.stream()
                .filter(v -> v.getEpisode() != null && v.getEpisode() == 1)
                .findFirst()
                .orElse(null);

        if (targetVideo == null && !videos.isEmpty()) {
            // 如果没有第1集，使用集数最小的视频
            targetVideo = videos.stream()
                    .filter(v -> v.getEpisode() != null)
                    .min((v1, v2) -> v1.getEpisode().compareTo(v2.getEpisode()))
                    .orElse(null);
            if (targetVideo != null) {
                logger.info("短剧ID {} 没有第1集，使用第{}集生成封面", seriesId, targetVideo.getEpisode());
            }
        }

        if (targetVideo == null) {
            logger.warn("短剧ID {} 没有找到任何有效视频", seriesId);
            return false;
        }

        if (targetVideo.getVideoUrl() == null) {
            logger.warn("短剧ID {} 的视频URL为null", seriesId);
            return false;
        }

        logger.info("找到目标视频（第{}集）: {}", targetVideo.getEpisode(), targetVideo.getVideoUrl());

        // 从视频URL提取帧
        String coverUrl = extractFrameAndUpload(targetVideo.getVideoUrl(), seriesId);

        // 更新数据库
        Series series = seriesRepository.findById(seriesId).orElse(null);
        if (series != null) {
            series.setCoverUrl(coverUrl);
            seriesRepository.save(series);
            logger.info("已更新短剧 {} 的封面URL", series.getTitle());
        }

        return true;
    }

    /**
     * 从视频中提取帧并上传到MinIO
     */
    private String extractFrameAndUpload(String videoUrl, Long seriesId) throws Exception {
        FFmpegFrameGrabber grabber = null;
        Java2DFrameConverter converter = null;
        java.io.File tempFile = null;

        try {
            logger.info("正在从视频URL提取帧: {}", videoUrl);

            // 先下载视频到临时文件（FFmpegFrameGrabber从HTTP URL读取可能失败）
            logger.info("下载视频到临时文件...");
            tempFile = downloadVideoToTempFile(videoUrl);
            logger.info("视频已下载到: {}, 大小: {} bytes", tempFile.getAbsolutePath(), tempFile.length());

            // 从临时文件提取帧
            grabber = new FFmpegFrameGrabber(tempFile.getAbsolutePath());
            grabber.setOption("stimeout", "5000000"); // 5秒超时
            grabber.start();

            logger.info("视频流已打开，帧率: {}, 总帧数: {}, 时长: {}秒",
                grabber.getFrameRate(),
                grabber.getLengthInFrames(),
                grabber.getLengthInTime() / 1000000.0);

            // 使用时间戳跳转而不是帧号
            long targetTimestamp = targetExtractionSecond * 1000000L; // 转换为微秒
            if (targetTimestamp >= grabber.getLengthInTime()) {
                targetTimestamp = 0;
                logger.info("视频短于{}秒，使用第一帧", targetExtractionSecond);
            }

            grabber.setVideoTimestamp(targetTimestamp);
            logger.info("跳转到时间戳: {}微秒", targetTimestamp);

            // 提取帧 - 尝试多次
            converter = new Java2DFrameConverter();
            BufferedImage frame = null;

            for (int i = 0; i < 10 && frame == null; i++) {
                frame = converter.convert(grabber.grab());
                if (frame == null) {
                    logger.warn("第{}次尝试提取帧失败，重试...", i + 1);
                }
            }

            if (frame == null) {
                throw new RuntimeException("无法提取视频帧 - grab()返回null，尝试了10次");
            }

            logger.info("成功提取视频帧，尺寸: {}x{}", frame.getWidth(), frame.getHeight());

            // 缩放到标准封面尺寸 (480x720)
            BufferedImage scaledFrame = scaleImage(frame, 480, 720);

            // 转换为输入流并上传
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(scaledFrame, "jpg", baos);

            // 使用try-with-resources确保InputStream被关闭
            String coverPath = "covers/series_" + seriesId + ".jpg";
            logger.info("上传封面到MinIO: {}", coverPath);
            try (InputStream inputStream = new ByteArrayInputStream(baos.toByteArray())) {
                String coverUrl = minioService.uploadFile(inputStream, baos.size(), "image/jpeg", coverPath);
                logger.info("封面上传成功: {}", coverUrl);
                return coverUrl;
            }

        } catch (Exception e) {
            logger.error("从视频提取帧失败: {}", e.getMessage(), e);
            throw e;
        } finally {
            if (converter != null) {
                converter.close();
            }
            if (grabber != null) {
                grabber.close();
            }
            // 删除临时文件
            if (tempFile != null && tempFile.exists()) {
                try {
                    tempFile.delete();
                    logger.info("已删除临时文件: {}", tempFile.getAbsolutePath());
                } catch (Exception e) {
                    logger.warn("删除临时文件失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 下载视频到临时文件
     */
    private java.io.File downloadVideoToTempFile(String videoUrl) throws Exception {
        java.io.File tempFile = java.io.File.createTempFile("video_" + System.currentTimeMillis(), ".mp4");

        try (java.io.InputStream in = java.net.URI.create(videoUrl).toURL().openStream();
             java.io.FileOutputStream out = new java.io.FileOutputStream(tempFile)) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            long totalBytes = 0;

            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
                totalBytes += bytesRead;
            }

            logger.info("视频下载完成，总大小: {} bytes", totalBytes);
        }

        return tempFile;
    }

    /**
     * 缩放图片到指定尺寸
     */
    private BufferedImage scaleImage(BufferedImage original, int width, int height) {
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D graphics = scaled.createGraphics();
        graphics.drawImage(original, 0, 0, width, height, null);
        graphics.dispose();
        return scaled;
    }
}