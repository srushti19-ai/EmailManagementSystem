package com.emailautomation.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipientGroupResponse {
    private Long id;
    private String groupName;
    private String description;
    private Long ownerUserId;
}
