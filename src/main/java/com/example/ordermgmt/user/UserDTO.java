package com.example.ordermgmt.user;

import java.time.Instant;

public record UserDTO(
        Long id,
        String email,
        String fullName,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
