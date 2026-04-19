package com.example.ordermgmt.user;

import java.util.Objects;

final class UserMapper {

    private UserMapper() {
        // utility class
    }

    static UserDTO toDTO(User user) {
        Objects.requireNonNull(user, "user must not be null");
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
