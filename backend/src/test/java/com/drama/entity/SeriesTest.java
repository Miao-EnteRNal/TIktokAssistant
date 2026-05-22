package com.drama.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

public class SeriesTest {

    @Test
    public void testBasicFieldSettersAndGetters() {
        Series series = new Series();

        series.setTitle("Test Drama");
        series.setCoverUrl("http://example.com/cover.jpg");
        series.setDescription("A test drama series");
        series.setTotalEpisodes(10);
        series.setStatus("ongoing");

        assertEquals("Test Drama", series.getTitle());
        assertEquals("http://example.com/cover.jpg", series.getCoverUrl());
        assertEquals("A test drama series", series.getDescription());
        assertEquals(10, series.getTotalEpisodes());
        assertEquals("ongoing", series.getStatus());
    }

    @Test
    public void testOnCreateSetsTimestamps() {
        Series series = new Series();
        series.setTitle("Test Series");

        // Before onCreate is called, timestamps should be null
        assertNull(series.getCreatedAt());
        assertNull(series.getUpdatedAt());

        // Call onCreate (simulating @PrePersist)
        series.onCreate();

        // After onCreate, timestamps should be set
        assertNotNull(series.getCreatedAt());
        assertNotNull(series.getUpdatedAt());

        // They should be very close in time
        assertTrue(series.getCreatedAt().isEqual(series.getUpdatedAt()) ||
                   series.getCreatedAt().isBefore(series.getUpdatedAt()));
    }

    @Test
    public void testOnUpdateSetsUpdatedAt() {
        Series series = new Series();
        series.setTitle("Test Series");
        series.onCreate();

        LocalDateTime originalCreatedAt = series.getCreatedAt();

        // Wait a tiny bit to ensure time difference
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            // Ignore
        }

        // Call onUpdate (simulating @PreUpdate)
        series.onUpdate();

        // createdAt should remain the same
        assertEquals(originalCreatedAt, series.getCreatedAt());

        // updatedAt should be newer
        assertTrue(series.getUpdatedAt().isAfter(originalCreatedAt));
    }
}