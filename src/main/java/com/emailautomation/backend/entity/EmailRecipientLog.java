package com.emailautomation.backend.entity;

import com.emailautomation.backend.enums.DeliveryStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_recipient_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailRecipientLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private EmailCampaign campaign;

    @Column(nullable = false)
    private String recipientEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus deliveryStatus;

    private String errorMessage;

    private LocalDateTime sentAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
