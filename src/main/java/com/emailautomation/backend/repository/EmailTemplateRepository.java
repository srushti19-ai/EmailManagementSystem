package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.EmailTemplate;
import com.emailautomation.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {
    Page<EmailTemplate> findByCreatedByAndIsActiveTrue(User createdBy, Pageable pageable);
    Page<EmailTemplate> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT e FROM EmailTemplate e WHERE e.isActive = true " +
           "AND (:category IS NULL OR e.category = :category) " +
           "AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<EmailTemplate> findAllActiveWithFilters(
            @Param("category") String category, 
            @Param("name") String name, 
            Pageable pageable);

    @Query("SELECT e FROM EmailTemplate e WHERE e.createdBy = :user AND e.isActive = true " +
           "AND (:category IS NULL OR e.category = :category) " +
           "AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<EmailTemplate> findActiveByUserWithFilters(
            @Param("user") User user,
            @Param("category") String category, 
            @Param("name") String name, 
            Pageable pageable);
}
