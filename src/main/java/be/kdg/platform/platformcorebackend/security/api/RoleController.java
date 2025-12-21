package be.kdg.platform.platformcorebackend.security.api;

import be.kdg.platform.platformcorebackend.security.dto.SelectRoleRequest;
import be.kdg.platform.platformcorebackend.security.port.SelectDeveloperRoleUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for role selection operations.
 * Allows authenticated users to select their role (player or developer).
 */
@Slf4j
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class RoleController {

    private static final String CLASS_NAME = RoleController.class.getSimpleName();

    private final SelectDeveloperRoleUseCase SelectDeveloperRoleUseCase;

    @PostMapping("/role")
    @PreAuthorize("hasAuthority('default-roles-keepdishesgoing')")
    public void selectRole(@RequestBody SelectRoleRequest request,
                           @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        log.info("[{}] User {} selects role {}", CLASS_NAME, userId, request.role());

        SelectDeveloperRoleUseCase.selectRole(userId, request.role());
    }
}
