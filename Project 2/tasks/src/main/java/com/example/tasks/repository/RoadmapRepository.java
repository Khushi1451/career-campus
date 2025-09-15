package com.example.tasks.repository;

import com.example.tasks.model.Roadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    
    // Find roadmaps by skill level and goal
    List<Roadmap> findBySkillLevelAndGoal(String skillLevel, String goal);
    
    // Find roadmaps by skill level
    List<Roadmap> findBySkillLevel(String skillLevel);
    
    // Find roadmaps by goal
    List<Roadmap> findByGoal(String goal);
    
    // Find roadmaps by category
    List<Roadmap> findByCategory(String category);
}
