package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.EmailTemplate;
import com.emailautomation.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {
    Page<EmailTemplate> findByCreatedByAndIsActiveTrue(User createdBy, Pageable pageable);
    Page<EmailTemplate> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
