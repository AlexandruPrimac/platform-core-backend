DO $$
DECLARE
player_uuid UUID := 'eb9ba0fc-7ce8-4f8f-97d4-462b659c0d1d';
-- player_uuid UUID := 'c6e32183-8086-4a18-93fa-efc19402798d';
BEGIN

INSERT INTO platform_core_player.player_game_library (player_id)
VALUES (player_uuid);

INSERT INTO platform_core_player.player_game_library_entry
(player_id, game_id, state, favourite, purchased_at)
VALUES
    (player_uuid, '11111111-1111-1111-1111-111111111111', 'OWNED', TRUE, NOW()),
    (player_uuid, '22222222-2222-2222-2222-222222222222', 'OWNED', FALSE, NOW()),
    (player_uuid, '33333333-3333-3333-3333-333333333333', 'WISHLIST', FALSE, NULL);

END $$;
