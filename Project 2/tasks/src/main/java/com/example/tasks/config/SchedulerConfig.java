package com.example.tasks.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.tasks.repository.TaskRepository;


@Component
public class SchedulerConfig {


    private final Logger logger = LoggerFactory.getLogger(SchedulerConfig.class);
    private final TaskRepository taskRepository;


    public SchedulerConfig(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }


    // every 60 seconds — change timing as you wish (use cron or fixedRate)
    @Scheduled(fixedRateString = "60000")
    public void remindMissedTasks() {
        long missedCount = taskRepository.countByStatus("MISSED");
        if (missedCount > 0) {
            logger.info("Reminder: You have missed tasks! (count={})", missedCount);
        }
    }
}
