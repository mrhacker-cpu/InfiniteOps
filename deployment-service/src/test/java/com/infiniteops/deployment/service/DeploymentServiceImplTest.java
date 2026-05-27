package com.infiniteops.deployment.service;

import com.infiniteops.deployment.dto.*;
import com.infiniteops.deployment.entity.Deployment;
import com.infiniteops.deployment.entity.RollbackHistory;
import com.infiniteops.deployment.enums.DeploymentState;
import com.infiniteops.deployment.enums.TargetEnvironment;
import com.infiniteops.deployment.feign.ReleaseClient;
import com.infiniteops.deployment.kafka.DeploymentEventProducer;
import com.infiniteops.deployment.mapper.DeploymentMapper;
import com.infiniteops.deployment.repository.DeploymentLogRepository;
import com.infiniteops.deployment.repository.DeploymentRepository;
import com.infiniteops.deployment.repository.RollbackHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeploymentServiceImplTest {

    @Mock
    private DeploymentRepository deploymentRepository;
    
    @Mock
    private DeploymentLogRepository logRepository;
    
    @Mock
    private RollbackHistoryRepository rollbackRepository;
    
    @Mock
    private ReleaseClient releaseClient;
    
    @Mock
    private DeploymentMapper deploymentMapper;
    
    @Mock
    private DeploymentEventProducer eventProducer;

    @InjectMocks
    private DeploymentServiceImpl deploymentService;

    @BeforeEach
    void setUp() {
        // Set simulation params
        ReflectionTestUtils.setField(deploymentService, "failureRate", 0.0); // disable random failure
        ReflectionTestUtils.setField(deploymentService, "stepDurationSec", 0); // speed up tests
    }

    @Test
    void testTriggerDeployment_Success() {
        UUID releaseId = UUID.randomUUID();
        String username = "devops";
        String token = "Bearer token";

        ReleaseResponse mockRelease = ReleaseResponse.builder()
                .id(releaseId)
                .version("v1.4.0")
                .targetEnvironment("DEV")
                .status("APPROVED")
                .build();

        ApiResponse<ReleaseResponse> apiResponse = ApiResponse.success("Ok", mockRelease);

        when(releaseClient.getById(releaseId, token)).thenReturn(ResponseEntity.ok(apiResponse));
        
        Deployment mockDeployment = Deployment.builder()
                .id(UUID.randomUUID())
                .releaseId(releaseId)
                .version("v1.4.0")
                .environment(TargetEnvironment.DEV)
                .status(DeploymentState.PENDING)
                .triggeredBy(username)
                .triggeredAt(Instant.now())
                .build();

        when(deploymentRepository.save(any(Deployment.class))).thenReturn(mockDeployment);
        when(deploymentMapper.toResponse(any(Deployment.class))).thenReturn(new DeploymentResponse());

        DeploymentRequest request = new DeploymentRequest();
        request.setReleaseId(releaseId);

        DeploymentResponse response = deploymentService.triggerDeployment(request, username, token);

        assertNotNull(response);
        verify(releaseClient, times(1)).getById(releaseId, token);
        verify(deploymentRepository, times(1)).save(any(Deployment.class));
    }
}
