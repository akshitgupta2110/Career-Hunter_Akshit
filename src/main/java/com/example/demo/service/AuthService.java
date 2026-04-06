package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.dto.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Register a new user
     */
    public User signup(String name, String email, String password) throws Exception {
        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            throw new Exception("Email already registered");
        }

        // Create new user
        User user = new User(email, name, password);
        return userRepository.save(user);
    }

    /**
     * Login user with email and password
     */
    public User login(String email, String password) throws Exception {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            throw new Exception("User not found");
        }

        User user = userOptional.get();
        
        // In production, use BCrypt or similar to compare passwords
        if (!user.getPassword().equals(password)) {
            throw new Exception("Invalid password");
        }

        return user;
    }

    /**
     * Generate a simple JWT token (in production, use proper JWT library)
     */
    public String generateToken(User user) {
        // Simple token generation - in production, use JWT with proper signing
        return user.getId() + ":" + UUID.randomUUID().toString();
    }

    /**
     * Connect LinkedIn account
     */
    public User connectLinkedIn(Long userId, String linkedinUrl) throws Exception {
        Optional<User> userOptional = userRepository.findById(userId);
        
        if (userOptional.isEmpty()) {
            throw new Exception("User not found");
        }

        User user = userOptional.get();
        user.setLinkedinUrl(linkedinUrl);
        user.setLinkedinConnected(true);
        
        return userRepository.save(user);
    }

    /**
     * Connect Naukri account
     */
    public User connectNaukri(Long userId, String naukriUrl) throws Exception {
        Optional<User> userOptional = userRepository.findById(userId);
        
        if (userOptional.isEmpty()) {
            throw new Exception("User not found");
        }

        User user = userOptional.get();
        user.setNaukriUrl(naukriUrl);
        user.setNaukriConnected(true);
        
        return userRepository.save(user);
    }

    /**
     * Convert User entity to UserResponse DTO
     */
    public UserResponse convertToResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getLinkedinConnected(),
            user.getNaukriConnected(),
            user.getLinkedinUrl(),
            user.getNaukriUrl()
        );
    }

    /**
     * Get user by ID
     */
    public User getUserById(Long userId) throws Exception {
        return userRepository.findById(userId)
            .orElseThrow(() -> new Exception("User not found"));
    }
}
