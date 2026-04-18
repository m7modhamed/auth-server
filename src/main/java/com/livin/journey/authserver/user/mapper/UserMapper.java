package com.livin.journey.authserver.user.mapper;

import com.livin.journey.authserver.user.domain.AppUser;
import com.livin.journey.authserver.user.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", expression = "java(user.getRole() == null ? null : user.getRole().name())")
    UserResponse toResponse(AppUser user);

    List<UserResponse> toResponseList(List<AppUser> users);
}