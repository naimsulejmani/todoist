package dev.naimsulejmani.todoist.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchemaInitializationService {
    private final DataSource dataSource;

    public void createSchemaWithTables(String schemaName) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            // Create schema if not exists
            log.info("Creating schema: {}", schemaName);
            statement.execute(String.format("CREATE SCHEMA IF NOT EXISTS %s", schemaName));
            
            // Set search path to the new schema
            statement.execute(String.format("SET search_path TO %s", schemaName));
            
            // Create tables in the schema
            String createTables = """
                -- Users table
                CREATE TABLE IF NOT EXISTS users (
                    id BIGSERIAL PRIMARY KEY,
                    username VARCHAR(50) NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    full_name VARCHAR(100) NOT NULL,
                    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    company_id BIGINT NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                );
                
                -- Projects table
                CREATE TABLE IF NOT EXISTS projects (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    description VARCHAR(500),
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                );
                
                -- Boards table
                CREATE TABLE IF NOT EXISTS boards (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    description VARCHAR(500),
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    project_id BIGINT NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_board_project FOREIGN KEY (project_id) REFERENCES projects(id)
                );
                
                -- Board Columns table
                CREATE TABLE IF NOT EXISTS board_columns (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(50) NOT NULL,
                    position INTEGER NOT NULL,
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    board_id BIGINT NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_column_board FOREIGN KEY (board_id) REFERENCES boards(id)
                );
                
                -- Tasks table
                CREATE TABLE IF NOT EXISTS tasks (
                    id BIGSERIAL PRIMARY KEY,
                    title VARCHAR(200) NOT NULL,
                    description TEXT,
                    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    board_id BIGINT NOT NULL,
                    column_id BIGINT NOT NULL,
                    assigned_user_id BIGINT,
                    created_by_id BIGINT NOT NULL,
                    due_date TIMESTAMP,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_task_board FOREIGN KEY (board_id) REFERENCES boards(id),
                    CONSTRAINT fk_task_column FOREIGN KEY (column_id) REFERENCES board_columns(id),
                    CONSTRAINT fk_task_assigned_user FOREIGN KEY (assigned_user_id) REFERENCES users(id),
                    CONSTRAINT fk_task_created_by FOREIGN KEY (created_by_id) REFERENCES users(id)
                );
                
                -- Create indexes
                CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
                CREATE INDEX IF NOT EXISTS idx_boards_project ON boards(project_id);
                CREATE INDEX IF NOT EXISTS idx_columns_board ON board_columns(board_id);
                CREATE INDEX IF NOT EXISTS idx_tasks_board ON tasks(board_id);
                CREATE INDEX IF NOT EXISTS idx_tasks_column ON tasks(column_id);
                CREATE INDEX IF NOT EXISTS idx_tasks_assigned_user ON tasks(assigned_user_id);
                
                -- Task Comments table
                CREATE TABLE IF NOT EXISTS task_comments (
                    id BIGSERIAL PRIMARY KEY,
                    content VARCHAR(1000) NOT NULL,
                    task_id BIGINT NOT NULL,
                    user_id BIGINT NOT NULL,
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_comment_task FOREIGN KEY (task_id) REFERENCES tasks(id),
                    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES users(id)
                );
                
                CREATE INDEX IF NOT EXISTS idx_comments_task ON task_comments(task_id);
                CREATE INDEX IF NOT EXISTS idx_comments_user ON task_comments(user_id);
                CREATE INDEX IF NOT EXISTS idx_comments_created ON task_comments(created_at);
                """;
            
            statement.execute(createTables);
            
            // Reset search path
            statement.execute("SET search_path TO public");
            
            log.info("Successfully created schema and tables for: {}", schemaName);
            
        } catch (Exception e) {
            log.error("Failed to create schema and tables for: {}", schemaName, e);
            throw new RuntimeException("Failed to initialize schema: " + schemaName, e);
        }
    }
}

