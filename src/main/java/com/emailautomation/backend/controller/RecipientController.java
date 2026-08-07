package com.emailautomation.backend.controller;

import com.emailautomation.backend.dto.ApiResponse;
import com.emailautomation.backend.dto.BulkImportResponse;
import com.emailautomation.backend.dto.RecipientRequest;
import com.emailautomation.backend.dto.RecipientResponse;
import com.emailautomation.backend.service.RecipientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/recipients")
public class RecipientController {

    private final RecipientService recipientService;

    public RecipientController(RecipientService recipientService) {
        this.recipientService = recipientService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecipientResponse>> createRecipient(@Valid @RequestBody RecipientRequest request) {
        RecipientResponse createdRecipient = recipientService.createRecipient(request);
        return new ResponseEntity<>(ApiResponse.<RecipientResponse>builder()
                .success(true).message("Recipient created successfully").data(createdRecipient).build(), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RecipientResponse>>> getRecipients(
            @RequestParam(required = false) String groupId,
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<RecipientResponse> recipients = recipientService.getRecipients(groupId, query, pageable);
        return ResponseEntity.ok(ApiResponse.<Page<RecipientResponse>>builder()
                .success(true).message("Recipients retrieved successfully").data(recipients).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipientResponse>> getRecipientById(@PathVariable Long id) {
        RecipientResponse recipient = recipientService.getRecipientById(id);
        return ResponseEntity.ok(ApiResponse.<RecipientResponse>builder()
                .success(true).message("Recipient retrieved successfully").data(recipient).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipientResponse>> updateRecipient(
            @PathVariable Long id, @Valid @RequestBody RecipientRequest request) {
        RecipientResponse updatedRecipient = recipientService.updateRecipient(id, request);
        return ResponseEntity.ok(ApiResponse.<RecipientResponse>builder()
                .success(true).message("Recipient updated successfully").data(updatedRecipient).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecipient(@PathVariable Long id) {
        recipientService.deleteRecipient(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true).message("Recipient deleted successfully").build());
    }

    @PostMapping("/bulk-import")
    public ResponseEntity<ApiResponse<BulkImportResponse>> bulkImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "groupName", required = false) String groupName) {
        
        BulkImportResponse importResponse = recipientService.importCsv(file, groupName);
        
        String message = String.format("Import completed. Imported: %d, Skipped: %d, Duplicates: %d", 
                importResponse.getImportedCount(), importResponse.getSkippedCount(), importResponse.getDuplicateCount());
                
        return ResponseEntity.ok(ApiResponse.<BulkImportResponse>builder()
                .success(true).message(message).data(importResponse).build());
    }
}
