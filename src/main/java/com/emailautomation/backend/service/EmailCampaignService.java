package com.emailautomation.backend.service;

import com.emailautomation.backend.dto.CampaignSummaryResponse;
import com.emailautomation.backend.dto.EmailCampaignRequest;
import com.emailautomation.backend.dto.EmailCampaignResponse;
import com.emailautomation.backend.entity.*;
import com.emailautomation.backend.enums.CampaignStatus;
import com.emailautomation.backend.enums.DeliveryStatus;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.exception.ResourceNotFoundException;
import com.emailautomation.backend.repository.*;
import com.emailautomation.backend.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmailCampaignService {

    private final EmailCampaignRepository campaignRepository;
    private final EmailRecipientLogRepository logRepository;
    private final EmailTemplateRepository templateRepository;
    private final RecipientRepository recipientRepository;
    private final RecipientGroupRepository groupRepository;

    public EmailCampaignService(EmailCampaignRepository campaignRepository,
                                EmailRecipientLogRepository logRepository,
                                EmailTemplateRepository templateRepository,
                                RecipientRepository recipientRepository,
                                RecipientGroupRepository groupRepository) {
        this.campaignRepository = campaignRepository;
        this.logRepository = logRepository;
        this.templateRepository = templateRepository;
        this.recipientRepository = recipientRepository;
        this.groupRepository = groupRepository;
    }

    public EmailCampaignResponse createCampaign(EmailCampaignRequest request) {
        User currentUser = getCurrentUser();

        EmailTemplate template = null;
        if (request.getTemplateId() != null) {
            template = templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Template not found"));
        }

        EmailCampaign campaign = EmailCampaign.builder()
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .template(template)
                .senderUser(currentUser)
                .status(CampaignStatus.DRAFT)
                .build();

        campaign = campaignRepository.save(campaign);

        // Resolve recipients
        Set<Recipient> uniqueRecipients = new HashSet<>();
        
        if (request.getRecipientIds() != null && !request.getRecipientIds().isEmpty()) {
            uniqueRecipients.addAll(recipientRepository.findByOwnerUserAndIdIn(currentUser, request.getRecipientIds()));
        }

        if (request.getGroupIds() != null && !request.getGroupIds().isEmpty()) {
            List<RecipientGroup> groups = groupRepository.findAllById(request.getGroupIds());
            List<String> groupNames = groups.stream()
                    .filter(g -> g.getOwnerUser().getId().equals(currentUser.getId()))
                    .map(RecipientGroup::getGroupName)
                    .collect(Collectors.toList());
            if (!groupNames.isEmpty()) {
                uniqueRecipients.addAll(recipientRepository.findByOwnerUserAndGroupNameIn(currentUser, groupNames));
            }
        }

        // Deduplicate by email
        Map<String, Recipient> emailToRecipientMap = new HashMap<>();
        for (Recipient recipient : uniqueRecipients) {
            emailToRecipientMap.putIfAbsent(recipient.getEmail().toLowerCase(), recipient);
        }

        // Create logs
        List<EmailRecipientLog> logs = new ArrayList<>();
        for (Recipient recipient : emailToRecipientMap.values()) {
            EmailRecipientLog log = EmailRecipientLog.builder()
                    .campaign(campaign)
                    .recipientEmail(recipient.getEmail())
                    .deliveryStatus(DeliveryStatus.PENDING)
                    .build();
            logs.add(log);
        }

        logRepository.saveAll(logs);

        return mapToResponse(campaign);
    }

    public EmailCampaignResponse updateCampaign(Long id, EmailCampaignRequest request) {
        EmailCampaign campaign = getCampaignIfAuthorized(id);

        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT campaigns can be updated.");
        }

        EmailTemplate template = null;
        if (request.getTemplateId() != null) {
            template = templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Template not found"));
        }

        campaign.setSubject(request.getSubject());
        campaign.setBodyHtml(request.getBodyHtml());
        campaign.setTemplate(template);

        return mapToResponse(campaignRepository.save(campaign));
    }

    @Transactional(readOnly = true)
    public Page<EmailCampaignResponse> getCampaigns(CampaignStatus status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        User currentUser = getCurrentUser();
        Page<EmailCampaign> campaigns = campaignRepository.searchCampaigns(currentUser, status, startDate, endDate, pageable);
        return campaigns.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public CampaignSummaryResponse getCampaignSummary(Long id) {
        EmailCampaign campaign = getCampaignIfAuthorized(id);

        List<Object[]> summary = logRepository.getDeliveryStatusSummary(id);
        Map<DeliveryStatus, Long> deliveryMap = new EnumMap<>(DeliveryStatus.class);
        long totalRecipients = 0;

        for (Object[] row : summary) {
            DeliveryStatus status = (DeliveryStatus) row[0];
            Long count = (Long) row[1];
            deliveryMap.put(status, count);
            totalRecipients += count;
        }

        return CampaignSummaryResponse.builder()
                .campaign(mapToResponse(campaign))
                .totalRecipients(totalRecipients)
                .deliverySummary(deliveryMap)
                .build();
    }

    public void deleteCampaign(Long id) {
        EmailCampaign campaign = getCampaignIfAuthorized(id);

        if (campaign.getStatus() != CampaignStatus.DRAFT && campaign.getStatus() != CampaignStatus.SCHEDULED) {
            throw new IllegalStateException("Only DRAFT or SCHEDULED campaigns can be deleted.");
        }

        logRepository.deleteByCampaignId(id);
        campaignRepository.delete(campaign);
    }

    public EmailCampaignResponse sendNow(Long id) {
        EmailCampaign campaign = getCampaignIfAuthorized(id);

        if (campaign.getStatus() != CampaignStatus.DRAFT && campaign.getStatus() != CampaignStatus.SCHEDULED) {
            throw new IllegalStateException("Campaign must be DRAFT or SCHEDULED to send.");
        }

        campaign.setStatus(CampaignStatus.SENDING);
        // Actual send logic will be handled elsewhere or asynchronously
        return mapToResponse(campaignRepository.save(campaign));
    }

    public EmailCampaignResponse schedule(Long id, LocalDateTime scheduledAt) {
        EmailCampaign campaign = getCampaignIfAuthorized(id);

        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT campaigns can be scheduled.");
        }

        if (scheduledAt == null || scheduledAt.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Schedule date must be in the future.");
        }

        campaign.setStatus(CampaignStatus.SCHEDULED);
        campaign.setScheduledAt(scheduledAt);
        return mapToResponse(campaignRepository.save(campaign));
    }

    public EmailCampaignResponse cancel(Long id) {
        EmailCampaign campaign = getCampaignIfAuthorized(id);

        if (campaign.getStatus() != CampaignStatus.SCHEDULED) {
            throw new IllegalStateException("Only SCHEDULED campaigns can be cancelled.");
        }

        campaign.setStatus(CampaignStatus.CANCELLED);
        campaign.setScheduledAt(null);
        return mapToResponse(campaignRepository.save(campaign));
    }

    private EmailCampaign getCampaignIfAuthorized(Long id) {
        EmailCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !campaign.getSenderUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this campaign");
        }
        return campaign;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails.getUser();
    }

    private EmailCampaignResponse mapToResponse(EmailCampaign campaign) {
        return EmailCampaignResponse.builder()
                .id(campaign.getId())
                .subject(campaign.getSubject())
                .bodyHtml(campaign.getBodyHtml())
                .templateId(campaign.getTemplate() != null ? campaign.getTemplate().getId() : null)
                .status(campaign.getStatus())
                .scheduledAt(campaign.getScheduledAt())
                .sentAt(campaign.getSentAt())
                .createdAt(campaign.getCreatedAt())
                .build();
    }
}
