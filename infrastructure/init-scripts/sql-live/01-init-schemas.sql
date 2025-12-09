-- ===================================================================
-- Database Schema Initialization Script
-- This script creates the required schemas for the application
-- ===================================================================

-- Create schemas if they don't exist
CREATE SCHEMA IF NOT EXISTS platform_core_game_registry;
CREATE SCHEMA IF NOT EXISTS platform_core_player;
CREATE SCHEMA IF NOT EXISTS platform_core_store;
CREATE SCHEMA IF NOT EXISTS public;

-- Grant usage permissions to the application user
GRANT USAGE ON SCHEMA platform_core_game_registry TO CURRENT_USER;
GRANT USAGE ON SCHEMA platform_core_player TO CURRENT_USER;
GRANT USAGE ON SCHEMA platform_core_store TO CURRENT_USER;
GRANT USAGE ON SCHEMA public TO CURRENT_USER;

-- Grant create permissions to allow tables creation
GRANT CREATE ON SCHEMA platform_core_game_registry TO CURRENT_USER;
GRANT CREATE ON SCHEMA platform_core_player TO CURRENT_USER;
GRANT CREATE ON SCHEMA platform_core_store TO CURRENT_USER;
GRANT CREATE ON SCHEMA public TO CURRENT_USER;

-- Grant all privileges on all tables in the schemas (for existing and future tables)
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA platform_core_game_registry TO CURRENT_USER;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA platform_core_player TO CURRENT_USER;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA platform_core_store TO CURRENT_USER;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO CURRENT_USER;

-- Grant all privileges on all sequences in the schemas
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA platform_core_game_registry TO CURRENT_USER;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA platform_core_player TO CURRENT_USER;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA platform_core_store TO CURRENT_USER;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO CURRENT_USER;

-- Set default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA platform_core_game_registry GRANT ALL ON TABLES TO CURRENT_USER;
ALTER DEFAULT PRIVILEGES IN SCHEMA platform_core_player GRANT ALL ON TABLES TO CURRENT_USER;
ALTER DEFAULT PRIVILEGES IN SCHEMA platform_core_store GRANT ALL ON TABLES TO CURRENT_USER;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO CURRENT_USER;

ALTER DEFAULT PRIVILEGES IN SCHEMA platform_core_game_registry GRANT ALL ON SEQUENCES TO CURRENT_USER;
ALTER DEFAULT PRIVILEGES IN SCHEMA platform_core_player GRANT ALL ON SEQUENCES TO CURRENT_USER;
ALTER DEFAULT PRIVILEGES IN SCHEMA platform_core_store GRANT ALL ON SEQUENCES TO CURRENT_USER;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO CURRENT_USER;