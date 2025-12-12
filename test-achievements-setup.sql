-- Insert test achievements into the catalog
-- Run this in IntelliJ Database Console or psql

-- Clean up existing test data (optional)
DELETE FROM platform_core_player.player_achievements WHERE game_id = '11111111-1111-1111-1111-111111111111';
DELETE FROM platform_core_player.achievement_catalog WHERE game_id = '11111111-1111-1111-1111-111111111111';

-- Insert BINARY achievements (one-time unlocks)
INSERT INTO platform_core_player.achievement_catalog
(game_id, achievement_key, name, description, achievement_type, target_value, icon_url, points, created_at)
VALUES
('11111111-1111-1111-1111-111111111111', 'first_win', 'First Victory', 'Win your first game', 'BINARY', NULL, '/icons/first_win.png', 10, NOW()),
('11111111-1111-1111-1111-111111111111', 'perfect_game', 'Perfect Game', 'Win in exactly 7 moves', 'BINARY', NULL, '/icons/perfect.png', 50, NOW()),
('11111111-1111-1111-1111-111111111111', 'speed_demon', 'Speed Demon', 'Win in under 2 minutes', 'BINARY', NULL, '/icons/speed.png', 30, NOW()),
('11111111-1111-1111-1111-111111111111', 'center_control', 'Center Control', 'Win by controlling center', 'BINARY', NULL, '/icons/center.png', 20, NOW());

-- Insert CUMULATIVE achievements (progress-based)
INSERT INTO platform_core_player.achievement_catalog
(game_id, achievement_key, name, description, achievement_type, target_value, icon_url, points, created_at)
VALUES
('11111111-1111-1111-1111-111111111111', 'games_win_5', 'Winner', 'Win 5 games', 'CUMULATIVE', 5, '/icons/winner.png', 25, NOW()),
('11111111-1111-1111-1111-111111111111', 'games_win_10', 'Veteran', 'Win 10 games', 'CUMULATIVE', 10, '/icons/veteran.png', 50, NOW()),
('11111111-1111-1111-1111-111111111111', 'games_win_25', 'Champion', 'Win 25 games', 'CUMULATIVE', 25, '/icons/champion.png', 100, NOW());

-- Verify achievements were inserted
SELECT * FROM platform_core_player.achievement_catalog ORDER BY achievement_key;
