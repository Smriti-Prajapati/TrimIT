package com.trimit.app.mapper;

import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getUsername(),
            user.getFullName(),
            user.getRole().name(),
            user.isActive(),
            user.getCreatedAt()
        );
    }
}
