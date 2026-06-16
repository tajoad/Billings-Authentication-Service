-- Enable UUID extension if not already active
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. Create the base Permissions Lookup Table
 CREATE TABLE permissions (
     id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
     name VARCHAR(100) NOT NULL UNIQUE, -- e.g., 'user:write', 'user:read'
     description VARCHAR(255),          -- Contextual info for back-office administrators

     -- Audit Fields
     created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
     updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
 );

 -- 2. Create the Many-to-Many Join Table linking Roles and Permissions
 CREATE TABLE role_permissions (
     role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
     permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,

     -- Composite Primary Key guarantees no duplicate mappings
     PRIMARY KEY (role_id, permission_id)
 );

 -- 3. Optimization Indexes for Fast Spring Security GrantedAuthority Mapping
 CREATE INDEX idx_role_permissions_role_id ON role_permissions(role_id);
 CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);