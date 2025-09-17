-- Create the product_catalog_db database if it doesn't exist
-- This script runs automatically when PostgreSQL container starts

-- Connect to the default postgres database first
\c postgres;

-- Create the product_catalog_db database
SELECT 'CREATE DATABASE product_catalog_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'product_catalog_db')\gexec

-- Grant privileges to the postgres user
GRANT ALL PRIVILEGES ON DATABASE product_catalog_db TO postgres;

