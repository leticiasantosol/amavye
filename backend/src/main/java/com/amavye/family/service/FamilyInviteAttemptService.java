package com.amavye.family.service;

import com.amavye.family.entity.FamilyInviteAttempt;
import com.amavye.family.repository.FamilyInviteAttemptRepository;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FamilyInviteAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final int WINDOW_MINUTES = 15;
    private static final int BLOCK_MINUTES = 15;

    private final FamilyInviteAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    public FamilyInviteAttemptService(
            FamilyInviteAttemptRepository attemptRepository,
            UserRepository userRepository
    ) {
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public void checkBlocked(UUID userId) {
        attemptRepository.findByUserId(userId).ifPresent(attempt -> {
            LocalDateTime now = LocalDateTime.now();

            if (attempt.getBlockedUntil() != null
                    && now.isBefore(attempt.getBlockedUntil())) {
                throw new IllegalArgumentException(
                        "Muitas tentativas. Tente novamente mais tarde."
                );
            }
        });
    }

    @Transactional
    public void registerFailedAttempt(UUID userId) {
        LocalDateTime now = LocalDateTime.now();

        FamilyInviteAttempt attempt = attemptRepository
                .findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Usuário não encontrado."
                                    )
                            );

                    FamilyInviteAttempt newAttempt =
                            new FamilyInviteAttempt();

                    newAttempt.setUser(user);
                    newAttempt.setWindowStartedAt(now);

                    return newAttempt;
                });

        if (now.isAfter(
                attempt.getWindowStartedAt()
                        .plusMinutes(WINDOW_MINUTES))) {

            attempt.setFailedAttempts(0);
            attempt.setWindowStartedAt(now);
            attempt.setBlockedUntil(null);
        }

        int failedAttempts = attempt.getFailedAttempts() + 1;
        attempt.setFailedAttempts(failedAttempts);

        if (failedAttempts >= MAX_ATTEMPTS) {
            attempt.setBlockedUntil(now.plusMinutes(BLOCK_MINUTES));
        }

        attemptRepository.save(attempt);
    }

    @Transactional
    public void resetAttempts(UUID userId) {
        attemptRepository.findByUserId(userId).ifPresent(attempt -> {
            attempt.setFailedAttempts(0);
            attempt.setWindowStartedAt(LocalDateTime.now());
            attempt.setBlockedUntil(null);
            attemptRepository.save(attempt);
        });
    }
}

