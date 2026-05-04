-- ============================================================
--  WAVE Application – Complete Database Setup Script
--  Run this in terminal: mysql -u root -p < database_setup.sql
-- ============================================================

DROP DATABASE IF EXISTS wave_db;
CREATE DATABASE wave_db;
USE wave_db;

-- Users table
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'member',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Workspaces table
CREATE TABLE workspaces (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    owner_id   INT          NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Workspace Members table
CREATE TABLE workspace_members (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    workspace_id INT         NOT NULL,
    user_id      INT         NOT NULL,
    role         VARCHAR(20) NOT NULL DEFAULT 'member',
    status       VARCHAR(20) NOT NULL DEFAULT 'active',
    joined_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_workspace_user (workspace_id, user_id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)      REFERENCES users(id)      ON DELETE CASCADE
);

-- Boards table
CREATE TABLE boards (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    workspace_id INT          NOT NULL,
    name         VARCHAR(100) NOT NULL,
    description  TEXT,
    owner_id     INT          NOT NULL,
    visibility   VARCHAR(20)  NOT NULL DEFAULT 'private',
    is_archived  TINYINT(1)   NOT NULL DEFAULT 0,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
    FOREIGN KEY (owner_id)     REFERENCES users(id)      ON DELETE CASCADE
);

-- Board Members table
CREATE TABLE board_members (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    board_id  INT         NOT NULL,
    user_id   INT         NOT NULL,
    role      VARCHAR(20) NOT NULL DEFAULT 'member',
    joined_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_board_user (board_id, user_id),
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE
);

-- Lists table
CREATE TABLE lists (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    board_id    INT          NOT NULL,
    name        VARCHAR(100) NOT NULL,
    position    INT          NOT NULL DEFAULT 0,
    is_archived TINYINT(1)   NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE
);

-- Cards table
CREATE TABLE cards (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    list_id     INT          NOT NULL,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    position    INT          NOT NULL DEFAULT 0,
    due_date    DATE         NULL,
    priority    VARCHAR(20)  NOT NULL DEFAULT 'medium',
    labels      VARCHAR(500) NULL,
    is_archived TINYINT(1)   NOT NULL DEFAULT 0,
    created_by  INT          NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (list_id)    REFERENCES lists(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

-- Card Members table
CREATE TABLE card_members (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    card_id INT NOT NULL,
    user_id INT NOT NULL,
    UNIQUE KEY uq_card_user (card_id, user_id),
    FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Checklist Items table
CREATE TABLE checklist_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    card_id     INT          NOT NULL,
    description VARCHAR(300) NOT NULL,
    is_complete TINYINT(1)   NOT NULL DEFAULT 0,
    position    INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE
);

-- Comments table
CREATE TABLE comments (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    card_id    INT  NOT NULL,
    user_id    INT  NOT NULL,
    content    TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Attachments table
CREATE TABLE attachments (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    card_id     INT          NOT NULL,
    user_id     INT          NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    file_path   VARCHAR(500) NOT NULL,
    file_size   BIGINT       NOT NULL DEFAULT 0,
    uploaded_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Notifications table
CREATE TABLE notifications (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT  NOT NULL,
    message    TEXT NOT NULL,
    is_read    TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Activity Log table
CREATE TABLE activity_log (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    board_id   INT          NOT NULL,
    user_id    INT          NOT NULL,
    action     VARCHAR(500) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE
);

-- ============================================================
-- INSERT SAMPLE DATA
-- ============================================================

-- Password for all test users is: password123
-- SHA-256 hash: ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f

INSERT INTO users (username, email, password_hash, full_name, role) VALUES
('alice', 'alice@wave.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Alice Johnson', 'admin'),
('bob', 'bob@wave.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Bob Smith', 'member'),
('charlie', 'charlie@wave.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Charlie Brown', 'member'),
('diana', 'diana@wave.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Diana Prince', 'member');

-- Workspaces
INSERT INTO workspaces (name, owner_id) VALUES 
('Product Development', 1),
('Marketing Campaign', 2);

-- Workspace Members
INSERT INTO workspace_members (workspace_id, user_id, role, status) VALUES
(1, 1, 'owner', 'active'),
(1, 2, 'admin', 'active'),
(1, 3, 'member', 'active'),
(1, 4, 'member', 'active'),
(2, 2, 'owner', 'active'),
(2, 1, 'admin', 'active'),
(2, 3, 'member', 'active');

-- Boards
INSERT INTO boards (workspace_id, name, description, owner_id, visibility) VALUES
(1, 'Sprint Planning', 'Board for tracking sprint tasks and progress', 1, 'private'),
(1, 'Bug Tracking', 'Track and manage software bugs', 1, 'private'),
(2, 'Content Calendar', 'Plan and schedule marketing content', 2, 'public');

-- Board Members
INSERT INTO board_members (board_id, user_id, role) VALUES
(1, 1, 'owner'),
(1, 2, 'member'),
(1, 3, 'member'),
(2, 1, 'owner'),
(2, 4, 'member'),
(3, 2, 'owner'),
(3, 1, 'member');

-- Lists (Kanban columns)
INSERT INTO lists (board_id, name, position) VALUES
(1, 'To Do', 1),
(1, 'In Progress', 2),
(1, 'Code Review', 3),
(1, 'Done', 4),
(2, 'Reported', 1),
(2, 'Investigating', 2),
(2, 'Fixing', 3),
(2, 'Verified', 4),
(3, 'Ideas', 1),
(3, 'Drafting', 2),
(3, 'Review', 3),
(3, 'Published', 4);

-- Cards
INSERT INTO cards (list_id, title, description, position, priority, due_date, labels, created_by) VALUES
(1, 'Design database schema', 'Create ER diagram and setup MySQL tables', 1, 'high', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'design,database', 1),
(1, 'Implement user authentication', 'Add login and signup with secure hashing', 2, 'critical', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'backend,security', 1),
(2, 'Build Kanban board UI', 'Create drag and drop interface for cards', 1, 'high', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'frontend,ui', 2),
(2, 'Add real-time notifications', 'Implement WebSocket for live updates', 2, 'medium', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'realtime,websocket', 3),
(3, 'Code review for auth module', 'Review pull request for authentication', 1, 'medium', DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'review,security', 1),
(4, 'Deploy to production', 'Prepare deployment checklist', 1, 'high', DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'devops,deployment', 1),
(5, 'Login page crashes on Safari', 'Users report white screen on Safari browser', 1, 'critical', DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'bug,urgent', 4),
(5, 'Images not loading', 'Profile images fail to load intermittently', 2, 'high', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'bug,frontend', 4),
(6, 'Database connection timeout', 'Connection pool exhausted under load', 1, 'high', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'bug,backend', 1),
(7, 'Fix memory leak', 'App consumes increasing memory over time', 1, 'medium', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'bug,performance', 2),
(9, 'Q1 Marketing Strategy', 'Brainstorm Q1 campaign ideas', 1, 'high', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'strategy,planning', 2),
(9, 'Social Media Calendar', 'Plan posts for first quarter', 2, 'medium', DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'social,calendar', 2),
(10, 'Email Newsletter Draft', 'Write content for monthly newsletter', 1, 'high', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'email,content', 3),
(11, 'Review blog posts', 'Edit and approve blog submissions', 1, 'medium', DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'review,content', 1),
(12, 'Launch campaign', 'Execute Q1 marketing launch', 1, 'critical', DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'launch,campaign', 2);

-- Card Members (Assignments)
INSERT INTO card_members (card_id, user_id) VALUES
(1, 1), (1, 2),
(2, 1), (2, 3),
(3, 2), (3, 4),
(4, 3),
(5, 1), (5, 2),
(6, 1), (6, 4),
(7, 4),
(8, 1),
(9, 2),
(10, 2), (10, 3),
(11, 2), (11, 1),
(12, 3),
(13, 1), (13, 2);

-- Checklist Items
INSERT INTO checklist_items (card_id, description, is_complete, position) VALUES
(1, 'Research best practices', 1, 1),
(1, 'Create initial schema', 1, 2),
(1, 'Review with team', 0, 3),
(1, 'Add indexes', 0, 4),
(2, 'Setup JWT library', 1, 1),
(2, 'Create login endpoint', 1, 2),
(2, 'Add password hashing', 1, 3),
(2, 'Implement session management', 0, 4),
(3, 'Design wireframes', 1, 1),
(3, 'Implement drag and drop', 0, 2),
(3, 'Add card details modal', 0, 3);

-- Comments
INSERT INTO comments (card_id, user_id, content) VALUES
(1, 1, 'Should we use UUIDs for primary keys?'),
(1, 2, 'Auto-increment is fine for now, we can scale later.'),
(2, 3, 'Do not forget to add rate limiting!'),
(3, 2, 'Check out the new Tailwind CSS for better styling.'),
(4, 1, 'WebSocket seems heavy, maybe use Server-Sent Events?'),
(7, 4, 'This is affecting all Safari users, high priority!'),
(11, 2, 'Need this draft by Friday.');

-- Notifications
INSERT INTO notifications (user_id, message, is_read) VALUES
(1, 'Welcome to WAVE! Get started by creating your first workspace.', 0),
(2, 'You have been added to Product Development workspace.', 0),
(3, 'You have been assigned to card: Build Kanban board UI', 0),
(4, 'New bug reported: Login page crashes on Safari', 0),
(1, 'Card Design database schema is due in 2 days', 0),
(2, 'Your review is needed for Code review for auth module', 0);

-- Activity Log
INSERT INTO activity_log (board_id, user_id, action) VALUES
(1, 1, 'Created board Sprint Planning'),
(1, 1, 'Added list To Do'),
(1, 1, 'Added list In Progress'),
(1, 2, 'Created card Design database schema'),
(1, 2, 'Assigned user to card Build Kanban board UI'),
(1, 3, 'Moved card Implement user authentication from To Do to In Progress'),
(2, 4, 'Created board Bug Tracking'),
(2, 4, 'Reported bug Login page crashes on Safari'),
(3, 2, 'Created board Content Calendar'),
(3, 2, 'Added card Q1 Marketing Strategy');

-- ============================================================
-- VERIFICATION QUERIES
-- ============================================================
SELECT 'Database setup complete!' AS Status;
SELECT COUNT(*) AS TotalUsers FROM users;
SELECT COUNT(*) AS TotalWorkspaces FROM workspaces;
SELECT COUNT(*) AS TotalBoards FROM boards;
SELECT COUNT(*) AS TotalLists FROM lists;
SELECT COUNT(*) AS TotalCards FROM cards;