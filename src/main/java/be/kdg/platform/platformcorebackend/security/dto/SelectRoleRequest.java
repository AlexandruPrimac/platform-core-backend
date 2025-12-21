package be.kdg.platform.platformcorebackend.security.dto;

/**
 * Request DTO for role selection.
 * Contains the role to be assigned to a user (e.g., "player" or "developer").
 */
public record SelectRoleRequest(String role) {}
