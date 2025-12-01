package be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Aggregate Root representing a Game in the Registry.
 *
 * <p>
 * This aggregate enforces invariants regarding game registration,
 * such as ensuring a name, rules, and communication channels are present.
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

    // Communication Channels for RabbitMQ
    private final String inboundChannel;
    private final String outboundChannel;

    public Game(GameId id,
                DeveloperId developerId,
                String name,
                String description,
                String rules,
                String genre,
                String iconUrl,
                BigDecimal price,
                String inboundChannel,
                String outboundChannel) {
        this.id = Objects.requireNonNull(id, "GameId is required");
        this.developerId = Objects.requireNonNull(developerId, "DeveloperId is required");
        this.name = Objects.requireNonNull(name, "Name is required");
        this.rules = Objects.requireNonNull(rules, "Rules are required");
        this.description = description;
        this.genre = genre;
        this.iconUrl = iconUrl;
        this.price = price == null ? BigDecimal.ZERO : price;

        // Ensure channels are defined so we can talk to the game
        this.inboundChannel = Objects.requireNonNull(inboundChannel, "Inbound channel is required");
        this.outboundChannel = Objects.requireNonNull(outboundChannel, "Outbound channel is required");
    }

    /**
     * Factory method to register a new game.
     *
     * @param developerId     the creator of the game
     * @param name            the title
     * @param description     short summary
     * @param rules           gameplay instructions
     * @param genre           category
     * @param iconUrl         image url
     * @param price           cost (0 if free)
     * @param inboundChannel  queue name for incoming messages
     * @param outboundChannel queue name for outgoing messages
     * @return a new Game aggregate
     */
    public static Game register(DeveloperId developerId,
                                String name,
                                String description,
                                String rules,
                                String genre,
                                String iconUrl,
                                BigDecimal price,
                                String inboundChannel,
                                String outboundChannel) {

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
                inboundChannel,
                outboundChannel
        );
    }
}