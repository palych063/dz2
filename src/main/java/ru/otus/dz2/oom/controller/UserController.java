package ru.otus.dz2.oom.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ru.otus.dz2.oom.entity.User;
import ru.otus.dz2.oom.repository.UserRepository;
import ru.otus.dz2.oom.service.UserCacheService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserCacheService userCacheService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationRequest request) {
        try {
            if (request.getLogin() == null || request.getLogin().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Login is required");
            }

            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Password is required");
            }

            if (userRepository.existsByLogin(request.getLogin())) {
                return ResponseEntity.badRequest().body("User with this login already exists");
            }

            User user = new User(request.getLogin(), request.getPassword());
            User savedUser = userRepository.save(user);

            Map<String, Object> response = new HashMap<>();
            response.put("id", savedUser.getId());
            response.put("login", savedUser.getLogin());
            response.put("createdAt", savedUser.getCreatedAt());
            response.put("message", "User registered successfully");

            String cacheKey = "user_" + savedUser.getId();
            //userCacheService.putInCache(cacheKey, savedUser);
            //userCacheService.addToMemoryLeak();

            log.debug("Request saved");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Registration failed: " + e.getMessage());
        }
    }

    @GetMapping("/cache/{id}")
    public ResponseEntity<?> getUserFromCache(@PathVariable Long id) {
        String cacheKey = "user_" + id;
        Object user = userCacheService.getFromCache(cacheKey);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        userCacheService.addToMemoryLeak();

        return ResponseEntity.ok(user);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("cacheSize", userCacheService.getCacheSize());
        status.put("totalUsers", userRepository.count());
        return ResponseEntity.ok(status);
    }

    public static class UserRegistrationRequest {
        private String login;
        private String password;

        public String getLogin() {
            return login;
        }

        public void setLogin(String login) {
            this.login = login;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}