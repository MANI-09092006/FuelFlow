package com.fuelflow.service;

import com.fuelflow.model.AppUser;
import com.fuelflow.model.Role;
import com.fuelflow.repo.UserRepository;
import com.fuelflow.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final String managerSignupCode;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt,
                       @Value("${app.auth.manager-signup-code:}") String managerSignupCode) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.managerSignupCode = managerSignupCode;
    }

    public String login(String email, String password) {
        var user = users.findByEmailIgnoreCase(email.trim()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!user.isActive() || !encoder.matches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return jwt.generate(user);
    }

    public String register(String fullName, String email, String password, Role role, String managerCode, String stationInviteCode) {
        String normalizedEmail = email.trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        AppUser stationManager = null;
        if (role == Role.MANAGER && (managerSignupCode.isBlank() || managerCode == null
                || !java.security.MessageDigest.isEqual(managerSignupCode.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                managerCode.getBytes(java.nio.charset.StandardCharsets.UTF_8)))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A valid manager registration code is required");
        }
        if (role == Role.ATTENDANT) {
            if (stationInviteCode == null || stationInviteCode.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter your station invitation code from your Manager");
            stationManager = users.findByWorkerInviteCodeIgnoreCase(stationInviteCode.trim()).orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid station invitation code"));
            if (stationManager.getRole() != Role.MANAGER || !stationManager.isActive()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid station invitation code");
        }
        AppUser user = new AppUser();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(encoder.encode(password));
        user.setRole(role);
        user.setActive(true);
        if (role == Role.MANAGER) user.setWorkerInviteCode(java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(java.util.Locale.ROOT));
        else user.setManagerId(stationManager.getId());
        return jwt.generate(users.save(user));
    }
}
