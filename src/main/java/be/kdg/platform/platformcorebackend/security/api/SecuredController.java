package be.kdg.platform.platformcorebackend.security.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/secured")
public class SecuredController {


    @GetMapping("player")
    @PreAuthorize("hasAuthority('player')")
    public SecuredMessageDto getSecuredWithPlayerRole(@AuthenticationPrincipal Jwt token) {
        return getInfoFromToken(token, "I'm a player");
    }

    @GetMapping("admin")
    @PreAuthorize("hasAuthority('admin')")
    public SecuredMessageDto getSecuredWithAdminRole(@AuthenticationPrincipal Jwt token) {
        return getInfoFromToken(token, "I'm an admin");
    }

    @GetMapping("developer")
    @PreAuthorize("hasAuthority('developer')")
    public SecuredMessageDto getSecuredWithDeveloperRole(@AuthenticationPrincipal Jwt token) {
        return getInfoFromToken(token, "I'm a developer");
    }

    private static SecuredMessageDto getInfoFromToken(Jwt token, String message){
        return SecuredMessageDto.builder()
                .subjectid(token.getClaimAsString(StandardClaimNames.SUB))
                .firstName(token.getClaimAsString(StandardClaimNames.GIVEN_NAME))
                .lastName(token.getClaimAsString(StandardClaimNames.FAMILY_NAME))
                .email(token.getClaimAsString(StandardClaimNames.EMAIL))
                .message(message)
                .build();

    }
}
