package be.kdg.platform.platformcorebackend.security.port;

import java.util.UUID;

public interface SelectDeveloperRoleUseCase {
    void selectRole(UUID userId, String role);
}
