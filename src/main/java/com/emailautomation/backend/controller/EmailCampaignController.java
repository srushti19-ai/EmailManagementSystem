package com.emailautomation.backend.controller;

import com.emailautomation.backend.dto.ApiResponse;
import com.emailautomation.backend.dto.CampaignSummaryResponse;
import com.emailautomation.backend.dto.EmailCampaignRequest;
import com.emailautomation.backend.dto.EmailCampaignResponse;
import com.emailautomation.backend.enums.CampaignStatus;
import com.emailautomation.backend.service.EmailCampaignService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/campaigns")
public class EmailCampaignController {

    private final EmailCampaignService campaignService;

    public EmailCampaignController(EmailCampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmailCampaignResponse>> createCampaign(@Valid @RequestBody EmailCampaignRequest request) {
        EmailCampaignResponse response = campaignService.createCampaign(request);
        return new ResponseEntity<>(ApiResponse.<EmailCampaignResponse>builder()
                .success(true).message("Campaign created successfully").data(response).build(), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmailCampaignResponse>> updateCampaign(
            @PathVariable Long id, @Valid @RequestBody EmailCampaignRequest request) {
        EmailCampaignResponse response = campaignService.updateCampaign(id, request);
        return ResponseEntity.ok(ApiResponse.<EmailCampaignResponse>builder()
                .success(true).message("Campaign updated successfully").data(response).build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EmailCampaignResponse>>> getCampaigns(
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<EmailCampaignResponse> campaigns = campaignService.getCampaigns(status, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.<Page<EmailCampaignResponse>>builder()
                .success(true).message("Campaigns retrieved successfully").data(campaigns).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CampaignSummaryResponse>> getCampaignSummary(@PathVariable Long id) {
        CampaignSummaryResponse summary = campaignService.getCampaignSummary(id);
        return ResponseEntity.ok(ApiResponse.<CampaignSummaryResponse>builder()
                .success(true).message("Campaign summary retrieved successfully").data(summary).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCampaign(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true).message("Campaign deleted successfully").build());
    }

    @PostMapping("/{id}/send-now")
    public ResponseEntity<ApiResponse<EmailCampaignResponse>> sendNow(@PathVariable Long id) {
        EmailCampaignResponse response = campaignService.sendNow(id);
        return ResponseEntity.ok(ApiResponse.<EmailCampaignResponse>builder()
                .success(true).message("Campaign transitioning to SENDING").data(response).build());
    }

    @PostMapping("/{id}/schedule")
    public ResponseEntity<ApiResponse<EmailCampaignResponse>> schedule(
            @PathVariable Long id, 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime scheduledAt) {
        EmailCampaignResponse response = campaignService.schedule(id, scheduledAt);
        return ResponseEntity.ok(ApiResponse.<EmailCampaignResponse>builder()
                .success(true).message("Campaign SCHEDULED").data(response).build());
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<EmailCampaignResponse>> cancel(@PathVariable Long id) {
        EmailCampaignResponse response = campaignService.cancel(id);
        return ResponseEntity.ok(ApiResponse.<EmailCampaignResponse>builder()
                .success(true).message("Campaign CANCELLED").data(response).build());
    }
}
