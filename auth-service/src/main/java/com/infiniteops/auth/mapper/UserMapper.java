package com.infiniteops.auth.mapper;

import com.infiniteops.auth.entity.User;
import com.infiniteops.auth.dto.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", expression = "java(user.getRoles().stream().map(role -> role.getName().name()).collect(java.util.stream.Collectors.toList()))")
    UserDto toDto(User user);
}
