-- Seed Roles
INSERT INTO roles (id, name) VALUES ('e7b9b1b6-d242-4f36-9b88-5c7ff26b772c', 'ADMIN');
INSERT INTO roles (id, name) VALUES ('f8a002bc-6a6c-4860-84c1-197e3f2832c3', 'DEVOPS_ENGINEER');
INSERT INTO roles (id, name) VALUES ('a4d2c88f-1a98-4682-8bc0-3f2d29482c3f', 'DEVELOPER');
INSERT INTO roles (id, name) VALUES ('6c7b2a9f-3d60-496a-a82f-2c8b8240cc2e', 'VIEWER');

-- Seed Users (Password is 'password' hashed with BCrypt strength 12)
-- Hash: $2a$12$8rX99r1K2qO9V/0gQ.3Jp.U.wTq7Y6/kR82k1n.ZcI2b8M9n2b7vC
INSERT INTO users (id, username, email, password, active) 
VALUES ('f1b82bc0-20f5-4676-92d6-1b427b3b3a88', 'admin', 'admin@infiniteops.com', '$2a$12$8rX99r1K2qO9V/0gQ.3Jp.U.wTq7Y6/kR82k1n.ZcI2b8M9n2b7vC', true);

INSERT INTO users (id, username, email, password, active) 
VALUES ('c72b2b1a-8260-4b9d-b8d4-bc32fa5a8c9a', 'devops', 'devops@infiniteops.com', '$2a$12$8rX99r1K2qO9V/0gQ.3Jp.U.wTq7Y6/kR82k1n.ZcI2b8M9n2b7vC', true);

INSERT INTO users (id, username, email, password, active) 
VALUES ('4a9f2430-8c20-4e5a-8b8d-2943bfa928ab', 'developer', 'developer@infiniteops.com', '$2a$12$8rX99r1K2qO9V/0gQ.3Jp.U.wTq7Y6/kR82k1n.ZcI2b8M9n2b7vC', true);

INSERT INTO users (id, username, email, password, active) 
VALUES ('821d3f9b-1d7c-4ab4-8022-d7b1a29f8c3c', 'viewer', 'viewer@infiniteops.com', '$2a$12$8rX99r1K2qO9V/0gQ.3Jp.U.wTq7Y6/kR82k1n.ZcI2b8M9n2b7vC', true);

-- Map Users to Roles
INSERT INTO user_roles (user_id, role_id) VALUES ('f1b82bc0-20f5-4676-92d6-1b427b3b3a88', 'e7b9b1b6-d242-4f36-9b88-5c7ff26b772c'); -- admin -> ADMIN
INSERT INTO user_roles (user_id, role_id) VALUES ('c72b2b1a-8260-4b9d-b8d4-bc32fa5a8c9a', 'f8a002bc-6a6c-4860-84c1-197e3f2832c3'); -- devops -> DEVOPS_ENGINEER
INSERT INTO user_roles (user_id, role_id) VALUES ('4a9f2430-8c20-4e5a-8b8d-2943bfa928ab', 'a4d2c88f-1a98-4682-8bc0-3f2d29482c3f'); -- developer -> DEVELOPER
INSERT INTO user_roles (user_id, role_id) VALUES ('821d3f9b-1d7c-4ab4-8022-d7b1a29f8c3c', '6c7b2a9f-3d60-496a-a82f-2c8b8240cc2e'); -- viewer -> VIEWER
