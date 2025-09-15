package com.example.tasks.service;

import com.example.tasks.model.Roadmap;
import com.example.tasks.model.Task;
import com.example.tasks.model.User;
import com.example.tasks.repository.RoadmapRepository;
import com.example.tasks.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class RoadmapService {

    @Autowired
    private RoadmapRepository roadmapRepository;

    @Autowired
    private TaskRepository taskRepository;

    // Get roadmaps for a specific skill level and goal
    public List<Roadmap> getRoadmapsBySkillAndGoal(String skillLevel, String goal) {
        return roadmapRepository.findBySkillLevelAndGoal(skillLevel, goal);
    }

    // Generate suggested tasks based on user's roadmap
    public List<Task> generateSuggestedTasks(User user) {
        // Check if tasks have already been generated for this user
        List<Task> existingTasks = taskRepository.findByUser(user);
        if (!existingTasks.isEmpty()) {
            // Return existing tasks instead of generating new ones
            return existingTasks;
        }
        
        List<Task> suggestedTasks = new ArrayList<>();
        List<Roadmap> userRoadmaps = roadmapRepository.findBySkillLevelAndGoal(user.getSkillLevel(), user.getGoal());
        
        for (Roadmap roadmap : userRoadmaps) {
            List<Task> roadmapTasks = generateTasksForRoadmap(user, roadmap);
            suggestedTasks.addAll(roadmapTasks);
        }
        
        return suggestedTasks;
    }

    // Regenerate tasks for a user (clears existing and creates new ones)
    public List<Task> regenerateTasks(User user) {
        // Delete existing tasks for this user
        List<Task> existingTasks = taskRepository.findByUser(user);
        for (Task task : existingTasks) {
            taskRepository.delete(task);
        }
        
        // Generate new tasks
        return generateSuggestedTasks(user);
    }

    // Generate tasks for a specific roadmap
    private List<Task> generateTasksForRoadmap(User user, Roadmap roadmap) {
        List<Task> tasks = new ArrayList<>();
        
        // Generate tasks based on roadmap category
        switch (roadmap.getCategory()) {
            case "DSA":
                tasks.addAll(generateDSATasks(user, roadmap));
                break;
            case "Projects":
                tasks.addAll(generateProjectTasks(user, roadmap));
                break;
            case "Resume":
                tasks.addAll(generateResumeTasks(user, roadmap));
                break;
            case "Interview Prep":
                tasks.addAll(generateInterviewTasks(user, roadmap));
                break;
        }
        
        // Save all generated tasks to the database
        for (Task task : tasks) {
            taskRepository.save(task);
        }
        
        return tasks;
    }

    // Generate DSA tasks
    private List<Task> generateDSATasks(User user, Roadmap roadmap) {
        List<Task> tasks = new ArrayList<>();
        
        if ("beginner".equals(user.getSkillLevel())) {
            tasks.add(createTask(user, roadmap, "Arrays & Strings", "Solve 5 basic array problems on LeetCode", "DSA", "https://leetcode.com/problemset/all/?difficulty=EASY&tags=array", 10, 1));
            tasks.add(createTask(user, roadmap, "Basic Sorting", "Learn and implement Bubble Sort, Selection Sort", "DSA", "https://www.geeksforgeeks.org/sorting-algorithms/", 15, 2));
            tasks.add(createTask(user, roadmap, "Linked Lists", "Understand and implement basic linked list operations", "DSA", "https://www.geeksforgeeks.org/data-structures/linked-list/", 20, 3));
        } else {
            tasks.add(createTask(user, roadmap, "Advanced Arrays", "Solve 10 medium array problems on LeetCode", "DSA", "https://leetcode.com/problemset/all/?difficulty=MEDIUM&tags=array", 25, 1));
            tasks.add(createTask(user, roadmap, "Dynamic Programming", "Learn DP concepts and solve 5 problems", "DSA", "https://leetcode.com/problemset/all/?tags=dynamic-programming", 30, 2));
            tasks.add(createTask(user, roadmap, "Graph Algorithms", "Implement BFS and DFS algorithms", "DSA", "https://www.geeksforgeeks.org/graph-data-structure-and-algorithms/", 35, 3));
        }
        
        return tasks;
    }

    // Generate Project tasks
    private List<Task> generateProjectTasks(User user, Roadmap roadmap) {
        List<Task> tasks = new ArrayList<>();
        
        if ("beginner".equals(user.getSkillLevel())) {
            tasks.add(createTask(user, roadmap, "Calculator App", "Build a simple calculator using HTML, CSS, JavaScript", "Projects", "https://www.youtube.com/watch?v=j59qQ7YWLxw", 20, 1));
            tasks.add(createTask(user, roadmap, "Todo List", "Create a todo list application with CRUD operations", "Projects", "https://www.youtube.com/watch?v=Ttf3CEsEwMQ", 25, 2));
        } else {
            tasks.add(createTask(user, roadmap, "E-commerce Website", "Build a full-stack e-commerce site with user authentication", "Projects", "https://www.youtube.com/watch?v=1NrHkjlWVhM", 40, 1));
            tasks.add(createTask(user, roadmap, "Social Media Clone", "Create a social media platform with real-time features", "Projects", "https://www.youtube.com/watch?v=ngc9gnGgUdA", 50, 2));
        }
        
        return tasks;
    }

    // Generate Resume tasks
    private List<Task> generateResumeTasks(User user, Roadmap roadmap) {
        List<Task> tasks = new ArrayList<>();
        
        tasks.add(createTask(user, roadmap, "Resume Template", "Choose and customize a professional resume template", "Resume", "https://www.overleaf.com/gallery/tagged/cv", 15, 1));
        tasks.add(createTask(user, roadmap, "Skills Section", "List all technical skills with proficiency levels", "Resume", "https://www.indeed.com/career-advice/resumes-cover-letters/resume-skills", 10, 2));
        tasks.add(createTask(user, roadmap, "Project Descriptions", "Write detailed descriptions for 3-5 projects", "Resume", "https://www.indeed.com/career-advice/resumes-cover-letters/project-descriptions", 20, 3));
        
        return tasks;
    }

    // Generate Interview Prep tasks
    private List<Task> generateInterviewTasks(User user, Roadmap roadmap) {
        List<Task> tasks = new ArrayList<>();
        
        tasks.add(createTask(user, roadmap, "Behavioral Questions", "Prepare answers for common behavioral questions", "Interview Prep", "https://www.indeed.com/career-advice/interviewing/behavioral-interview-questions", 15, 1));
        tasks.add(createTask(user, roadmap, "Technical Questions", "Practice coding problems and system design", "Interview Prep", "https://leetcode.com/problemset/all/", 25, 2));
        tasks.add(createTask(user, roadmap, "Mock Interview", "Schedule a mock interview with a friend or mentor", "Interview Prep", "https://www.pramp.com/", 30, 3));
        
        return tasks;
    }

    // Helper method to create a task
    private Task createTask(User user, Roadmap roadmap, String subject, String description, String category, String resourceLink, Integer points, Integer dayNumber) {
        Task task = new Task();
        task.setUser(user);
        task.setRoadmap(roadmap);
        task.setSubject(subject);
        task.setDescription(description);
        task.setCategory(category);
        task.setResourceLink(resourceLink);
        task.setPoints(points);
        task.setDayNumber(dayNumber);
        task.setStatus("PENDING");
        return task;
    }

    // Get roadmap statistics for a user
    public Map<String, Object> getRoadmapStats(User user) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Task> userTasks = taskRepository.findByUser(user);
        long totalTasks = userTasks.size();
        long completedTasks = userTasks.stream().filter(task -> "DONE".equals(task.getStatus())).count();
        long totalPoints = userTasks.stream().filter(task -> "DONE".equals(task.getStatus())).mapToInt(Task::getPoints).sum();
        
        stats.put("totalTasks", totalTasks);
        stats.put("completedTasks", completedTasks);
        stats.put("totalPoints", totalPoints);
        stats.put("completionRate", totalTasks > 0 ? (double) completedTasks / totalTasks * 100 : 0);
        
        return stats;
    }
}
