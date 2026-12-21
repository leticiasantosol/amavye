package com.amavye.user.service;

import com.amavye.auth.dto.RegisterRequest;
import com.amavye.common.exception.EmailAlreadyExistsException;
import com.amavye.common.exception.ResourceNotFoundException;
import com.amavye.user.dto.AuthenticatedUserResponse;
import com.amavye.user.dto.UserResponse;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Este e-mail já está cadastrado."
            );
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    public AuthenticatedUserResponse getAuthenticatedUser(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        return new AuthenticatedUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}