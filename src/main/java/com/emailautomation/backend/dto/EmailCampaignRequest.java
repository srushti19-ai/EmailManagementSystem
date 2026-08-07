package com.emailautomation.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailCampaignRequest {
    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Body HTML is required")
    private String bodyHtml;

    private Long templateId;

    private List<Long> recipientIds;

    private List<Long> groupIds;

    private LocalDateTime scheduledAt;
}
