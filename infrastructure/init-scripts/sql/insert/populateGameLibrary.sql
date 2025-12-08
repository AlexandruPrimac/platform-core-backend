DO $$
DECLARE
player_uuid UUID := '0dad2523-6d7a-456f-9e32-b5e7b97c873b';
-- player_uuid2 UUID := '60d66f29-5016-4e8c-b868-6eb68e4fe77a';
-- player_uuid UUID := 'c6e32183-8086-4a18-93fa-efc19402798d';
BEGIN

INSERT INTO platform_core_player.player_game_library_entry
(player_id, game_id, state, favourite, purchased_at)
VALUES
    (player_uuid, '11111111-1111-1111-1111-111111111111', 'OWNED', TRUE, NOW()),
    (player_uuid, '55555555-5555-5555-5555-555555555555', 'OWNED', TRUE, NOW()),
    (player_uuid, '22222222-2222-2222-2222-222222222222', 'OWNED', FALSE, NOW()),
    (player_uuid, '33333333-3333-3333-3333-333333333333', 'WISHLIST', FALSE, NULL);


END $$;
