package com.example.tasks.service;

import com.example.tasks.model.Task;
import com.example.tasks.model.User;
import com.example.tasks.repository.TaskRepository;
import com.example.tasks.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public Task addTaskForUser(Long userId, Task task) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id " + userId));

        task.setUser(user);
        
        // Set default values for new fields if they're null
        if (task.getCategory() == null) {
            task.setCategory("Custom");
        }
        if (task.getPoints() == null) {
            task.setPoints(10); // Default points for custom tasks
        }
        if (task.getDayNumber() == null) {
            task.setDayNumber(1); // Default day number
        }
        
        return taskRepository.save(task);
    }

    public Task markDone(Long id) {
//        Task task = taskRepository.findById(id).orElseThrow();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id " + id));
        task.setStatus("DONE");
        task.setUpdatedAt(java.time.LocalDateTime.now());
        return taskRepository.save(task);
    }

    public Task markMissed(Long id) {
//        Task task = taskRepository.findById(id).orElseThrow();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id " + id));
        task.setStatus("MISSED");
        task.setUpdatedAt(java.time.LocalDateTime.now());
        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<Task> getByStatus(String status) {
        return taskRepository.findByStatus(status);
    }
    public List<Task> getTasksByUser(Long userId) {
        return taskRepository.findByUserId(userId);
    }

    // Fix existing tasks with null values
    public void fixExistingTasks() {
        List<Task> allTasks = taskRepository.findAll();
        for (Task task : allTasks) {
            boolean needsUpdate = false;
            
            if (task.getCategory() == null) {
                task.setCategory("Custom");
                needsUpdate = true;
            }
            if (task.getPoints() == null) {
                task.setPoints(10);
                needsUpdate = true;
            }
            if (task.getDayNumber() == null) {
                task.setDayNumber(1);
                needsUpdate = true;
            }
            
            if (needsUpdate) {
                taskRepository.save(task);
            }
        }
    }
}
