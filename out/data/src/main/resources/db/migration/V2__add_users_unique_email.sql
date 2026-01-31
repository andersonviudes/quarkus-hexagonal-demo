-- V2: Add unique constraint on email
-- Author: hexagonal-demo
-- Date: 2026-01-30

ALTER TABLE users ADD CONSTRAINT uk_users_email UNIQUE (email);