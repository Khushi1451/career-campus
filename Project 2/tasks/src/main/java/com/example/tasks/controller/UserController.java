package com.example.tasks.controller;

import com.example.tasks.model.User;
import com.example.tasks.service.UserService;
import com.example.tasks.service.GamificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private GamificationService gamificationService;

    // Register new user
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            User savedUser = userService.registerUser(user);
            return ResponseEntity.ok(savedUser); // 200 OK with saved user details
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }


    // Login user
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User user) {
        User loggedInUser = userService.findByEmailAndPassword(user.getEmail(), user.getPassword());
        if (loggedInUser != null) {
            // Update user streak on login
            gamificationService.updateUserStreak(loggedInUser);
            // Fetch the updated user from database to get the latest streak and lastLoginDate
            User updatedUser = userService.findById(loggedInUser.getId());
            return ResponseEntity.ok(updatedUser); // return updated user object with current streak
        } else {
            return ResponseEntity.status(401).body("Invalid Credentials");
        }
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            if (user != null) {
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

}