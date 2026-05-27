package com.infiniteops.release.service;

import com.infiniteops.release.dto.*;
import com.infiniteops.release.entity.Release;
import com.infiniteops.release.entity.ReleaseAuditLog;
import com.infiniteops.release.enums.ReleaseState;
import com.infiniteops.release.exception.ResourceNotFoundException;
import com.infiniteops.release.exception.ValidationException;
import com.infiniteops.release.kafka.ReleaseEventProducer;
import com.infiniteops.release.mapper.ReleaseMapper;
import com.infiniteops.release.repository.ReleaseAuditLogRepository;
import com.infiniteops.release.repository.ReleaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReleaseServiceImpl implements ReleaseService {

    private final ReleaseRepository releaseRepository;
    private final ReleaseAuditLogRepository auditLogRepository;
    private final ReleaseMapper releaseMapper;
    private final ReleaseEventProducer eventProducer;

    @Override
    @Transactional
    public ReleaseResponse createRelease(ReleaseRequest request, String creator) {
        log.info("Creating new release: version={}, env={}, by={}", request.getVersion(), request.getTargetEnvironment(), creator);

        releaseRepository.findByVersion(request.getVersion()).ifPresent(r -> {
            throw new ValidationException("Release with version " + request.getVersion() + " already exists!");
        });

        Release release = Release.builder()
                .version(request.getVersion())
                .description(request.getDescription())
                .targetEnvironment(request.getTargetEnvironment())
                .status(ReleaseState.DRAFT)
                .createdBy(creator)
                .createdAt(Instant.now())
                .build();

        Release saved = releaseRepository.save(release);

        // Audit Log
        createAuditLog(saved.getId(), null, ReleaseState.DRAFT, creator, "Initial release draft created");

        return releaseMapper.toResponse(saved);
    }

    @Override
    public List<ReleaseResponse> getAllReleases() {
        log.info("Fetching all releases from repository");
        return releaseRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(releaseMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ReleaseResponse getReleaseById(UUID id) {
        log.info("Fetching release by ID: {}", id);
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));
        return releaseMapper.toResponse(release);
    }

    @Override
    @Transactional
    public ReleaseResponse updateRelease(UUID id, ReleaseRequest request) {
        log.info("Updating release ID: {}", id);
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        if (release.getStatus() != ReleaseState.DRAFT && release.getStatus() != ReleaseState.READY) {
            throw new ValidationException("Cannot update release in status: " + release.getStatus());
        }

        release.setVersion(request.getVersion());
        release.setDescription(request.getDescription());
        release.setTargetEnvironment(request.getTargetEnvironment());
        
        Release updated = releaseRepository.save(release);
        return releaseMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public ReleaseResponse submitRelease(UUID id, String user) {
        log.info("Submitting release ID: {} to READY state by user: {}", id, user);
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        if (release.getStatus() != ReleaseState.DRAFT) {
            throw new ValidationException("Release must be in DRAFT state to submit, current state: " + release.getStatus());
        }

        ReleaseState oldState = release.getStatus();
        release.setStatus(ReleaseState.READY);
        Release updated = releaseRepository.save(release);

        createAuditLog(updated.getId(), oldState, ReleaseState.READY, user, "Submitted for approval");

        return releaseMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public ReleaseResponse approveRelease(UUID id, String approver) {
        log.info("Approving release ID: {} by user: {}", id, approver);
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        if (release.getStatus() != ReleaseState.READY) {
            throw new ValidationException("Release must be in READY state to approve, current state: " + release.getStatus());
        }

        ReleaseState oldState = release.getStatus();
        release.setStatus(ReleaseState.APPROVED);
        release.setApprovedBy(approver);
        release.setApprovedAt(Instant.now());

        Release updated = releaseRepository.save(release);

        // Write Audit Log
        createAuditLog(updated.getId(), oldState, ReleaseState.APPROVED, approver, "Release approved by Admin/DevOps");

        // Fire Kafka Event
        eventProducer.sendReleaseApproved(updated, approver);

        return releaseMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public ReleaseResponse updateReleaseStatus(UUID id, ReleaseStatusUpdateRequest request, String operator) {
        log.info("Downstream status update request for Release ID: {}. New status: {}, Operator: {}", id, request.getStatus(), operator);
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        ReleaseState oldState = release.getStatus();
        release.setStatus(request.getStatus());
        
        Release updated = releaseRepository.save(release);

        createAuditLog(updated.getId(), oldState, request.getStatus(), operator, request.getNotes());

        return releaseMapper.toResponse(updated);
    }

    private void createAuditLog(UUID releaseId, ReleaseState fromState, ReleaseState toState, String user, String notes) {
        ReleaseAuditLog auditLog = ReleaseAuditLog.builder()
                .releaseId(releaseId)
                .fromState(fromState)
                .toState(toState)
                .changedBy(user)
                .changedAt(Instant.now())
                .notes(notes)
                .build();
        auditLogRepository.save(auditLog);
    }
}
