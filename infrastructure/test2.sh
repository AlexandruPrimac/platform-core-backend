#!/bin/bash

echo "Testing Keycloak JWK endpoint from backend container..."
echo ""

echo "1. Testing well-known configuration endpoint:"
docker-compose exec app_backend sh -c "wget -qO- http://idp_keycloak:8080/realms/platform-core/.well-known/openid-configuration" | jq '.jwks_uri'
echo ""

echo "2. Testing JWK certs endpoint directly:"
docker-compose exec app_backend sh -c "wget -qO- http://idp_keycloak:8080/realms/platform-core/protocol/openid-connect/certs" | jq '.'
echo ""

echo "3. If above fails, try from your machine:"
curl -s http://localhost:8180/realms/platform-core/protocol/openid-connect/certs | jq '.'
echo ""

echo "4. Check if Keycloak is fully started:"
docker-compose logs --tail=20 idp_keycloak | grep -i "started\|running\|listening"
echo ""