package com.emailautomation.backend.repository;

import com.emailautomation.backend.entity.EmailRecipientLog;
import com.emailautomation.backend.enums.DeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailRecipientLogRepository extends JpaRepository<EmailRecipientLog, Long> {
    Page<EmailRecipientLog> findByCampaignId(Long campaignId, Pageable pageable);
    long countByCampaignIdAndDeliveryStatus(Long campaignId, DeliveryStatus deliveryStatus);
    Page<EmailRecipientLog> findByDeliveryStatus(DeliveryStatus deliveryStatus, Pageable pageable);
}
