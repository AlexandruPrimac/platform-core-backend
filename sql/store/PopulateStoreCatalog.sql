INSERT INTO platform_core_store.store_catalog
(game_id, developer_id, name, description, rules, icon_url, price, genre)
VALUES
-- Connect Four
('11111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
 'Connect Four',
 'Classic 7x6 drop‑piece connection game',
 'Players drop discs in a column; first to connect 4 in a row wins.',
 'https://m.media-amazon.com/images/I/81fEiLrmZ8L._AC_UF894,1000_QL80_.jpg',
 2.99, 'Strategy'),

-- Tic Tac Toe
('22222222-2222-2222-2222-222222222222', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
 'Tic Tac Toe',
 'Simple 3x3 grid game, Xs and Os',
 'Players alternate placing X or O. Get three in a row to win.',
 'https://play-lh.googleusercontent.com/zPxLgj5nvl20ahJV7aFC6S5mD8kii5CEEDj25j1P9CYAfXL9sdDuO-8eES0r4DhJHrU', -- public-domain SVG :contentReference[oaicite:0]{index=0}
 0.00, 'Puzzle'),

-- Chess
('33333333-3333-3333-3333-333333333333', 'cccccccc-cccc-cccc-cccc-cccccccccccc',
 'Chess',
 'Strategic board game between two armies of pieces',
 'Each piece moves in a specific way; checkmate the opponent’s king to win.',
 'https://cdn-icons-png.flaticon.com/512/8936/8936577.png', -- small chess board icon :contentReference[oaicite:1]{index=1}
 4.99, 'Strategy')
,
-- Checkers
('44444444-4444-4444-4444-444444444444', 'dddddddd-dddd-dddd-dddd-dddddddddddd',
 'Checkers',
 'Board game with diagonal moves and jumps',
 'Pieces move diagonally, capture by jumping over opponent; last to move wins.',
 'https://cdn-icons-png.flaticon.com/512/2004/2004327.png', -- wiki image for standard checkers :contentReference[oaicite:2]{index=2}
 1.99, 'Strategy'),

-- Reversi (Othello)
('55555555-5555-5555-5555-555555555555', 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
 'Reversi',
 'Abstract strategy game on 8×8 board with flipping discs',
 'Players place discs to flank opponent pieces; flanked discs are flipped.',
 'https://static.vecteezy.com/system/resources/previews/054/531/005/non_2x/reversi-board-game-icon-vector.jpg', -- example board svg from commons
 3.49, 'Strategy'),

-- Classic Snake
('66666666-6666-6666-6666-666666666666', 'ffffffff-ffff-ffff-ffff-ffffffffffff',
 'Classic Snake',
 'Snake grows as it eats; avoid walls and its own tail',
 'Use arrow keys to move the snake. Eat food and grow; avoid collision.',
 'https://content-media-cdn.codefinity.com/projects/71497621-f3c8-4433-a697-402ebc3e36cc/snake.png', -- snake icon from Flaticon
 0.99, 'Arcade'),

-- Uno Duo (assuming “Uno Duo” means a 2‑player Uno variant)
('77777777-7777-7777-7777-777777777777', '99999999-9999-9999-9999-999999999999',
 'Uno Duo',
 'Card game where players match colors or numbers',
 'Players draw or play cards matching the top card by color or number. First to empty hand wins.',
 'https://play-lh.googleusercontent.com/Sl2REZ14enu88DFQ8SiBK-RTflO1Eww5jxIAvQcwgxtG1eJ1XT3aS4tRsOGflLS8IL0', -- a sample Uno cards image
 2.49, 'Card');

