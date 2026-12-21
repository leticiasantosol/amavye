package com.amavye.family.service;

import com.amavye.common.exception.ResourceNotFoundException;
import com.amavye.family.dto.FamilyLinkRequest;
import com.amavye.family.dto.FamilyLinkResponse;
import com.amavye.family.entity.FamilyInvite;
import com.amavye.family.entity.FamilyLink;
import com.amavye.family.entity.FamilyLinkAudit;
import com.amavye.family.entity.FamilyLinkStatus;
import com.amavye.family.repository.FamilyInviteRepository;
import com.amavye.family.repository.FamilyLinkAuditRepository;
import com.amavye.family.repository.FamilyLinkRepository;
import com.amavye.family.entity.FamilyPermission;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class FamilyLinkService {

    private final FamilyInviteRepository inviteRepository;
    private final FamilyLinkRepository linkRepository;
    private final UserRepository userRepository;
    private final FamilyInviteAttemptService attemptService;
    private final FamilyLinkAuditRepository auditRepository;

    public FamilyLinkService(
            FamilyInviteRepository inviteRepository,
            FamilyLinkRepository linkRepository,
            UserRepository userRepository,
            FamilyInviteAttemptService attemptService,
            FamilyLinkAuditRepository auditRepository
    ) {
        this.inviteRepository = inviteRepository;
        this.linkRepository = linkRepository;
        this.userRepository = userRepository;
        this.attemptService = attemptService;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public FamilyLinkResponse requestLink(
            FamilyLinkRequest request,
            UUID familyMemberId
    ) {
        attemptService.checkBlocked(familyMemberId);

        String codeHash = hashCode(request.getCode());

        FamilyInvite invite = inviteRepository
                .findByCodeHashAndActiveTrue(codeHash)
                .orElse(null);

        if (invite == null
                || invite.getUsedAt() != null
                || !invite.getExpiresAt().isAfter(LocalDateTime.now())) {

            attemptService.registerFailedAttempt(familyMemberId);

            throw new IllegalArgumentException(
                    "Código de convite inválido ou expirado."
            );
        }

        UUID ownerId = invite.getOwner().getId();

        if (ownerId.equals(familyMemberId)) {
            throw new IllegalArgumentException(
                    "Você não pode solicitar vínculo com sua própria conta."
            );
        }

        User familyMember = userRepository.findById(familyMemberId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado.")
                );

        boolean alreadyLinked = linkRepository
                .findByOwnerIdAndFamilyMemberIdAndStatus(
                        ownerId,
                        familyMemberId,
                        FamilyLinkStatus.ACTIVE
                ).isPresent();

        boolean alreadyPending = linkRepository
                .findByOwnerIdAndFamilyMemberIdAndStatus(
                        ownerId,
                        familyMemberId,
                        FamilyLinkStatus.PENDING
                ).isPresent();

        if (alreadyLinked || alreadyPending) {
            throw new IllegalArgumentException(
                    "Já existe um vínculo ativo ou uma solicitação pendente."
            );
        }

        FamilyLink link = new FamilyLink();
        link.setOwner(invite.getOwner());
        link.setFamilyMember(familyMember);
        link.setStatus(FamilyLinkStatus.PENDING);
        link.setPermission(null);

        linkRepository.save(link);

        registerAudit(
                link,
                familyMemberId,
                "REQUESTED",
                null,
                FamilyLinkStatus.PENDING,
                null,
                null
        );

        invite.setUsedAt(LocalDateTime.now());
        invite.setActive(false);
        inviteRepository.save(invite);

        attemptService.resetAttempts(familyMemberId);

        return new FamilyLinkResponse(
                link.getId(),
                ownerId,
                familyMemberId,
                link.getPermission(),
                link.getStatus(),
                link.getCreatedAt(),
                link.getRevokedAt()
        );
    }


    @Transactional
    public FamilyLinkResponse approveLink(
            UUID linkId,
            UUID ownerId,
            FamilyPermission permission
    ) {
        FamilyLink link = linkRepository
                .findByIdAndOwnerId(linkId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Solicitação de vínculo não encontrada."
                        )
                );

        if (link.getStatus() != FamilyLinkStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Esta solicitação não está pendente."
            );
        }

        FamilyLinkStatus previousStatus = link.getStatus();
        FamilyPermission previousPermission = link.getPermission();

        if (permission == null) {
            throw new IllegalArgumentException(
                    "É necessário selecionar um nível de permissão."
            );
        }

        long activeLinks = linkRepository.countByOwnerIdAndStatus(
                ownerId,
                FamilyLinkStatus.ACTIVE
        );

        if (activeLinks >= 2) {
            throw new IllegalArgumentException(
                    "A conta já possui o limite de dois familiares ativos."
            );
        }

        link.setPermission(permission);
        link.setStatus(FamilyLinkStatus.ACTIVE);

        linkRepository.save(link);

        registerAudit(
                link,
                ownerId,
                "APPROVED",
                previousStatus,
                FamilyLinkStatus.ACTIVE,
                previousPermission,
                permission
        );

        return new FamilyLinkResponse(
                link.getId(),
                ownerId,
                link.getFamilyMember().getId(),
                link.getPermission(),
                link.getStatus(),
                link.getCreatedAt(),
                link.getRevokedAt()
        );
    }

    @Transactional
    public FamilyLinkResponse rejectLink(
            UUID linkId,
            UUID ownerId
    ) {
        FamilyLink link = linkRepository
                .findByIdAndOwnerId(linkId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Solicitação de vínculo não encontrada."
                        )
                );

        if (link.getStatus() != FamilyLinkStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Esta solicitação não está pendente."
            );
        }

        FamilyLinkStatus previousStatus = link.getStatus();
        FamilyPermission previousPermission = link.getPermission();

        link.setStatus(FamilyLinkStatus.REJECTED);

        linkRepository.save(link);

        registerAudit(
                link,
                ownerId,
                "REJECTED",
                previousStatus,
                FamilyLinkStatus.REJECTED,
                previousPermission,
                link.getPermission()
        );

        return new FamilyLinkResponse(
                link.getId(),
                ownerId,
                link.getFamilyMember().getId(),
                link.getPermission(),
                link.getStatus(),
                link.getCreatedAt(),
                link.getRevokedAt()
        );
    }

    @Transactional
    public FamilyLinkResponse revokeLink(
            UUID linkId,
            UUID ownerId
    ) {
        FamilyLink link = linkRepository
                .findByIdAndOwnerId(linkId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vínculo familiar não encontrado."
                        )
                );

        if (link.getStatus() != FamilyLinkStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Apenas vínculos ativos podem ser revogados."
            );
        }

        FamilyLinkStatus previousStatus = link.getStatus();
        FamilyPermission previousPermission = link.getPermission();

        link.setStatus(FamilyLinkStatus.REVOKED);
        link.setRevokedAt(LocalDateTime.now());

        linkRepository.save(link);

        registerAudit(
                link,
                ownerId,
                "REVOKED",
                previousStatus,
                FamilyLinkStatus.REVOKED,
                previousPermission,
                link.getPermission()
        );

        return new FamilyLinkResponse(
                link.getId(),
                ownerId,
                link.getFamilyMember().getId(),
                link.getPermission(),
                link.getStatus(),
                link.getCreatedAt(),
                link.getRevokedAt()
        );
    }

    @Transactional(readOnly = true)
    public FamilyPermission validateFamilyAccess(
            UUID ownerId,
            UUID familyMemberId,
            boolean requiresOrganizationSupport
    ) {
        FamilyLink link = linkRepository
                .findByOwnerIdAndFamilyMemberIdAndStatus(
                        ownerId,
                        familyMemberId,
                        FamilyLinkStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Você não possui acesso a esta conta."
                        )
                );

        if (requiresOrganizationSupport &&
                link.getPermission() != FamilyPermission.ORGANIZATION_SUPPORT) {
            throw new AccessDeniedException(
                    "Seu nível de permissão não permite esta ação."
            );
        }

        return link.getPermission();
    }

    private void registerAudit(
            FamilyLink link,
            UUID actorId,
            String action,
            FamilyLinkStatus previousStatus,
            FamilyLinkStatus newStatus,
            FamilyPermission previousPermission,
            FamilyPermission newPermission
    ) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado.")
                );

        FamilyLinkAudit audit = new FamilyLinkAudit();

        audit.setFamilyLink(link);
        audit.setActor(actor);
        audit.setAction(action);

        audit.setPreviousStatus(
                previousStatus != null ? previousStatus.name() : null
        );

        audit.setNewStatus(
                newStatus != null ? newStatus.name() : null
        );

        audit.setPreviousPermission(
                previousPermission != null ? previousPermission.name() : null
        );

        audit.setNewPermission(
                newPermission != null ? newPermission.name() : null
        );

        auditRepository.save(audit);
    }

    private String hashCode(String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    code.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Não foi possível validar o código do convite.",
                    exception
            );
        }
    }

    @Transactional(readOnly = true)
    public java.util.List<com.amavye.family.dto.FamilyLinkView> findMine(UUID userId) {
        return linkRepository
                .findAllByOwnerIdOrFamilyMemberIdOrderByCreatedAtDesc(userId, userId)
                .stream()
                .filter(link -> link.getStatus() == FamilyLinkStatus.PENDING
                        || link.getStatus() == FamilyLinkStatus.ACTIVE)
                .map(link -> new com.amavye.family.dto.FamilyLinkView(
                        link.getId(),
                        link.getOwner().getId(),
                        link.getOwner().getName(),
                        link.getFamilyMember().getName(),
                        link.getPermission() == null ? null : link.getPermission().name(),
                        link.getStatus().name(),
                        link.getOwner().getId().equals(userId)))
                .toList();
    }
}
