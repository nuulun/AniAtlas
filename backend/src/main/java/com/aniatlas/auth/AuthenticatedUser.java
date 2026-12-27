package com.aniatlas.auth;

public record AuthenticatedUser(Long id, String email, String username, Role role) {}
