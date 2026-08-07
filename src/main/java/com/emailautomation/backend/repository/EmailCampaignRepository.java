package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.EmailCampaign;
import com.emailautomation.backend.enums.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailCampaignRepository extends JpaRepository<EmailCampaign, Long> {
    Page<EmailCampaign> findByStatus(CampaignStatus status, Pageable pageable);
    Page<EmailCampaign> findBySenderUserIdOrderByCreatedAtDesc(Long senderUserId, Pageable pageable);
    List<EmailCampaign> findByScheduledAtBeforeAndStatus(LocalDateTime scheduledAt, CampaignStatus status);
}
