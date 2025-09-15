package com.example.tasks.service;

import com.example.tasks.model.Badge;
import com.example.tasks.model.User;
import com.example.tasks.model.UserBadge;
import com.example.tasks.repository.BadgeRepository;
import com.example.tasks.repository.UserBadgeRepository;
import com.example.tasks.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GamificationService {

    @Autowired
    private BadgeRepository badgeRepository;

    @Autowired
    private UserBadgeRepository userBadgeRepository;

    @Autowired
    private UserRepository userRepository;

    // Update user streak on login
    public void updateUserStreak(User user) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastLogin = user.getLastLoginDate();

        if (lastLogin == null) {
            // First login
            user.setStreak(1);
        } else {
            // Check if login is on consecutive days
            LocalDateTime yesterday = now.minusDays(1);
            LocalDate lastLoginDate = lastLogin.toLocalDate();
            LocalDate today = now.toLocalDate();
            LocalDate yesterdayDate = yesterday.toLocalDate();

            // Only increment streak if last login was yesterday (consecutive day)
            // Don't increment if last login was today (same day multiple logins)
            if (lastLoginDate.equals(yesterdayDate)) {
                // Consecutive day login - increment streak
                Integer currentStreak = user.getStreak();
                if (currentStreak == null) {
                    currentStreak = 0;
                }
                user.setStreak(currentStreak + 1);
            } else if (lastLoginDate.equals(today)) {
                // Same day login - don't change streak, just update lastLoginDate
                // This prevents streak from increasing on multiple logins same day
            } else {
                // More than 1 day gap - reset streak to 1
                user.setStreak(1);
            }
        }

        user.setLastLoginDate(now);
        userRepository.save(user);

        // Check for streak-based badges
        checkAndAwardStreakBadges(user);
    }

    // Award points for task completion
    public void awardPointsForTask(User user, int points) {
        Integer currentPoints = user.getTotalPoints();
        if (currentPoints == null) {
            currentPoints = 0;
        }
        user.setTotalPoints(currentPoints + points);
        userRepository.save(user);

        // Check for points-based badges
        checkAndAwardPointsBadges(user);
    }

    // Check and award streak-based badges
    private void checkAndAwardStreakBadges(User user) {
        List<Badge> streakBadges = badgeRepository.findByCriteria("streak");

        for (Badge badge : streakBadges) {
            if (user.getStreak() >= badge.getRequiredValue() &&
                    !userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), badge.getId())) {

                UserBadge userBadge = new UserBadge(user, badge);
                userBadgeRepository.save(userBadge);
            }
        }
    }

    // Check and award points-based badges
    private void checkAndAwardPointsBadges(User user) {
        List<Badge> pointsBadges = badgeRepository.findByCriteria("points");

        for (Badge badge : pointsBadges) {
            Integer userPoints = user.getTotalPoints();
            if (userPoints == null) {
                userPoints = 0;
            }

            if (userPoints >= badge.getRequiredValue() &&
                    !userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), badge.getId())) {

                UserBadge userBadge = new UserBadge(user, badge);
                userBadgeRepository.save(userBadge);
            }
        }
    }

    // Get user's earned badges
    public List<UserBadge> getUserBadges(Long userId) {
        return userBadgeRepository.findByUserId(userId);
    }

    // Get leaderboard (top users by points)
    public List<User> getLeaderboard(int limit) {
        return userRepository.findAll().stream()
                .sorted((u1, u2) -> {
                    Integer points1 = u1.getTotalPoints();
                    Integer points2 = u2.getTotalPoints();

                    // Handle null values - treat null as 0
                    if (points1 == null) points1 = 0;
                    if (points2 == null) points2 = 0;

                    return Integer.compare(points2, points1);
                })
                .limit(limit)
                .toList();
    }

    // Initialize default badges
    public void initializeDefaultBadges() {
        if (badgeRepository.count() == 0) {
            // Streak badges
            badgeRepository.save(new Badge("7-Day Streak", "Maintained a 7-day login streak", "🔥", "streak", 7));
            badgeRepository.save(new Badge("30-Day Streak", "Maintained a 30-day login streak", "🔥🔥", "streak", 30));
            badgeRepository.save(new Badge("100-Day Streak", "Maintained a 100-day login streak", "🔥🔥🔥", "streak", 100));

            // Points badges
            badgeRepository.save(new Badge("Point Collector", "Earned 100 points", "⭐", "points", 100));
            badgeRepository.save(new Badge("Point Master", "Earned 500 points", "⭐⭐", "points", 500));
            badgeRepository.save(new Badge("Point Legend", "Earned 1000 points", "⭐⭐⭐", "points", 1000));

            // Task completion badges
            badgeRepository.save(new Badge("Task Beginner", "Completed 10 tasks", "📝", "tasks", 10));
            badgeRepository.save(new Badge("Task Master", "Completed 50 tasks", "📝📝", "tasks", 50));
            badgeRepository.save(new Badge("Task Legend", "Completed 100 tasks", "📝📝📝", "tasks", 100));
        }
    }
}