package com.emailautomation.backend.dto;

import com.emailautomation.backend.enums.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignSummaryResponse {
    private EmailCampaignResponse campaign;
    private long totalRecipients;
    private Map<DeliveryStatus, Long> deliverySummary;
}
