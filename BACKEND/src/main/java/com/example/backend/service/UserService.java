package com.example.backend.service;

import com.example.backend.dto.UserRegistrationRequest;
import com.example.backend.dto.UserResponse;
import com.example.backend.model.AppUser;
import com.example.backend.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(UserRegistrationRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new UserAlreadyExistsException("El nombre de usuario ya está registrado");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("El correo ya está registrado");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        AppUser user = userRepository.save(new AppUser(username, email, passwordHash));

        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }
}
