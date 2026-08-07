package com.emailautomation.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipientResponse {
    private Long id;
    private String name;
    private String email;
    private String groupName;
    private Long ownerUserId;
    private LocalDateTime createdAt;
}
