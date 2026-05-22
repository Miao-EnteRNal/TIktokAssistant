package com.drama.repository;

import com.drama.entity.Series;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class SeriesRepositoryTest {

    @Autowired
    private SeriesRepository seriesRepository;

    @Test
    void testSaveAndFindById() {
        // Arrange
        Series series = new Series();
        series.setTitle("Test Drama");
        series.setCoverUrl("https://example.com/cover.jpg");
        series.setDescription("A test drama series");
        series.setTotalEpisodes(12);
        series.setStatus("ongoing");

        // Act
        Series saved = seriesRepository.save(series);
        Optional<Series> found = seriesRepository.findById(saved.getId());

        // Assert
        assertTrue(found.isPresent());
        Series foundSeries = found.get();
        assertEquals("Test Drama", foundSeries.getTitle());
        assertEquals("https://example.com/cover.jpg", foundSeries.getCoverUrl());
        assertEquals("A test drama series", foundSeries.getDescription());
        assertEquals(12, foundSeries.getTotalEpisodes());
        assertEquals("ongoing", foundSeries.getStatus());
        assertNotNull(foundSeries.getId());
        assertNotNull(foundSeries.getCreatedAt());
        assertNotNull(foundSeries.getUpdatedAt());
    }
}
