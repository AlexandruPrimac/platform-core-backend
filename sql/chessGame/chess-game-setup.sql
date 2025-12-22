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
    outbound_channel,
    external_acl,
    host_url
) VALUES (
    '8496c496-a884-48ed-9bb3-7c3aa50fb8ca'::uuid,  -- Hardcoded chess game UUID
    '1694fc65-b4ea-4ea7-8e5a-65d4dbb8db28'::uuid,               -- Replace with your developer UUID
    'Chess Game',
    'Classic chess game with achievements and real-time gameplay. Features include move validation, check/checkmate detection, and 8 unique achievements to unlock.',
    'Standard chess rules apply. Players alternate turns moving pieces. The objective is to checkmate the opponent''s king.',
    'Strategy',
    'https://cdn-icons-png.flaticon.com/512/3367/3367697.png',
    0.00,
    'ACTIVE',                    -- Set to ACTIVE so it appears in the store
    'chess.from-platform',       -- Platform sends messages here
    'chess.to-platform',          -- Platform receives messages here
    true,
    'http://localhost:3333'
)
ON CONFLICT (id) DO NOTHING;  -- Don't insert if already exists

-- Manual SQL to pre-register the chess game in the store catalog
-- Run this ONCE after inserting into platform_core_game_registry.games

INSERT INTO platform_core_store.store_catalog (
    game_id,
    developer_id,
    name,
    description,
    rules,
    icon_url,
    price,
    genre,
    active
) VALUES (
             '8496c496-a884-48ed-9bb3-7c3aa50fb8ca'::uuid,  -- Chess game UUID
             '1694fc65-b4ea-4ea7-8e5a-65d4dbb8db28'::uuid,  -- Developer UUID
             'Chess Game',
             'Classic chess game with achievements and real-time gameplay. Includes move validation, check and checkmate detection, and unlockable achievements.',
             'Standard chess rules apply. Players take turns moving pieces. The objective is to checkmate the opponent’s king.',
             'https://cdn-icons-png.flaticon.com/512/3367/3367697.png',
             0.00,
             'Strategy',
             true                       -- Active so it appears in the store
         )
ON CONFLICT (game_id) DO NOTHING;  -- Prevent duplicate inserts


INSERT INTO platform_core_player.game_catalog (
    game_id,
    name,
    description,
    genre,
    icon_url,
    price,
    inbound_channel,
    outbound_channel,
    external_acl,
    host_url
) VALUES (
             '8496c496-a884-48ed-9bb3-7c3aa50fb8ca'::uuid,  -- Chess game UUID
             'Chess Game',
             'Classic chess game with achievements and real-time gameplay. Includes move validation, check and checkmate detection, and unlockable achievements.',
             'Strategy',
             'https://cdn-icons-png.flaticon.com/512/3367/3367697.png',
             0.00,
             'chess.from-platform',   -- Platform → Chess
             'chess.to-platform',     -- Chess → Platform
             true,
             'http://localhost:3333'
         )
ON CONFLICT (game_id) DO NOTHING;


-- Verify the insertion
SELECT game_id, name, price, genre, active
FROM platform_core_store.store_catalog
WHERE game_id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';

-- Verify the insertion
SELECT id, name, status, inbound_channel, outbound_channel
FROM platform_core_game_registry.games
WHERE id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';
