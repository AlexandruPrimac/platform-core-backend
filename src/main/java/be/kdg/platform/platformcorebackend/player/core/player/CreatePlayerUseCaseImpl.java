package be.kdg.platform.platformcorebackend.player.core.player;

import be.kdg.platform.platformcorebackend.common.config.KeycloakAdminProperties;
import be.kdg.platform.platformcorebackend.common.keycloak.KeycloakAdminClient;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerInfo;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.player.create.CreatePlayerCommand;
import be.kdg.platform.platformcorebackend.player.port.in.player.create.CreatePlayerUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.library.CreatePlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.CreatePlayerPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Optional;

/**
 * Use case implementation for creating new player accounts.
 * <p>
 * Generates unique discriminators, creates player library, and
 * assigns roles in Keycloak identity management system.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreatePlayerUseCaseImpl implements CreatePlayerUseCase {

    private static final String CLASS_NAME = CreatePlayerUseCaseImpl.class.getSimpleName();
    private static final int DISCRIMINATOR_LENGTH = 5;
    private static final int MAX_DISCRIMINATOR_ATTEMPTS = 20_000;

    private final SecureRandom random = new SecureRandom();

    /**
     * Ports
     */
    private final CreatePlayerPort createPlayerPort;
    private final CreatePlayerLibraryPort createPlayerLibraryPort;
    private final LoadPlayerPort loadPlayerPort;

    /**
     * Keycloak
     */
    private final KeycloakAdminProperties props;
    private final KeycloakAdminClient keycloakAdminClient;

    @Override
    @Transactional
    public Player createPlayer(CreatePlayerCommand command) {

        String displayName = command.displayName();
        String email = command.email();
        String profilePictureUrl = command.profilePictureUrl();
        String bio = command.bio();

        String discriminator = generateUniqueDiscriminator(displayName);

        PlayerInfo playerInfo = new PlayerInfo(
                displayName,
                discriminator,
                email,
                profilePictureUrl,
                bio
        );

        PlayerId playerId = new PlayerId(command.playerId());
        Player player = new Player(playerId, playerInfo);

        Player saved = createPlayerPort.create(player);

        //Keycloak update
        try {
            keycloakAdminClient.addRealmRoleToUser(command.playerId().toString(), "player");
            keycloakAdminClient.removeRealmRoleToUser(command.playerId().toString(), "no_role");
            keycloakAdminClient.removeRealmRoleToUser(command.playerId().toString(), "default-roles-keepdishesgoing");
            keycloakAdminClient.removeRealmRoleToUser(command.playerId().toString(), "default-roles-default-roles-integration-5");
        } catch (Exception e) {

            log.debug("[KC] Client Id: {}", props.getClientId());
            log.debug("[KC] Client Secret: {}", props.getClientSecret());
            log.debug("[KC] Client Realm: {}", props.getRealm());
            log.debug("[KC] Client ServerURL: {}", props.getServerUrl());


            log.error("[{}] Failed to add realm role 'player' to user {}: {}", CLASS_NAME, command.playerId(), e.getMessage());
        }


        log.info(
                "[{}] Created player {}#{} for email={} with id={}",
                CLASS_NAME,
                displayName,
                discriminator,
                email,
                saved.getId()
        );

        //Create player library
        createPlayerLibraryPort.createLibrary(playerId);

        return saved;
    }

    private String generateUniqueDiscriminator(String displayName) {
        for (int i = 0; i < MAX_DISCRIMINATOR_ATTEMPTS; i++) {
            int number = random.nextInt(100_000);
            String discriminator = String.format("%0" + DISCRIMINATOR_LENGTH + "d", number);

            Optional<Player> existing =
                    loadPlayerPort.findByDisplayNameAndDiscriminator(displayName, discriminator);

            if (existing.isEmpty()) {
                return discriminator;
            }
        }

        throw new IllegalStateException(
                "Could not generate unique discriminator for displayName=" + displayName
        );
    }
}
