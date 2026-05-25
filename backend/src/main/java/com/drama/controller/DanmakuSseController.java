package com.drama.controller;

import com.drama.dto.DanmakuDto;
import com.drama.entity.Danmaku;
import com.drama.repository.DanmakuRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/danmaku")
public class DanmakuSseController {

    private final DanmakuRepository danmakuRepository;
    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public DanmakuSseController(DanmakuRepository danmakuRepository) {
        this.danmakuRepository = danmakuRepository;
    }

    @GetMapping("/stream/{videoId}")
    public SseEmitter streamDanmaku(@PathVariable Long videoId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        emitters.computeIfAbsent(videoId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> emitters.get(videoId).remove(emitter));
        emitter.onTimeout(() -> emitters.get(videoId).remove(emitter));
        emitter.onError(e -> emitters.get(videoId).remove(emitter));

        return emitter;
    }

    @PostMapping
    public ResponseEntity<DanmakuDto> createDanmaku(@RequestBody Map<String, Object> request) {
        Long videoId = Long.valueOf(request.get("videoId").toString());
        Long userId = Long.valueOf(request.get("userId").toString());
        String content = request.get("content").toString();
        String color = request.containsKey("color") ? request.get("color").toString() : "#FFFFFF";
        String fontSize = request.containsKey("fontSize") ? request.get("fontSize").toString() : "medium";
        Double timestamp = Double.valueOf(request.get("timestamp").toString());

        Danmaku danmaku = new Danmaku();
        danmaku.setVideoId(videoId);
        danmaku.setUserId(userId);
        danmaku.setContent(content);
        danmaku.setColor(color);
        danmaku.setFontSize(fontSize);
        danmaku.setTimestamp(timestamp);

        Danmaku saved = danmakuRepository.save(danmaku);
        DanmakuDto dto = toDto(saved);

        // Broadcast to SSE clients
        broadcastDanmaku(videoId, dto);

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{videoId}")
    public ResponseEntity<List<DanmakuDto>> getDanmakuByVideo(@PathVariable Long videoId) {
        List<Danmaku> danmakuList = danmakuRepository.findByVideoIdOrderByTimestampAsc(videoId);
        List<DanmakuDto> dtoList = danmakuList.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    private void broadcastDanmaku(Long videoId, DanmakuDto danmaku) {
        CopyOnWriteArrayList<SseEmitter> emitterList = emitters.get(videoId);
        if (emitterList != null) {
            for (SseEmitter emitter : emitterList) {
                try {
                    emitter.send(SseEmitter.event()
                        .name("danmaku")
                        .data(danmaku, MediaType.APPLICATION_JSON));
                } catch (IOException e) {
                    emitter.completeWithError(e);
                    emitterList.remove(emitter);
                }
            }
        }
    }

    private DanmakuDto toDto(Danmaku danmaku) {
        return new DanmakuDto(
            danmaku.getId(),
            danmaku.getVideoId(),
            danmaku.getUserId(),
            danmaku.getContent(),
            danmaku.getColor(),
            danmaku.getFontSize(),
            danmaku.getTimestamp()
        );
    }
}