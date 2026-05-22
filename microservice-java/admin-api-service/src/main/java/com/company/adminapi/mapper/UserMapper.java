package com.company.adminapi.mapper;

import org.springframework.stereotype.Component;

import com.company.adminapi.domain.entity.User;
import com.company.adminapi.dto.response.UserResponse;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}