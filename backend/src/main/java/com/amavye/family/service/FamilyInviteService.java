package com.amavye.family.service;

import com.amavye.family.dto.FamilyInviteResponse;
import com.amavye.family.entity.FamilyInvite;
import com.amavye.family.repository.FamilyInviteRepository;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import com.amavye.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class FamilyInviteService {

    private final FamilyInviteRepository inviteRepository;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public FamilyInviteService(
            FamilyInviteRepository inviteRepository,
            UserRepository userRepository
    ) {
        this.inviteRepository = inviteRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FamilyInviteResponse createInvite(UUID ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado.")
                );

        String code;

        do {
            int number = secureRandom.nextInt(100_000_000);
            code = String.format("%08d", number);

        } while (inviteRepository.existsByCodeHash(hashCode(code)));

        FamilyInvite invite = new FamilyInvite();
        invite.setOwner(owner);
        invite.setCodeHash(hashCode(code));
        invite.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        invite.setActive(true);

        inviteRepository.save(invite);

        return new FamilyInviteResponse(
                code,
                invite.getExpiresAt()
        );
    }

    private String hashCode(String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    code.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Não foi possível gerar o hash do convite.",
                    exception
            );
        }
    }

}

