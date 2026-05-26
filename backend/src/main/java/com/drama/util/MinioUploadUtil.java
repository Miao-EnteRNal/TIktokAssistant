package com.drama.util;

import com.drama.service.MinioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 批量上传本地视频到MinIO的工具类
 *
 * 使用方法：
 * 1. 将视频文件放入指定目录（如 D:/videos/）
 * 2. 在application.yml中配置upload.local-path
 * 3. 启动应用时会自动上传
 *
 * 或者直接调用 MinioUploadUtil.uploadDirectory() 方法
 */
@Component
public class MinioUploadUtil {

    private final MinioService minioService;

    public MinioUploadUtil(MinioService minioService) {
        this.minioService = minioService;
    }

    /**
     * 上传单个文件
     *
     * @param filePath 本地文件路径
     * @return MinIO URL
     */
    public String uploadFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                System.err.println("文件不存在: " + filePath);
                return null;
            }

            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = "video/mp4"; // 默认视频类型
            }

            // 创建 MockMultipartFile
            byte[] content = Files.readAllBytes(path);
            String filename = path.getFileName().toString();

            MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                filename,
                contentType,
                content
            );

            String url = minioService.uploadVideo(mockFile);
            System.out.println("上传成功: " + filename + " -> " + url);
            return url;

        } catch (Exception e) {
            System.err.println("上传失败: " + filePath + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * 批量上传目录下所有视频
     *
     * @param directoryPath 目录路径
     * @return 文件名 -> URL 映射
     */
    public Map<String, String> uploadDirectory(String directoryPath) {
        Map<String, String> results = new HashMap<>();

        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            System.err.println("目录不存在: " + directoryPath);
            return results;
        }

        File[] files = directory.listFiles((dir, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".mp4") || lower.endsWith(".mkv")
                || lower.endsWith(".avi") || lower.endsWith(".mov")
                || lower.endsWith(".wmv") || lower.endsWith(".flv");
        });

        if (files == null || files.length == 0) {
            System.out.println("目录中没有视频文件: " + directoryPath);
            return results;
        }

        System.out.println("发现 " + files.length + " 个视频文件");

        for (File file : files) {
            String url = uploadFile(file.getAbsolutePath());
            if (url != null) {
                results.put(file.getName(), url);
            }
        }

        System.out.println("上传完成，成功 " + results.size() + "/" + files.length);
        return results;
    }

    /**
     * 简单的 MockMultipartFile 实现
     */
    private static class MockMultipartFile implements org.springframework.web.multipart.MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        public MockMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override public String getName() { return name; }
        @Override public String getOriginalFilename() { return originalFilename; }
        @Override public String getContentType() { return contentType; }
        @Override public boolean isEmpty() { return content == null || content.length == 0; }
        @Override public long getSize() { return content.length; }
        @Override public byte[] getBytes() { return content; }
        @Override public java.io.InputStream getInputStream() { return new java.io.ByteArrayInputStream(content); }
        @Override public void transferTo(File dest) throws java.io.IOException {
            Files.write(dest.toPath(), content);
        }
    }
}
