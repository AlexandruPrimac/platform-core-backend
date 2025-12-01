-- Simple Game Stats Test Script
-- This script creates test data and verifies the stats table is working correctly

-- Clean up any existing test data
DELETE FROM platform_core_player.player_game_stats
WHERE player_id::text LIKE '00000000-0000-0000-0000-0000000000%';

-- Insert test stats data directly (simulating what the event listener would do)
INSERT INTO platform_core_player.player_game_stats (
    id,
    player_id,
    game_id,
    games_played,
    total_playtime_seconds,
    wins,
    losses,
    draws,
    last_played_at,
    aggregated_stats
) VALUES
(
    gen_random_uuid(),
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000003',
    5,
    3000,  -- 50 minutes total
    3,
    2,
    0,
    NOW(),
    '{"avgMoves": 25.5, "totalMoves": 127.5, "avgScore": 1450.0, "totalScore": 7250.0}'::jsonb
),
(
    gen_random_uuid(),
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000004',
    10,
    6000,  -- 100 minutes total
    7,
    3,
    0,
    NOW(),
    '{"avgMoves": 30.2, "totalMoves": 302.0, "avgScore": 1600.0, "totalScore": 16000.0}'::jsonb
),
(
    gen_random_uuid(),
    '00000000-0000-0000-0000-000000000002',
    '00000000-0000-0000-0000-000000000003',
    3,
    1800,  -- 30 minutes total
    1,
    2,
    0,
    NOW(),
    '{"avgMoves": 28.0, "totalMoves": 84.0, "avgScore": 1200.0, "totalScore": 3600.0}'::jsonb
);

-- Verify the data was inserted
SELECT
    player_id,
    game_id,
    games_played,
    total_playtime_seconds,
    ROUND(total_playtime_seconds::decimal / 3600, 2) as total_hours,
    wins,
    losses,
    draws,
    ROUND((wins::decimal / NULLIF(games_played, 0)) * 100, 2) as win_rate_percent,
    aggregated_stats,
    last_played_at
FROM platform_core_player.player_game_stats
WHERE player_id::text LIKE '00000000-0000-0000-0000-0000000000%'
ORDER BY player_id, games_played DESC;

-- Summary by player
SELECT
    player_id,
    COUNT(*) as games_tracked,
    SUM(games_played) as total_games_played,
    SUM(wins) as total_wins,
    SUM(losses) as total_losses,
    ROUND(SUM(total_playtime_seconds)::decimal / 3600, 2) as total_hours_played,
    ROUND((SUM(wins)::decimal / NULLIF(SUM(games_played), 0)) * 100, 2) as overall_win_rate
FROM platform_core_player.player_game_stats
WHERE player_id::text LIKE '00000000-0000-0000-0000-0000000000%'
GROUP BY player_id
ORDER BY total_hours_played DESC;
