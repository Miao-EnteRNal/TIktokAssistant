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
        List<Series> seriesWithoutCovers = seriesRepository.findAll()
                .stream()
                .filter(s -> s.getCoverUrl() == null || s.getCoverUrl().isEmpty())
                .toList();

        int generated = 0;
        for (Series series : seriesWithoutCovers) {
            try {
                if (generateCoverForSeries(series.getId())) {
                    generated++;
                }
            } catch (Exception e) {
                logger.error("生成封面失败 for series {}: {}", series.getId(), e.getMessage(), e);
            }
        }

        return generated;
    }

    /**
     * 为指定短剧生成封面
     */
    public boolean generateCoverForSeries(Long seriesId) throws Exception {
        // 查找第1集
        List<Video> videos = videoRepository.findBySeriesId(seriesId);
        Video firstEpisode = videos.stream()
                .filter(v -> v.getEpisode() != null && v.getEpisode() == 1)
                .findFirst()
                .orElse(null);

        if (firstEpisode == null || firstEpisode.getVideoUrl() == null) {
            return false;
        }

        // 从视频URL提取帧
        String coverUrl = extractFrameAndUpload(firstEpisode.getVideoUrl(), seriesId);

        // 更新数据库
        Series series = seriesRepository.findById(seriesId).orElse(null);
        if (series != null) {
            series.setCoverUrl(coverUrl);
            seriesRepository.save(series);
        }

        return true;
    }

    /**
     * 从视频中提取帧并上传到MinIO
     */
    private String extractFrameAndUpload(String videoUrl, Long seriesId) throws Exception {
        FFmpegFrameGrabber grabber = null;
        Java2DFrameConverter converter = null;

        try {
            grabber = new FFmpegFrameGrabber(videoUrl);
            grabber.start();

            // 跳转到目标秒数
            double frameRate = grabber.getFrameRate();
            int targetFrame = (int) (targetExtractionSecond * frameRate);

            if (targetFrame >= grabber.getLengthInFrames()) {
                targetFrame = 0; // 如果视频短于目标时间,取第一帧(索引为0)
            }

            grabber.setFrameNumber(targetFrame);

            // 提取帧
            converter = new Java2DFrameConverter();
            BufferedImage frame = converter.convert(grabber.grab());

            if (frame == null) {
                throw new RuntimeException("无法提取视频帧");
            }

            // 缩放到标准封面尺寸 (480x720)
            BufferedImage scaledFrame = scaleImage(frame, 480, 720);

            // 转换为输入流并上传
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(scaledFrame, "jpg", baos);

            // 使用try-with-resources确保InputStream被关闭
            String coverPath = "covers/series_" + seriesId + ".jpg";
            try (InputStream inputStream = new ByteArrayInputStream(baos.toByteArray())) {
                return minioService.uploadFile(inputStream, baos.size(), "image/jpeg", coverPath);
            }

        } finally {
            if (converter != null) {
                converter.close();
            }
            if (grabber != null) {
                grabber.close();
            }
        }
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