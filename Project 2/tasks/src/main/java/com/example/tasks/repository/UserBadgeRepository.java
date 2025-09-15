package com.example.tasks.repository;

import com.example.tasks.model.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    
    // Find badges earned by a specific user
    List<UserBadge> findByUserId(Long userId);
    
    // Check if user has earned a specific badge
    boolean existsByUserIdAndBadgeId(Long userId, Long badgeId);
}
