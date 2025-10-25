package dev.naimsulejmani.todoist.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Ensures the companies table exists in the public schema before any other initialization.
 * This runs before DatabaseInitializer.
 */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class PublicSchemaInitializer implements CommandLineRunner {
    
    private final DataSource dataSource;

    @Override
    public void run(String... args) {
        log.info("Initializing public schema and companies table...");
        
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            // Ensure we're in public schema
            statement.execute("SET search_path TO public");
            
            // Create companies table if it doesn't exist
            String createCompaniesTable = """
                CREATE TABLE IF NOT EXISTS companies (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    schema_name VARCHAR(100) NOT NULL UNIQUE,
                    admin_username VARCHAR(50) NOT NULL,
                    admin_password VARCHAR(255) NOT NULL,
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                );
                
                CREATE INDEX IF NOT EXISTS idx_companies_schema_name ON companies(schema_name);
                CREATE INDEX IF NOT EXISTS idx_companies_active ON companies(active);
                CREATE INDEX IF NOT EXISTS idx_companies_name ON companies(name);
                """;
            
            statement.execute(createCompaniesTable);
            
            log.info("✅ Public schema initialized - companies table ready");
            
        } catch (Exception e) {
            log.error("❌ Failed to initialize public schema", e);
            throw new RuntimeException("Failed to initialize public schema", e);
        }
    }
}

