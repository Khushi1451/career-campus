package com.example.tasks.repository;

import com.example.tasks.model.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {
    
    // Find badges by criteria
    List<Badge> findByCriteria(String criteria);
    
    // Find badges by required value (for streak-based badges)
    List<Badge> findByRequiredValueLessThanEqual(Integer value);
}
