-- Insert GameMessageQueueConfiguration for your game
-- This tells the platform which RabbitMQ queues to use for communication with the Python game service

-- Game ID: 11111111-1111-1111-1111-111111111111
-- outboundChannel: Where Platform sends messages TO Python game
-- inboundChannel: Where Platform receives messages FROM Python game

INSERT INTO platform_core_player.game_message_queue_configuration
(id, game_id, inbound_channel, outbound_channel)
VALUES (
    gen_random_uuid(),                              -- Generate a random ID
    '11111111-1111-1111-1111-111111111111',        -- Your game ID
    'platform.inbound',                             -- Python sends messages here (GAME_READY, GAME_ENDED, GAME_ERROR)
    'game.11111111-1111-1111-1111-111111111111.inbound'  -- Platform sends messages here (GAME_SETUP)
)
ON CONFLICT (game_id) DO UPDATE
SET
    inbound_channel = EXCLUDED.inbound_channel,
    outbound_channel = EXCLUDED.outbound_channel;

-- Verify the configuration was inserted
SELECT * FROM platform_core_player.game_message_queue_configuration
WHERE game_id = '11111111-1111-1111-1111-111111111111';
