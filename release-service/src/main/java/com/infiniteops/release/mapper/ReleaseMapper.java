package com.infiniteops.release.mapper;

import com.infiniteops.release.entity.Release;
import com.infiniteops.release.dto.ReleaseResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReleaseMapper {
    ReleaseResponse toResponse(Release release);
}
