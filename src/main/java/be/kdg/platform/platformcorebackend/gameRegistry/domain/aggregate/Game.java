package be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus; // Import this
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Aggregate root representing a Game registered on the platform.
 * <p>
 * This aggregate ensures that a game always has a valid name, rules, and owner.
 * It also holds the communication channels required for the platform to talk to the game.
 * </p>
 */

@Getter
public class Game {
    private final GameId id;
    private final DeveloperId developerId;
    private final String name;
    private final String description;
    private final String rules;
    private final String genre;
    private final String iconUrl;
    private final BigDecimal price;
    private GameStatus status;
    // Communication Channels for RabbitMQ (Required for integration)
    private final String inboundChannel;
    private final String outboundChannel;
    private final Boolean externalAcl;
    private final String hostUrl;



    public Game(GameId id,
                DeveloperId developerId,
                String name,
                String description,
                String rules,
                String genre,
                String iconUrl,
                BigDecimal price,
                GameStatus status,
                String inboundChannel,
                String outboundChannel,
                Boolean externalAcl,
                String hostUrl) {
        this.id = Objects.requireNonNull(id, "GameId is required");
        this.developerId = Objects.requireNonNull(developerId, "DeveloperId is required");
        this.name = Objects.requireNonNull(name, "Name is required");
        this.rules = Objects.requireNonNull(rules, "Rules are required");
        this.description = description;
        this.genre = genre;
        this.iconUrl = iconUrl;
        this.price = price == null ? BigDecimal.ZERO : price;
        this.status = Objects.requireNonNull(status, "Status is required"); // Validate status
        this.inboundChannel = Objects.requireNonNull(inboundChannel, "Inbound channel is required");
        this.outboundChannel = Objects.requireNonNull(outboundChannel, "Outbound channel is required");
        this.externalAcl = externalAcl == null ? false : externalAcl;
        this.hostUrl = hostUrl;
    }


    public static Game register(DeveloperId developerId,
                                String name,
                                String description,
                                String rules,
                                String genre,
                                String iconUrl,
                                BigDecimal price,
                                String inboundChannel,
                                String outboundChannel,
                                Boolean externalAcl,
                                String hostUrl) {

        if (name.isBlank()) throw new IllegalArgumentException("Game name cannot be empty");
        if (rules.isBlank()) throw new IllegalArgumentException("Game rules cannot be empty");

        return new Game(
                GameId.create(),
                developerId,
                name,
                description,
                rules,
                genre,
                iconUrl,
                price,
                GameStatus.DISABLED, // Default to DISABLED cause admin has to approve
                inboundChannel,
                outboundChannel,
                externalAcl,
                hostUrl
        );
    }

    //  Business Logic to change status
    public void updateStatus(GameStatus newStatus) {
        if (this.status == newStatus) {
            return;
        }
        this.status = newStatus;
    }
}