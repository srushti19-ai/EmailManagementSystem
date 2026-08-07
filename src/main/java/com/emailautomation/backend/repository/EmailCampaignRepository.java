package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.EmailCampaign;
import com.emailautomation.backend.enums.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailCampaignRepository extends JpaRepository<EmailCampaign, Long> {
    Page<EmailCampaign> findByStatus(CampaignStatus status, Pageable pageable);
    Page<EmailCampaign> findBySenderUserIdOrderByCreatedAtDesc(Long senderUserId, Pageable pageable);
    List<EmailCampaign> findByScheduledAtBeforeAndStatus(LocalDateTime scheduledAt, CampaignStatus status);

    @Query("SELECT c FROM EmailCampaign c WHERE c.senderUser = :user " +
           "AND (:status IS NULL OR c.status = :status) " +
           "AND (cast(:startDate as timestamp) IS NULL OR c.createdAt >= :startDate) " +
           "AND (cast(:endDate as timestamp) IS NULL OR c.createdAt <= :endDate)")
    Page<EmailCampaign> searchCampaigns(
            @Param("user") com.emailautomation.backend.entity.User user,
            @Param("status") CampaignStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
