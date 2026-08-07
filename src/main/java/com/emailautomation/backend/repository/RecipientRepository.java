package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.Recipient;
import com.emailautomation.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    
    boolean existsByEmailAndOwnerUser(String email, User ownerUser);

    Page<Recipient> findByOwnerUser(User ownerUser, Pageable pageable);

    Page<Recipient> findByOwnerUserAndGroupName(User ownerUser, String groupName, Pageable pageable);

    @Query("SELECT r FROM Recipient r WHERE r.ownerUser = :user " +
           "AND (:query IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(r.email) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Recipient> searchByOwnerUserAndQuery(
            @Param("user") User user,
            @Param("query") String query,
            Pageable pageable);

    List<Recipient> findByOwnerUserAndIdIn(User ownerUser, List<Long> ids);
    List<Recipient> findByOwnerUserAndGroupNameIn(User ownerUser, List<String> groupNames);
}
