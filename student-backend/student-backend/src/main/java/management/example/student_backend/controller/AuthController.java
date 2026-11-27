package management.example.student_backend.controller;

import management.example.student_backend.model.User;
import management.example.student_backend.repository.UserRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository repository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public AuthController(UserRepository repository) {
        this.repository = repository;
    }

    // Signup
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {

        if (repository.findByEmail(user.getEmail()).isPresent()) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email already exists")
            );
        }

        user.setPassword(
                encoder.encode(user.getPassword())
        );

        repository.save(user);

        return ResponseEntity.ok(
                Map.of("message", "Registration successful")
        );
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        User existingUser = repository
                .findByEmail(user.getEmail())
                .orElse(null);

        if (existingUser == null ||
                !encoder.matches(
                        user.getPassword(),
                        existingUser.getPassword()
                )) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "Invalid email or password"
                    ));
        }

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "id", existingUser.getId(),
                        "name", existingUser.getName(),
                        "email", existingUser.getEmail()
                )
        );
    }
}
