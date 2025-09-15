package com.example.tasks.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tasks.model.Task;
import java.util.List;


public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(String status);
    long countByStatus(String status);
    List<Task> findByUserId(Long userId);
    List<Task> findByUser(com.example.tasks.model.User user);
}
