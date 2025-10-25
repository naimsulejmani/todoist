package dev.naimsulejmani.todoist.config;

import dev.naimsulejmani.todoist.domain.Company;
import dev.naimsulejmani.todoist.repository.CompanyRepository;
import dev.naimsulejmani.todoist.service.SchemaInitializationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Initializes database schemas for existing companies on application startup.
 * This ensures that all tenant schemas have the required tables.
 * Runs after PublicSchemaInitializer.
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {
    
    private final CompanyRepository companyRepository;
    private final SchemaInitializationService schemaInitializationService;

    @Override
    public void run(String... args) {
        log.info("Checking for existing companies that need schema initialization...");
        
        try {
            List<Company> companies = companyRepository.findAll();
            
            if (companies.isEmpty()) {
                log.info("No existing companies found. Schema initialization will occur on company registration.");
                return;
            }
            
            log.info("Found {} companies. Ensuring their schemas are initialized...", companies.size());
            
            for (Company company : companies) {
                try {
                    log.info("Initializing schema for company: {} ({})", company.getName(), company.getSchemaName());
                    schemaInitializationService.createSchemaWithTables(company.getSchemaName());
                } catch (Exception e) {
                    log.warn("Schema {} already exists or error occurred: {}", company.getSchemaName(), e.getMessage());
                }
            }
            
            log.info("Schema initialization complete!");
            
        } catch (Exception e) {
            log.error("Error during database initialization", e);
        }
    }
}

