package com.example.tasks.controller;

import com.example.tasks.model.User;
import com.example.tasks.model.UserBadge;
import com.example.tasks.service.GamificationService;
import com.example.tasks.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gamification")
public class GamificationController {

    @Autowired
    private GamificationService gamificationService;

    @Autowired
    private UserService userService;

    // Get user's badges
    @GetMapping("/user/{userId}/badges")
    public ResponseEntity<List<UserBadge>> getUserBadges(@PathVariable Long userId) {
        List<UserBadge> badges = gamificationService.getUserBadges(userId);
        return ResponseEntity.ok(badges);
    }

    // Get leaderboard
    @GetMapping("/leaderboard")
    public ResponseEntity<List<User>> getLeaderboard(@RequestParam(defaultValue = "10") int limit) {
        List<User> leaderboard = gamificationService.getLeaderboard(limit);
        return ResponseEntity.ok(leaderboard);
    }

    // Update user streak (called on login)
    @PostMapping("/user/{userId}/streak")
    public ResponseEntity<?> updateUserStreak(@PathVariable Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        gamificationService.updateUserStreak(user);
        return ResponseEntity.ok().build();
    }

    // Award points for task completion
    @PostMapping("/user/{userId}/points")
    public ResponseEntity<?> awardPoints(
            @PathVariable Long userId,
            @RequestParam int points) {
        User user = userService.findById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        gamificationService.awardPointsForTask(user, points);
        return ResponseEntity.ok().build();
    }
}
