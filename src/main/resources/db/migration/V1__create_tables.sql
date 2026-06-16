-- Enable UUID extension if not already active
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ========================================================
-- 1. ROLES TABLE
-- ========================================================
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(50) UNIQUE NOT NULL,

    -- Audit Tracking
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) DEFAULT 'SYSTEM' NOT NULL
);

-- Seed basic roles with systemic audit tags
INSERT INTO roles (name, created_by, updated_by)
VALUES
('ROLE_ADMIN', 'SYSTEM', 'SYSTEM'),
('ROLE_USER', 'SYSTEM', 'SYSTEM');


-- ========================================================
-- 2. ACCOUNTS TABLE
-- ========================================================
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    user_type VARCHAR(50) NOT NULL, -- 'BACKOFFICE' or 'CUSTOMER'
    is_active BOOLEAN DEFAULT TRUE NOT NULL,

    -- Audit Tracking
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100) DEFAULT 'REGISTRATION_ENGINE' NOT NULL, -- Traces creation source
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) DEFAULT 'REGISTRATION_ENGINE' NOT NULL,

    deleted_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT chk_user_type CHECK (user_type IN ('BACKOFFICE', 'CUSTOMER'))
);

CREATE INDEX idx_users_active ON users(id) WHERE deleted_at IS NULL;


-- ========================================================
-- 3. ACCOUNT_ROLES (Many-to-Many Join Table)
-- ========================================================
CREATE TABLE user_roles (
    id UUID DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) DEFAULT 'REGISTRATION_ENGINE' NOT NULL,

    deleted_at TIMESTAMP WITH TIME ZONE
);


-- ========================================================
-- 4. REFRESH TOKENS Table
-- ========================================================
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(500) NOT NULL UNIQUE,
    expiry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    is_revoked BOOLEAN DEFAULT FALSE NOT NULL,

    -- Audit Tracking (Traces token lifecycle activity)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) NOT NULL -- Useful to track if a background clean-up worker revoked it
);

CREATE INDEX idx_refresh_tokens_lookup ON refresh_tokens(token);