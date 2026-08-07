package com.emailautomation.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating and updating Email Templates.
 * Supports placeholders in the bodyHtml and subject (e.g., {{firstName}}, {{company}}) 
 * which will be substituted dynamically during the email sending process.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailTemplateRequest {

    @NotBlank(message = "Template name is required")
    private String name;

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must be at most 255 characters")
    private String subject;

    @NotBlank(message = "HTML Body is required")
    private String bodyHtml;

    private String category;
}
