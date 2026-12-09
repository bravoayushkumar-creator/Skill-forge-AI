package com.skillforge.controller;

import com.skillforge.dto.*;
import com.skillforge.entity.StudentProfile;
import com.skillforge.entity.User;
import com.skillforge.repository.StudentProfileRepository;
import com.skillforge.repository.UserRepository;
import com.skillforge.service.AuthService;
import com.skillforge.service.StudentAssistantContextService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentAssistantContextService assistantContextService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest signUpRequest) {
        try {
            authService.registerUser(signUpRequest);
            return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(401).body(new MessageResponse("Unauthorized: Please log in first."));
        }

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current user not found."));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        StudentProfileDto profileDto = null;
        if (profile != null) {
            profileDto = StudentProfileDto.builder()
                    .name(profile.getName())
                    .education(profile.getEducation())
                    .college(profile.getCollege())
                    .degree(profile.getDegree())
                    .year(profile.getYear())
                    .targetCareer(profile.getTargetCareer())
                    .currentXp(profile.getCurrentXp())
                    .currentLevel(profile.getCurrentLevel())
                    .build();
        }

        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        UserMeResponse meResponse = UserMeResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .roles(roles)
                .profile(profileDto)
                .build();

        return ResponseEntity.ok(meResponse);
    }

    @Autowired
    private com.skillforge.ai.AIServiceDispatcher aiServiceDispatcher;

    @GetMapping("/ai-status")
    public ResponseEntity<?> getAiStatus() {
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("configured", aiServiceDispatcher.isApiKeyConfigured());
        response.put("provider", aiServiceDispatcher.getActiveProviderName());
        response.put("model", "gemini-1.5-flash");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/ai-chat")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> askAiChat(@RequestBody Map<String, Object> request) {
        Object msgObj = request.get("message");
        String userMessage = msgObj != null ? msgObj.toString().trim() : "";
        if (userMessage.isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Message cannot be empty."));
        }

        String fallbackCareer = request.get("targetCareer") != null ? request.get("targetCareer").toString() : "Software Engineer";
        Integer fallbackReadiness = 50;
        try {
            if (request.get("readinessScore") != null) {
                fallbackReadiness = Integer.parseInt(String.valueOf(request.get("readinessScore")));
            }
        } catch (Exception ignored) {}

        String authEmail = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            authEmail = auth.getName();
        }

        Map<String, Object> fullContext = assistantContextService.buildFullContext(authEmail, fallbackCareer, fallbackReadiness);
        String targetCareer = String.valueOf(fullContext.getOrDefault("targetCareer", fallbackCareer));
        Integer readinessScore = fullContext.get("readinessScore") instanceof Number n ? n.intValue() : fallbackReadiness;
        List<String> topGaps = fullContext.get("topGaps") instanceof List<?> l ? l.stream().map(Object::toString).collect(Collectors.toList()) : List.of();
        List<String> currentSkills = fullContext.get("currentSkills") instanceof List<?> l ? l.stream().map(Object::toString).collect(Collectors.toList()) : List.of();

        List<Map<String, String>> history = new ArrayList<>();
        Object rawHistory = request.get("history");
        if (rawHistory instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> m) {
                    Object s = m.get("sender");
                    Object t = m.get("text");
                    if (t != null) {
                        history.add(Map.of(
                                "sender", s != null ? s.toString() : "user",
                                "text", t.toString()
                        ));
                    }
                }
            }
        }

        Map<String, String> aiResponse = aiServiceDispatcher.askCareerAssistant(
                userMessage, targetCareer, readinessScore, topGaps, currentSkills, history, fullContext
        );
        return ResponseEntity.ok(aiResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new MessageResponse("Logged out successfully."));
    }
}
