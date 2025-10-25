package dev.naimsulejmani.todoist.service;

import dev.naimsulejmani.todoist.domain.Company;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.repository.CompanyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;
    private final DataSource dataSource;

    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));
    }

    public Company findBySchemaName(String schemaName) {
        return companyRepository.findBySchemaName(schemaName)
                .orElseThrow(() -> new RuntimeException("Company not found with schema: " + schemaName));
    }

    @Transactional
    public Company create(Company company) {
        // Validate unique name and schema
        if (companyRepository.existsByName(company.getName())) {
            throw new RuntimeException("Company name already exists: " + company.getName());
        }
        if (companyRepository.existsBySchemaName(company.getSchemaName())) {
            throw new RuntimeException("Schema name already exists: " + company.getSchemaName());
        }

        // Create schema for tenant
        createSchema(company.getSchemaName());

        // Save company
        return companyRepository.save(company);
    }

    @Transactional
    public Company update(Long id, Company company) {
        Company existing = findById(id);
        existing.setName(company.getName());
        existing.setActive(company.getActive());
        return companyRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Company company = findById(id);
        company.setActive(false);
        companyRepository.save(company);
    }

    private void createSchema(String schemaName) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(String.format("CREATE SCHEMA IF NOT EXISTS %s", schemaName));
        } catch (Exception e) {
            throw new RuntimeException("Failed to create schema: " + schemaName, e);
        }
    }
}

