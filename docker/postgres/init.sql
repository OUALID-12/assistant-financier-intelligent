-- Initialize database schema
-- This script runs automatically when the PostgreSQL container starts

-- Create extensions if needed
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Sample data will be inserted by Spring Boot JPA
-- This file is for any custom database initialization

GRANT ALL PRIVILEGES ON DATABASE financial_assistant TO postgres;
