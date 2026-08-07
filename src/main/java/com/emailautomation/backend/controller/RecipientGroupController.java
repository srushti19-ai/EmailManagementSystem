package com.emailautomation.backend.controller;

import com.emailautomation.backend.dto.ApiResponse;
import com.emailautomation.backend.dto.RecipientGroupRequest;
import com.emailautomation.backend.dto.RecipientGroupResponse;
import com.emailautomation.backend.service.RecipientGroupService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipient-groups")
public class RecipientGroupController {

    private final RecipientGroupService groupService;

    public RecipientGroupController(RecipientGroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecipientGroupResponse>> createGroup(@Valid @RequestBody RecipientGroupRequest request) {
        RecipientGroupResponse createdGroup = groupService.createGroup(request);
        return new ResponseEntity<>(ApiResponse.<RecipientGroupResponse>builder()
                .success(true).message("Group created successfully").data(createdGroup).build(), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RecipientGroupResponse>>> getGroups(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<RecipientGroupResponse> groups = groupService.getGroups(pageable);
        return ResponseEntity.ok(ApiResponse.<Page<RecipientGroupResponse>>builder()
                .success(true).message("Groups retrieved successfully").data(groups).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipientGroupResponse>> getGroupById(@PathVariable Long id) {
        RecipientGroupResponse group = groupService.getGroupById(id);
        return ResponseEntity.ok(ApiResponse.<RecipientGroupResponse>builder()
                .success(true).message("Group retrieved successfully").data(group).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipientGroupResponse>> updateGroup(
            @PathVariable Long id, @Valid @RequestBody RecipientGroupRequest request) {
        RecipientGroupResponse updatedGroup = groupService.updateGroup(id, request);
        return ResponseEntity.ok(ApiResponse.<RecipientGroupResponse>builder()
                .success(true).message("Group updated successfully").data(updatedGroup).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true).message("Group deleted successfully").build());
    }
}
