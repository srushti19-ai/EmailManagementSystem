package com.emailautomation.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipientGroupRequest {
    @NotBlank(message = "Group name is required")
    private String groupName;
    
    private String description;
}
