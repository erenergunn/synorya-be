package com.synorya.controller;

import com.synorya.dto.JwtResponse;
import com.synorya.dto.LoginRequest;
import com.synorya.dto.MessageResponse;
import com.synorya.dto.SignupRequest;
import com.synorya.model.Role;
import com.synorya.model.User;
import com.synorya.security.JwtUtils;
import com.synorya.security.UserPrincipal;
import com.synorya.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserService userService;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

        // Get full user details including dynamic roles
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Build dynamic roles list
        List<JwtResponse.UserDynamicRoleInfo> dynamicRolesList = user.getUserRoles().stream()
                .filter(userRole -> userRole.isActive())
                .map(userRole -> new JwtResponse.UserDynamicRoleInfo(
                    userRole.getDynamicRole().getId(),
                    userRole.getDynamicRole().getName(),
                    userRole.getDynamicRole().getCode(),
                    userRole.getAssignmentScope().toString(),
                    userRole.getDepartment() != null ? userRole.getDepartment().getName() : null,
                    userRole.getProject() != null ? userRole.getProject().getName() : null,
                    userRole.isActive()
                ))
                .toList();

        return ResponseEntity.ok(new JwtResponse(jwt,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                dynamicRolesList));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userService.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User(signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                signUpRequest.getPassword(),
                signUpRequest.getFirstName(),
                signUpRequest.getLastName());

        user.setRole(Role.USER);

        userService.createUser(user);

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
