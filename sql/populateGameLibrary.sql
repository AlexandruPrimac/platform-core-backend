DO $$
DECLARE
player_uuid UUID := 'd1b23809-7247-4de7-bd53-909d8f0641f9';
BEGIN

INSERT INTO platform_core_player.player_game_library_entry
(player_id, game_id, state, favourite, purchased_at)
VALUES
    (player_uuid, '11111111-1111-1111-1111-111111111111', 'OWNED', TRUE, NOW()),
    (player_uuid, '55555555-5555-5555-5555-555555555555', 'OWNED', TRUE, NOW()),
    (player_uuid, '22222222-2222-2222-2222-222222222222', 'OWNED', FALSE, NOW()),
    (player_uuid, '33333333-3333-3333-3333-333333333333', 'WISHLIST', FALSE, NULL);


END $$;
