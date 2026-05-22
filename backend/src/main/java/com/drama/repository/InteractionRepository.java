package com.drama.repository;

import com.drama.entity.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InteractionRepository extends JpaRepository<Interaction, Long> {

    Long countByHighlightId(Long highlightId);

    @Query("SELECT i.interactionType, COUNT(i) FROM Interaction i WHERE i.highlightId = :highlightId GROUP BY i.interactionType")
    List<Object[]> countByHighlightIdGroupByType(@Param("highlightId") Long highlightId);
}
