package com.tawhid.taskpilotai.auth.dto;

import com.tawhid.taskpilotai.auth.entity.Role;

import java.time.Instant;
import java.util.Set;

public record RegisterResponse(
        Long id,
        String username,
        String email,
        Set<Role> roles,
        Instant createdAt
) {}
