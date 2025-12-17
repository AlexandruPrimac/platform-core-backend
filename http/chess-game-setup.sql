-- Manual SQL to pre-register the chess game with the hardcoded UUID
-- Run this ONCE to set up the chess game in the platform

-- Insert chess game into the game registry
INSERT INTO platform_core_game_registry.games (
    id,
    developer_id,
    name,
    description,
    rules,
    genre,
    icon_url,
    price,
    status,
    inbound_channel,
    outbound_channel
) VALUES (
    '8496c496-a884-48ed-9bb3-7c3aa50fb8ca'::uuid,  -- Hardcoded chess game UUID
    '1694fc65-b4ea-4ea7-8e5a-65d4dbb8db28'::uuid,               -- Replace with your developer UUID
    'Chess Game',
    'Classic chess game with achievements and real-time gameplay. Features include move validation, check/checkmate detection, and 8 unique achievements to unlock.',
    'Standard chess rules apply. Players alternate turns moving pieces. The objective is to checkmate the opponent''s king.',
    'Strategy',
    'https://images.pexels.com/photos/163427/chess-figure-game-play-163427.jpeg',
    0.00,
    'ACTIVE',                    -- Set to ACTIVE so it appears in the store
    'chess.from-platform',       -- Platform sends messages here
    'chess.to-platform'          -- Platform receives messages here
)
ON CONFLICT (id) DO NOTHING;  -- Don't insert if already exists

-- Verify the insertion
SELECT id, name, status, inbound_channel, outbound_channel
FROM platform_core_game_registry.games
WHERE id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';
