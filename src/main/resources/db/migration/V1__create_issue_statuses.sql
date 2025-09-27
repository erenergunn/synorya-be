-- Create issue_statuses table
CREATE TABLE IF NOT EXISTS issue_statuses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    color VARCHAR(7) DEFAULT '#6B7280',
    display_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    is_final BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert default issue statuses
INSERT INTO issue_statuses (name, description, color, display_order, is_active, is_final) VALUES
('To Do', 'Tasks that need to be started', '#6B7280', 1, TRUE, FALSE),
('In Progress', 'Tasks currently being worked on', '#3B82F6', 2, TRUE, FALSE),
('In Review', 'Tasks waiting for review', '#F59E0B', 3, TRUE, FALSE),
('Done', 'Completed tasks', '#10B981', 4, TRUE, TRUE);

-- Update existing issues table to reference issue_statuses
-- Note: This assumes your issues table already exists
-- If you need to migrate existing enum values, you'll need additional logic

-- Add foreign key constraint if not already present
-- ALTER TABLE issues ADD CONSTRAINT fk_issues_status_id
-- FOREIGN KEY (status_id) REFERENCES issue_statuses(id);
