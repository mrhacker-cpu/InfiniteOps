package com.infiniteops.deployment.mapper;

import com.infiniteops.deployment.entity.Deployment;
import com.infiniteops.deployment.dto.DeploymentResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DeploymentMapper {
    DeploymentResponse toResponse(Deployment deployment);
}
