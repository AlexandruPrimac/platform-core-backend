package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.achievement;

import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Parser for achievement payloads from game events.
 * <p>
 * Handles all Map casting, validation, and filtering of invalid achievements.
 * Invalid achievements are logged and excluded from the result.
 */
@Slf4j
@Component
public class AchievementPayloadParser {

    private static final String CLASS_NAME = AchievementPayloadParser.class.getSimpleName();

    /**
     * Parses and validates an achievement payload from a raw Map.
     * <p>
     * Filters out invalid achievements during parsing, logging reasons for exclusion.
     *
     * @param payload Raw payload from game event
     * @return Parsed payload with valid achievements, or empty if gameId is missing or no valid achievements
     */
    @SuppressWarnings("unchecked")
    public Optional<AchievementPayload> parse(Map<String, Object> payload) {
        // Validate and extract gameId
        String gameIdStr = (String) payload.get("gameId");
        if (gameIdStr == null || gameIdStr.isBlank()) {
            log.warn("[{}] Missing gameId in payload, skipping achievements. payload={}", CLASS_NAME, payload);
            return Optional.empty();
        }

        GameId gameId = new GameId(UUID.fromString(gameIdStr));

        // Extract achievements list
        List<Map<String, Object>> achievementsRaw =
                (List<Map<String, Object>>) payload.get("achievements");

        if (achievementsRaw == null || achievementsRaw.isEmpty()) {
            log.debug("[{}] No achievements to process", CLASS_NAME);
            return Optional.empty();
        }

        // Parse and filter valid achievements
        List<AchievementData> validAchievements = achievementsRaw.stream()
                .map(this::parseAchievement)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        if (validAchievements.isEmpty()) {
            log.debug("[{}] No valid achievements after parsing", CLASS_NAME);
            return Optional.empty();
        }

        return Optional.of(new AchievementPayload(gameId, validAchievements));
    }

    /**
     * Parses a single achievement from raw Map data.
     * <p>
     * Returns empty Optional if the achievement is invalid, logging the reason.
     *
     * @param achievement Raw achievement data
     * @return Parsed achievement data, or empty if invalid
     */
    @SuppressWarnings("unchecked")
    private Optional<AchievementData> parseAchievement(Map<String, Object> achievement) {
        try {
            // Extract basic fields
            String achievementKey = (String) achievement.get("achievementId");
            String achievementName = (String) achievement.get("achievementName");
            String playerIdStr = (String) achievement.get("playerId");

            // Validate playerId (null = AI/system player)
            if (playerIdStr == null || playerIdStr.isBlank()) {
                log.debug("[{}] Skipping achievement because playerId is null/blank. achievement={}",
                        CLASS_NAME, achievement);
                return Optional.empty();
            }

            // Validate achievement name
            if (achievementName == null || achievementName.isBlank()) {
                log.debug("[{}] Skipping achievement because achievementName is null/blank. achievement={}",
                        CLASS_NAME, achievement);
                return Optional.empty();
            }

            // Validate achievement key
            if (achievementKey == null || achievementKey.isBlank()) {
                log.debug("[{}] Skipping achievement because achievementId is null/blank. achievement={}",
                        CLASS_NAME, achievement);
                return Optional.empty();
            }

            PlayerId playerId = new PlayerId(UUID.fromString(playerIdStr));

            // Extract and validate metadata
            Map<String, Object> metadata = (Map<String, Object>) achievement.get("metadata");
            if (metadata == null) {
                log.debug("[{}] Skipping achievement because metadata is null. achievement={}",
                        CLASS_NAME, achievement);
                return Optional.empty();
            }

            // Extract and validate achievement type
            String achievementTypeRaw = (String) metadata.get("achievement_type");
            if (achievementTypeRaw == null || achievementTypeRaw.isBlank()) {
                log.debug("[{}] Skipping achievement because metadata.achievement_type is null/blank. achievement={}",
                        CLASS_NAME, achievement);
                return Optional.empty();
            }

            AchievementType type = parseAchievementType(achievementTypeRaw);

            // Extract type-specific data
            Optional<Boolean> completed = Optional.empty();
            Optional<Integer> progress = Optional.empty();

            if (type == AchievementType.BINARY) {
                Boolean completedValue = (Boolean) metadata.get("completed");
                completed = Optional.ofNullable(completedValue);
            } else if (type == AchievementType.CUMULATIVE) {
                progress = extractProgress(achievement, metadata);
            }

            return Optional.of(new AchievementData(
                    achievementKey,
                    achievementName,
                    playerId,
                    type,
                    progress,
                    completed
            ));

        } catch (Exception ex) {
            log.error("[{}] Failed to parse achievement: {}", CLASS_NAME, achievement, ex);
            return Optional.empty();
        }
    }

    /**
     * Extracts progress value from achievement data.
     * <p>
     * Progress can be at root level or in metadata.
     *
     * @param achievement Raw achievement data
     * @param metadata    Achievement metadata
     * @return Progress value, or empty if not found
     */
    private Optional<Integer> extractProgress(Map<String, Object> achievement, Map<String, Object> metadata) {
        // Try root level first
        Object rootProgress = achievement.get("progress");
        if (rootProgress instanceof Integer intValue) {
            return Optional.of(intValue);
        }

        // Try metadata
        Object metaProgress = metadata.get("progress");
        if (metaProgress instanceof Integer intValue) {
            return Optional.of(intValue);
        }

        return Optional.empty();
    }

    /**
     * Maps incoming string values ("binary"/"cumulative"/"BINARY"/"CUMULATIVE") to {@link AchievementType}.
     *
     * @param raw Raw achievement type string
     * @return Parsed achievement type
     * @throws IllegalArgumentException if the type is not recognized
     */
    private AchievementType parseAchievementType(String raw) {
        return switch (raw.trim().toUpperCase()) {
            case "BINARY" -> AchievementType.BINARY;
            case "CUMULATIVE" -> AchievementType.CUMULATIVE;
            default -> throw new IllegalArgumentException("Unsupported achievement_type: " + raw);
        };
    }
}
