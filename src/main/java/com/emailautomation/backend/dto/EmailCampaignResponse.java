package com.emailautomation.backend.dto;

import com.emailautomation.backend.enums.CampaignStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailCampaignResponse {
    private Long id;
    private String subject;
    private String bodyHtml;
    private Long templateId;
    private CampaignStatus status;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
