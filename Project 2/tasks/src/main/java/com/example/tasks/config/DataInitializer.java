package com.example.tasks.config;

import com.example.tasks.model.Roadmap;
import com.example.tasks.service.GamificationService;
import com.example.tasks.service.RoadmapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private GamificationService gamificationService;

    @Autowired
    private com.example.tasks.repository.RoadmapRepository roadmapRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize default badges
        gamificationService.initializeDefaultBadges();
        
        // Initialize default roadmaps
        initializeDefaultRoadmaps();
    }

    private void initializeDefaultRoadmaps() {
        if (roadmapRepository.count() == 0) {
            // Beginner Internship Roadmaps
            roadmapRepository.save(new Roadmap("beginner", "internship", "DSA Fundamentals", "Learn basic data structures and algorithms", 30, "DSA"));
            roadmapRepository.save(new Roadmap("beginner", "internship", "Web Development Basics", "Build simple web applications", 45, "Projects"));
            roadmapRepository.save(new Roadmap("beginner", "internship", "Resume Building", "Create a professional resume", 15, "Resume"));
            roadmapRepository.save(new Roadmap("beginner", "internship", "Interview Preparation", "Prepare for technical interviews", 20, "Interview Prep"));

            // Beginner Placement Roadmaps
            roadmapRepository.save(new Roadmap("beginner", "placement", "Advanced DSA", "Master data structures and algorithms", 60, "DSA"));
            roadmapRepository.save(new Roadmap("beginner", "placement", "Full-Stack Projects", "Build comprehensive web applications", 90, "Projects"));
            roadmapRepository.save(new Roadmap("beginner", "placement", "Professional Resume", "Create an outstanding resume", 20, "Resume"));
            roadmapRepository.save(new Roadmap("beginner", "placement", "Advanced Interview Prep", "Prepare for challenging interviews", 30, "Interview Prep"));

            // Medium Internship Roadmaps
            roadmapRepository.save(new Roadmap("medium", "internship", "Advanced Algorithms", "Solve complex algorithmic problems", 45, "DSA"));
            roadmapRepository.save(new Roadmap("medium", "internship", "System Design", "Learn system design principles", 60, "Projects"));
            roadmapRepository.save(new Roadmap("medium", "internship", "Portfolio Development", "Build a strong portfolio", 30, "Resume"));
            roadmapRepository.save(new Roadmap("medium", "internship", "Behavioral Interview Prep", "Master behavioral questions", 25, "Interview Prep"));

            // Medium Placement Roadmaps
            roadmapRepository.save(new Roadmap("medium", "placement", "Competitive Programming", "Excel in competitive programming", 90, "DSA"));
            roadmapRepository.save(new Roadmap("medium", "placement", "Enterprise Projects", "Build large-scale applications", 120, "Projects"));
            roadmapRepository.save(new Roadmap("medium", "placement", "Leadership Resume", "Create a leadership-focused resume", 25, "Resume"));
            roadmapRepository.save(new Roadmap("medium", "placement", "Executive Interview Prep", "Prepare for senior-level interviews", 40, "Interview Prep"));
        }
    }
}
