package com.skillforge.repository;

import com.skillforge.entity.RoadmapItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoadmapItemRepository extends JpaRepository<RoadmapItem, Long> {
    List<RoadmapItem> findByLearningRoadmapIdOrderByOrderIndexAsc(Long learningRoadmapId);
}
