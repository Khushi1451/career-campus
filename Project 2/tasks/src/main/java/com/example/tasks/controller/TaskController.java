package com.example.tasks.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.tasks.model.Task;
import com.example.tasks.service.TaskService;
import com.example.tasks.service.GamificationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks") // 👈 fixes your 404 issue
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Autowired
    private GamificationService gamificationService;

    // Create a new task
    @PostMapping("/{userId}")
    public ResponseEntity<Task> addTask(@PathVariable Long userId, @RequestBody Task task) {
        Task created = taskService.addTaskForUser(userId, task);
        return ResponseEntity.created(URI.create("/api/tasks/" + created.getId())).body(created);
    }



    // Mark as done
    @PutMapping("/{id}/done")
    public ResponseEntity<Task> markDone(@PathVariable Long id) {
        Task updated = taskService.markDone(id);
        // Award points for task completion
        if (updated != null && updated.getUser() != null) {
            gamificationService.awardPointsForTask(updated.getUser(), updated.getPoints());
        }
        return ResponseEntity.ok(updated);
    }

    // Mark as missed
    @PutMapping("/{id}/missed")
    public ResponseEntity<Task> markMissed(@PathVariable Long id) {
        Task updated = taskService.markMissed(id);
        return ResponseEntity.ok(updated);
    }

    // Get all tasks
    @GetMapping
    public ResponseEntity<List<Task>> getAll() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // Get all done tasks
    @GetMapping("/done")
    public ResponseEntity<List<Task>> getDone() {
        return ResponseEntity.ok(taskService.getByStatus("DONE"));
    }

    // Get all missed tasks
    @GetMapping("/missed")
    public ResponseEntity<List<Task>> getMissed() {
        return ResponseEntity.ok(taskService.getByStatus("MISSED"));
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Task>> getTasksByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getTasksByUser(userId));
    }

    // Fix existing tasks with null values (admin endpoint)
    @PostMapping("/fix-existing")
    public ResponseEntity<?> fixExistingTasks() {
        taskService.fixExistingTasks();
        return ResponseEntity.ok("Existing tasks have been updated with default values");
    }

}
