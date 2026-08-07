package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.RecipientGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecipientGroupRepository extends JpaRepository<RecipientGroup, Long> {
}
