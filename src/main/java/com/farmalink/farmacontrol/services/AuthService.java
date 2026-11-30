package com.farmalink.farmacontrol.services;

import com.farmalink.farmacontrol.dto.LoginDTO;
import com.farmalink.farmacontrol.dto.UserDTO;
import com.farmalink.farmacontrol.entities.User;
import com.farmalink.farmacontrol.repositories.UserRepository;
import com.farmalink.farmacontrol.services.exceptions.InvalidCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserDTO login(LoginDTO dto) {
        if (dto.login() == null || dto.login().isBlank()) {
            throw new IllegalArgumentException("Insert login");
        }
        if (dto.password() == null || dto.password().isBlank()) {
            throw new IllegalArgumentException("Insert password");
        }
        User user = userRepository.findByLogin(dto.login())
                .filter(User::isActive)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(dto.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new UserDTO(user);
    }
}