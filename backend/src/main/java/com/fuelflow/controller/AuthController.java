package com.fuelflow.controller;

import com.fuelflow.model.Role;
import com.fuelflow.repo.UserRepository;
import com.fuelflow.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {
    private final AuthService auth;
    private final UserRepository users;

    public AuthController(AuthService auth, UserRepository users) {
        this.auth = auth;
        this.users = users;
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @Email @NotBlank @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull Role role,
            String managerCode,
            String stationInviteCode) {}

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request) {
        return Map.of("token", auth.login(request.email(), request.password()));
    }

    @PostMapping("/register")
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request) {
        return Map.of("token", auth.register(request.fullName(), request.email(), request.password(),
                request.role(), request.managerCode(), request.stationInviteCode()));
    }

    @GetMapping("/me")
    public Object me(Principal principal) {
        var user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        Map<String,Object> profile=new java.util.LinkedHashMap<>();
        profile.put("id",user.getId());profile.put("email",user.getEmail());profile.put("name",user.getFullName());profile.put("role",user.getRole().name());
        if(user.getRole()==Role.MANAGER) profile.put("workerInviteCode",user.getWorkerInviteCode());
        return profile;
    }
}
