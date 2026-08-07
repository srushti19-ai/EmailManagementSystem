package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.RecipientGroup;
import com.emailautomation.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecipientGroupRepository extends JpaRepository<RecipientGroup, Long> {
    Page<RecipientGroup> findByOwnerUser(User ownerUser, Pageable pageable);
    Optional<RecipientGroup> findByGroupNameAndOwnerUser(String groupName, User ownerUser);
    boolean existsByGroupNameAndOwnerUser(String groupName, User ownerUser);
}
