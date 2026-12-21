package com.amavye.auth.service;

import com.amavye.auth.dto.LoginRequest;
import com.amavye.common.exception.InvalidCredentialsException;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "E-mail ou senha inválidos."
                ));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {
            throw new InvalidCredentialsException(
                    "E-mail ou senha inválidos."
            );
        }

        return jwtService.generateToken(user);
    }
}
