package be.kdg.platform.platformcorebackend.player.achievement;

import be.kdg.platform.platformcorebackend.player.core.achievement.UnlockAchievementUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.core.achievement.UpdateAchievementProgressUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

/**
 * Manual test to verify achievements are saved to the database.
 *
 * INSTRUCTIONS:
 * 1. First run test-achievements-setup.sql to populate the achievement_catalog
 * 2. Remove @Disabled annotation from the CLASS to enable these tests
 * 3. Run the test
 * 4. Check the database to see the results:
 *    SELECT * FROM platform_core_player.player_achievements;
 */
@Disabled("Manual tests - requires local database setup. Remove this annotation to run manually.")
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestDatabaseConfig.class)
class ManualAchievementTest {

    @Autowired
    private UnlockAchievementUseCaseImpl unlockAchievementUseCase;

    @Autowired
    private UpdateAchievementProgressUseCaseImpl updateAchievementProgressUseCase;

    @Autowired
    private javax.sql.DataSource dataSource;

    private final GameId testGameId = new GameId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
    private final PlayerId testPlayerId = new PlayerId(UUID.fromString("b9a82b4e-f3da-43c7-baf6-86534dfcc0d4"));

    @Test
    @Disabled("Manual test - requires local database setup")
    @DisplayName("Manual Test: Unlock BINARY achievement 'first_win'")
    void testUnlockBinaryAchievement() throws Exception {
        System.out.println("🎯 Testing BINARY achievement unlock...");
        System.out.println("Player ID: " + testPlayerId.id());
        System.out.println("Game ID: " + testGameId.id());

        // Debug: Print actual database connection
        System.out.println("=== DATABASE CONNECTION INFO ===");
        if (dataSource instanceof org.springframework.jdbc.datasource.DelegatingDataSource) {
            var hikari = ((org.springframework.jdbc.datasource.DelegatingDataSource) dataSource).getTargetDataSource();
            System.out.println("DataSource type: " + hikari.getClass().getName());
            if (hikari instanceof com.zaxxer.hikari.HikariDataSource) {
                System.out.println("JDBC URL: " + ((com.zaxxer.hikari.HikariDataSource) hikari).getJdbcUrl());
            }
        } else if (dataSource instanceof com.zaxxer.hikari.HikariDataSource) {
            System.out.println("JDBC URL: " + ((com.zaxxer.hikari.HikariDataSource) dataSource).getJdbcUrl());
        } else {
            System.out.println("DataSource type: " + dataSource.getClass().getName());
            try (var conn = dataSource.getConnection()) {
                System.out.println("JDBC URL: " + conn.getMetaData().getURL());
            }
        }
        System.out.println("================================");

        // Unlock the achievement
        unlockAchievementUseCase.unlockAchievement(testGameId, "first_win", testPlayerId);

        System.out.println("✅ Achievement 'first_win' unlocked!");
        System.out.println("📊 Check database with: SELECT * FROM platform_core_player.player_achievements WHERE achievement_key = 'first_win';");
    }

    @Test
    @Disabled("Manual test - requires local database setup")
    @DisplayName("Manual Test: Update CUMULATIVE achievement progress")
    void testUpdateCumulativeAchievement() {
        System.out.println("🎯 Testing CUMULATIVE achievement progress update...");
        System.out.println("Player ID: " + testPlayerId.id());
        System.out.println("Game ID: " + testGameId.id());

        // Update progress to 3 (not yet unlocked)
        System.out.println("\n📈 Updating progress to 3/5...");
        updateAchievementProgressUseCase.updateProgress(testGameId, "games_win_5", testPlayerId, 3);
        System.out.println("✅ Progress updated to 3/5");

        // Update progress to 5 (should unlock)
        System.out.println("\n📈 Updating progress to 5/5...");
        updateAchievementProgressUseCase.updateProgress(testGameId, "games_win_5", testPlayerId, 5);
        System.out.println("🎉 Achievement 'games_win_5' should now be unlocked!");

        System.out.println("\n📊 Check database with: SELECT * FROM platform_core_player.player_achievements WHERE achievement_key = 'games_win_5';");
    }

    @Test
    @Disabled("Manual test - requires local database setup")
    @DisplayName("Manual Test: Unlock multiple achievements")
    void testUnlockMultipleAchievements() {
        System.out.println("🎯 Testing multiple achievement unlocks...");
        System.out.println("Player ID: " + testPlayerId.id());
        System.out.println("Game ID: " + testGameId.id());

        // Unlock several binary achievements
        String[] achievements = {"first_win", "perfect_game", "speed_demon", "center_control"};

        for (String achievementKey : achievements) {
            System.out.println("\n🔓 Unlocking: " + achievementKey);
            unlockAchievementUseCase.unlockAchievement(testGameId, achievementKey, testPlayerId);
            System.out.println("✅ Unlocked: " + achievementKey);
        }

        System.out.println("\n📊 Check all unlocked achievements with:");
        System.out.println("SELECT * FROM platform_core_player.player_achievements WHERE player_id = '" + testPlayerId.id() + "';");
    }

    @Test
    @Disabled("Remove this annotation to run the test manually")
    @DisplayName("Manual Test: Progress through multiple cumulative achievements")
    void testMultipleCumulativeProgress() {
        System.out.println("🎯 Testing progress on multiple cumulative achievements...");
        System.out.println("Player ID: " + testPlayerId.id());
        System.out.println("Game ID: " + testGameId.id());

        // Update games_win_5 (should unlock at 5)
        System.out.println("\n📈 games_win_5: Updating to 6/5...");
        updateAchievementProgressUseCase.updateProgress(testGameId, "games_win_5", testPlayerId, 6);
        System.out.println("🎉 Should be unlocked!");

        // Update games_win_10 (not yet unlocked)
        System.out.println("\n📈 games_win_10: Updating to 6/10...");
        updateAchievementProgressUseCase.updateProgress(testGameId, "games_win_10", testPlayerId, 6);
        System.out.println("⏳ Not yet unlocked (6/10)");

        // Update games_win_25 (far from unlock)
        System.out.println("\n📈 games_win_25: Updating to 6/25...");
        updateAchievementProgressUseCase.updateProgress(testGameId, "games_win_25", testPlayerId, 6);
        System.out.println("⏳ Not yet unlocked (6/25)");

        System.out.println("\n📊 Check all progress with:");
        System.out.println("SELECT achievement_key, current_progress, unlocked, completed_at");
        System.out.println("FROM platform_core_player.player_achievements");
        System.out.println("WHERE player_id = '" + testPlayerId.id() + "'");
        System.out.println("ORDER BY achievement_key;");
    }

    @Test
    @Disabled("Manual test - requires local database setup")
    @DisplayName("Manual Test: View all data in database")
    void testViewAllData() {
        // This test doesn't modify anything - just prints helpful queries
        System.out.println("📊 Useful queries to check your database:\n");

        System.out.println("1. View all achievements in catalog:");
        System.out.println("   SELECT * FROM platform_core_player.achievement_catalog ORDER BY achievement_type, achievement_key;\n");

        System.out.println("2. View all player achievements:");
        System.out.println("   SELECT * FROM platform_core_player.player_achievements ORDER BY created_at;\n");

        System.out.println("3. View player achievements with catalog info:");
        System.out.println("   SELECT pa.player_id, pa.achievement_key, ac.name, ac.achievement_type,");
        System.out.println("          pa.current_progress, ac.target_value, pa.unlocked, pa.completed_at");
        System.out.println("   FROM platform_core_player.player_achievements pa");
        System.out.println("   JOIN platform_core_player.achievement_catalog ac");
        System.out.println("     ON pa.game_id = ac.game_id AND pa.achievement_key = ac.achievement_key;");
    }
}
