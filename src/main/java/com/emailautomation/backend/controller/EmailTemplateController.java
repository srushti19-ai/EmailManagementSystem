package com.emailautomation.backend.controller;

import com.emailautomation.backend.dto.ApiResponse;
import com.emailautomation.backend.dto.EmailTemplateRequest;
import com.emailautomation.backend.dto.EmailTemplateResponse;
import com.emailautomation.backend.service.EmailTemplateService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/templates")
public class EmailTemplateController {

    private final EmailTemplateService emailTemplateService;

    public EmailTemplateController(EmailTemplateService emailTemplateService) {
        this.emailTemplateService = emailTemplateService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> createTemplate(@Valid @RequestBody EmailTemplateRequest request) {
        EmailTemplateResponse createdTemplate = emailTemplateService.createTemplate(request);
        ApiResponse<EmailTemplateResponse> response = ApiResponse.<EmailTemplateResponse>builder()
                .success(true)
                .message("Template created successfully")
                .data(createdTemplate)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EmailTemplateResponse>>> getTemplates(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20) Pageable pageable) {
            
        Page<EmailTemplateResponse> templates = emailTemplateService.getTemplates(category, name, pageable);
        ApiResponse<Page<EmailTemplateResponse>> response = ApiResponse.<Page<EmailTemplateResponse>>builder()
                .success(true)
                .message("Templates retrieved successfully")
                .data(templates)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> getTemplateById(@PathVariable Long id) {
        EmailTemplateResponse template = emailTemplateService.getTemplateById(id);
        ApiResponse<EmailTemplateResponse> response = ApiResponse.<EmailTemplateResponse>builder()
                .success(true)
                .message("Template retrieved successfully")
                .data(template)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> updateTemplate(
            @PathVariable Long id, @Valid @RequestBody EmailTemplateRequest request) {
            
        EmailTemplateResponse updatedTemplate = emailTemplateService.updateTemplate(id, request);
        ApiResponse<EmailTemplateResponse> response = ApiResponse.<EmailTemplateResponse>builder()
                .success(true)
                .message("Template updated successfully")
                .data(updatedTemplate)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(@PathVariable Long id) {
        emailTemplateService.deleteTemplate(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Template deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }
}
