package com.skillforge.service;

import com.skillforge.dto.JwtResponse;
import com.skillforge.dto.LoginRequest;
import com.skillforge.dto.RegisterRequest;
import com.skillforge.entity.Role;
import com.skillforge.entity.StudentProfile;
import com.skillforge.entity.User;
import com.skillforge.entity.UserRole;
import com.skillforge.repository.RoleRepository;
import com.skillforge.repository.StudentProfileRepository;
import com.skillforge.repository.UserRepository;
import com.skillforge.security.jwt.JwtUtils;
import com.skillforge.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Transactional
    public void registerUser(RegisterRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Create new user's account
        User user = User.builder()
                .email(signUpRequest.getEmail())
                .password(encoder.encode(signUpRequest.getPassword()))
                .build();

        Set<String> strRoles = signUpRequest.getRole();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null) {
            Role studentRole = roleRepository.findByName(UserRole.ROLE_STUDENT)
                    .orElseGet(() -> {
                        Role r = new Role(null, UserRole.ROLE_STUDENT);
                        return roleRepository.save(r);
                    });
            roles.add(studentRole);
        } else {
            strRoles.forEach(role -> {
                switch (role.toLowerCase()) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(UserRole.ROLE_ADMIN)
                                .orElseGet(() -> roleRepository.save(new Role(null, UserRole.ROLE_ADMIN)));
                        roles.add(adminRole);
                        break;
                    case "counselor":
                        Role counselorRole = roleRepository.findByName(UserRole.ROLE_COUNSELOR)
                                .orElseGet(() -> roleRepository.save(new Role(null, UserRole.ROLE_COUNSELOR)));
                        roles.add(counselorRole);
                        break;
                    default:
                        Role studentRole = roleRepository.findByName(UserRole.ROLE_STUDENT)
                                .orElseGet(() -> roleRepository.save(new Role(null, UserRole.ROLE_STUDENT)));
                        roles.add(studentRole);
                }
            });
        }

        user.setRoles(roles);
        User savedUser = userRepository.save(user);

        // Create and associate StudentProfile
        StudentProfile profile = StudentProfile.builder()
                .user(savedUser)
                .name(signUpRequest.getName())
                .education(signUpRequest.getEducation())
                .college(signUpRequest.getCollege())
                .degree(signUpRequest.getDegree())
                .year(signUpRequest.getYear())
                .targetCareer(signUpRequest.getTargetCareer())
                .currentXp(0)
                .currentLevel(1)
                .build();

        studentProfileRepository.save(profile);
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername(), roles);
    }
}
