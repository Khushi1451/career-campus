package com.example.tasks.controller;

import com.example.tasks.model.Roadmap;
import com.example.tasks.model.Task;
import com.example.tasks.model.User;
import com.example.tasks.service.RoadmapService;
import com.example.tasks.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roadmaps")
public class RoadmapController {

    @Autowired
    private RoadmapService roadmapService;

    @Autowired
    private UserService userService;

    // Get roadmaps by skill level and goal
    @GetMapping
    public ResponseEntity<List<Roadmap>> getRoadmaps(
            @RequestParam String skillLevel,
            @RequestParam String goal) {
        List<Roadmap> roadmaps = roadmapService.getRoadmapsBySkillAndGoal(skillLevel, goal);
        return ResponseEntity.ok(roadmaps);
    }

    // Generate suggested tasks for a user
    @GetMapping("/user/{userId}/suggestions")
    public ResponseEntity<List<Task>> getSuggestedTasks(@PathVariable Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        List<Task> suggestedTasks = roadmapService.generateSuggestedTasks(user);
        return ResponseEntity.ok(suggestedTasks);
    }

    // Get user's roadmap statistics
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<Map<String, Object>> getUserStats(@PathVariable Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> stats = roadmapService.getRoadmapStats(user);
        return ResponseEntity.ok(stats);
    }

    // Regenerate tasks for a user
    @PostMapping("/user/{userId}/regenerate")
    public ResponseEntity<List<Task>> regenerateTasks(@PathVariable Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        List<Task> newTasks = roadmapService.regenerateTasks(user);
        return ResponseEntity.ok(newTasks);
    }
}
