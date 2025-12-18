INSERT INTO platform_core_player.game_catalog
(game_id, name, description, icon_url, price, genre, host_url, inbound_channel, outbound_channel, external_acl)
VALUES
-- 1. Connect Four
('11111111-1111-1111-1111-111111111111',
 'Connect Four',
 'Classic two-player connection board game. Drop pieces into a 7x6 board and get four in a row.',
 'https://example.com/icons/connect_four.png',
 2.99,
 'Strategy',
 'http://localhost:9001/play',
 'platform.inbound',
 'game.11111111-1111-1111-1111-111111111111.inbound',
 false),

-- 2. Tic Tac Toe
('22222222-2222-2222-2222-222222222222',
 'Tic Tac Toe',
 'Simple but timeless 3x3 turn-based strategy game.',
 'https://example.com/icons/tictactoe.png',
 0.00,
 'Casual',
 'http://localhost:9001/play',
 'platform.inbound',
 'game.22222222-2222-2222-2222-222222222222.inbound',
 false),

-- 3. Chess (External ACL game - skips lobby)
('8496c496-a884-48ed-9bb3-7c3aa50fb8ca',
 'Chess',
 'Classic 2-player turn-based strategy game with deep tactics and centuries of history.',
 'https://example.com/icons/chess.png',
 4.99,
 'Strategy',
 'http://localhost:6969',
 'platform.inbound',
 'game.8496c496-a884-48ed-9bb3-7c3aa50fb8ca.inbound',
 true),

-- 4. Checkers
('44444444-4444-4444-4444-444444444444',
 'Checkers',
 'Light strategy game where pieces move diagonally across an 8x8 board.',
 'https://example.com/icons/checkers.png',
 1.99,
 'Casual',
 'http://localhost:9001/play',
 'platform.inbound',
 'game.44444444-4444-4444-4444-444444444444.inbound',
 false),

-- 5. Reversi / Othello
('55555555-5555-5555-5555-555555555555',
 'Reversi',
 'Outflank your opponent and flip disks in this classic abstract strategy game.',
 'https://example.com/icons/reversi.png',
 3.49,
 'Abstract Strategy',
 'http://localhost:9001/play',
 'platform.inbound',
 'game.55555555-5555-5555-5555-555555555555.inbound',
 false);
