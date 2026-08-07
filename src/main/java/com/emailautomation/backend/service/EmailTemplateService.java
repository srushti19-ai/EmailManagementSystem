package com.emailautomation.backend.service;

import com.emailautomation.backend.dto.EmailTemplateRequest;
import com.emailautomation.backend.dto.EmailTemplateResponse;
import com.emailautomation.backend.entity.EmailTemplate;
import com.emailautomation.backend.entity.User;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.exception.ResourceNotFoundException;
import com.emailautomation.backend.repository.EmailTemplateRepository;
import com.emailautomation.backend.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmailTemplateService {

    private final EmailTemplateRepository emailTemplateRepository;

    public EmailTemplateService(EmailTemplateRepository emailTemplateRepository) {
        this.emailTemplateRepository = emailTemplateRepository;
    }

    public EmailTemplateResponse createTemplate(EmailTemplateRequest request) {
        User currentUser = getCurrentUser();

        EmailTemplate template = EmailTemplate.builder()
                .name(request.getName())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .category(request.getCategory())
                .createdBy(currentUser)
                .isActive(true)
                .build();

        return mapToResponse(emailTemplateRepository.save(template));
    }

    public Page<EmailTemplateResponse> getTemplates(String category, String name, Pageable pageable) {
        User currentUser = getCurrentUser();

        Page<EmailTemplate> templates;
        if (currentUser.getRole() == Role.ADMIN) {
            templates = emailTemplateRepository.findAllActiveWithFilters(category, name, pageable);
        } else {
            templates = emailTemplateRepository.findActiveByUserWithFilters(currentUser, category, name, pageable);
        }

        return templates.map(this::mapToResponse);
    }

    public EmailTemplateResponse getTemplateById(Long id) {
        EmailTemplate template = getTemplateIfAuthorized(id);
        return mapToResponse(template);
    }

    public EmailTemplateResponse updateTemplate(Long id, EmailTemplateRequest request) {
        EmailTemplate template = getTemplateIfAuthorized(id);

        template.setName(request.getName());
        template.setSubject(request.getSubject());
        template.setBodyHtml(request.getBodyHtml());
        template.setCategory(request.getCategory());

        return mapToResponse(emailTemplateRepository.save(template));
    }

    public void deleteTemplate(Long id) {
        EmailTemplate template = getTemplateIfAuthorized(id);
        template.setActive(false); // Soft delete
        emailTemplateRepository.save(template);
    }

    private EmailTemplate getTemplateIfAuthorized(Long id) {
        EmailTemplate template = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Email template not found with id: " + id));

        if (!template.isActive()) {
            throw new ResourceNotFoundException("Email template not found with id: " + id);
        }

        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !template.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this template");
        }

        return template;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails.getUser();
    }

    private EmailTemplateResponse mapToResponse(EmailTemplate template) {
        return EmailTemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .subject(template.getSubject())
                .bodyHtml(template.getBodyHtml())
                .category(template.getCategory())
                .createdById(template.getCreatedBy().getId())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .isActive(template.isActive())
                .build();
    }
}
