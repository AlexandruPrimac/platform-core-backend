#!/bin/bash

# Game Stats System Test Script
# This script tests the entire game stats flow without playing an actual game

set -e  # Exit on error

BASE_URL="http://localhost:8080"
BLUE='\033[0;34m'
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Game Stats System Integration Test${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Step 1: Create test data in database
echo -e "${YELLOW}Step 1: Setting up test data in database...${NC}"

# You'll need to replace these UUIDs with actual ones from your database
PLAYER1_ID="00000000-0000-0000-0000-000000000001"
PLAYER2_ID="00000000-0000-0000-0000-000000000002"
GAME_ID="00000000-0000-0000-0000-000000000003"
SESSION_ID="00000000-0000-0000-0000-000000000004"

cat > /tmp/test_game_stats.sql <<EOF
-- Clean up any existing test data
DELETE FROM platform_core_player.player_game_stats WHERE player_id IN ('${PLAYER1_ID}', '${PLAYER2_ID}');
DELETE FROM platform_core_player.game_sessions WHERE match_id = '${SESSION_ID}';

-- Insert a test game session
INSERT INTO platform_core_player.game_sessions (
    match_id,
    game_id,
    mode,
    state,
    created_at,
    started_at,
    callback_url,
    players_json
) VALUES (
    '${SESSION_ID}',
    '${GAME_ID}',
    'MULTIPLAYER',
    'STARTED',
    NOW() - INTERVAL '10 minutes',
    NOW() - INTERVAL '10 minutes',
    'http://localhost:8080/api/game-sessions/${SESSION_ID}/callback',
    '[{"playerId":"${PLAYER1_ID}","type":"HUMAN","side":"PLAYER_1","playerUrl":null},{"playerId":"${PLAYER2_ID}","type":"HUMAN","side":"PLAYER_2","playerUrl":null}]'
);
EOF

echo "SQL script created at /tmp/test_game_stats.sql"
echo ""
echo -e "${YELLOW}Please run the following command to insert test data:${NC}"
echo -e "${GREEN}psql -h localhost -U your_user -d platform_core -f /tmp/test_game_stats.sql${NC}"
echo ""
read -p "Press Enter after you've run the SQL script..."

# Step 2: Finish the game session (this triggers stats update)
echo ""
echo -e "${YELLOW}Step 2: Finishing game session (triggers stats event)...${NC}"

FINISH_RESPONSE=$(curl -s -X POST "${BASE_URL}/api/game-sessions/${SESSION_ID}/finish" \
  -H "Content-Type: application/json" \
  -d "{
    \"outcome\": \"PLAYER_1_WIN\",
    \"winnerPlayerId\": \"${PLAYER1_ID}\",
    \"stats\": {
      \"moves\": 42,
      \"score\": 1500,
      \"duration\": 600,
      \"pieces_captured\": 5
    }
  }")

echo "Game session finished!"
echo "Response: ${FINISH_RESPONSE}"
echo ""

# Wait for event processing
echo -e "${YELLOW}Waiting 2 seconds for event processing...${NC}"
sleep 2

# Step 3: Check application logs for event processing
echo ""
echo -e "${YELLOW}Step 3: Check your application logs for:${NC}"
echo -e "${GREEN}  - 'Processing GameSessionFinishedEvent'${NC}"
echo -e "${GREEN}  - 'Updated stats for player'${NC}"
echo ""

# Step 4: Query the stats endpoints
echo -e "${YELLOW}Step 4: Querying stats for Player 1...${NC}"

STATS_RESPONSE=$(curl -s "${BASE_URL}/api/players/${PLAYER1_ID}/stats")
echo "Stats Response:"
echo "${STATS_RESPONSE}" | python3 -m json.tool 2>/dev/null || echo "${STATS_RESPONSE}"
echo ""

# Step 5: Verify in database
echo -e "${YELLOW}Step 5: Verify stats in database...${NC}"

cat > /tmp/verify_stats.sql <<EOF
SELECT
    player_id,
    game_id,
    games_played,
    total_playtime_seconds,
    wins,
    losses,
    draws,
    aggregated_stats
FROM platform_core_player.player_game_stats
WHERE player_id IN ('${PLAYER1_ID}', '${PLAYER2_ID}')
ORDER BY player_id;
EOF

echo ""
echo -e "${YELLOW}Run this to verify in database:${NC}"
echo -e "${GREEN}psql -h localhost -U your_user -d platform_core -f /tmp/verify_stats.sql${NC}"
echo ""

# Step 6: Summary
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Expected Results${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "Player 1 (Winner):"
echo -e "  ${GREEN}✓${NC} games_played: 1"
echo -e "  ${GREEN}✓${NC} wins: 1"
echo -e "  ${GREEN}✓${NC} losses: 0"
echo -e "  ${GREEN}✓${NC} draws: 0"
echo -e "  ${GREEN}✓${NC} total_playtime_seconds: 600"
echo -e "  ${GREEN}✓${NC} aggregatedStats.avgMoves: 42"
echo -e "  ${GREEN}✓${NC} aggregatedStats.avgScore: 1500"
echo ""
echo -e "Player 2 (Loser):"
echo -e "  ${GREEN}✓${NC} games_played: 1"
echo -e "  ${GREEN}✓${NC} wins: 0"
echo -e "  ${GREEN}✓${NC} losses: 1"
echo -e "  ${GREEN}✓${NC} draws: 0"
echo -e "  ${GREEN}✓${NC} total_playtime_seconds: 600"
echo ""

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Test Complete!${NC}"
echo -e "${BLUE}========================================${NC}"
