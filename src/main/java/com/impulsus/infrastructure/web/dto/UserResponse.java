package com.impulsus.infrastructure.web.dto;

import com.impulsus.domain.model.User;

public record UserResponse(Long id, String name, String src, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getSrc(),
                user.getRole() == null ? null : user.getRole().name());
    }
}
