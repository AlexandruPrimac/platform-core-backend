-- Update SQL to change chess game host_url to use the gateway container
-- Run this AFTER deploying the Nginx gateway to update existing chess game registration

-- Update host_url in the game registry
UPDATE platform_core_game_registry.games
SET host_url = 'http://app_chessgame_gateway'
WHERE id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';

-- Update host_url in the player game catalog
UPDATE platform_core_player.game_catalog
SET host_url = 'http://app_chessgame_gateway'
WHERE game_id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';

-- Verify the updates
SELECT id, name, host_url, status
FROM platform_core_game_registry.games
WHERE id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';

SELECT game_id, name, host_url
FROM platform_core_player.game_catalog
WHERE game_id = '8496c496-a884-48ed-9bb3-7c3aa50fb8ca';
