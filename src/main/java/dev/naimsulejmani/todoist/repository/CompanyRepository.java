package dev.naimsulejmani.todoist.repository;

import dev.naimsulejmani.todoist.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findBySchemaName(String schemaName);
    Optional<Company> findByName(String name);
    boolean existsBySchemaName(String schemaName);
    boolean existsByName(String name);
}

