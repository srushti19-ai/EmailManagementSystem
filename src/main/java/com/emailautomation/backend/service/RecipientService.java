package com.emailautomation.backend.service;

import com.emailautomation.backend.dto.BulkImportResponse;
import com.emailautomation.backend.dto.RecipientRequest;
import com.emailautomation.backend.dto.RecipientResponse;
import com.emailautomation.backend.entity.Recipient;
import com.emailautomation.backend.entity.User;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.exception.DuplicateResourceException;
import com.emailautomation.backend.exception.ResourceNotFoundException;
import com.emailautomation.backend.repository.RecipientRepository;
import com.emailautomation.backend.security.CustomUserDetails;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class RecipientService {

    private final RecipientRepository recipientRepository;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public RecipientService(RecipientRepository recipientRepository) {
        this.recipientRepository = recipientRepository;
    }

    public RecipientResponse createRecipient(RecipientRequest request) {
        User currentUser = getCurrentUser();

        if (recipientRepository.existsByEmailAndOwnerUser(request.getEmail(), currentUser)) {
            throw new DuplicateResourceException("Recipient with this email already exists in your list.");
        }

        Recipient recipient = Recipient.builder()
                .name(request.getName())
                .email(request.getEmail())
                .groupName(request.getGroupName())
                .ownerUser(currentUser)
                .build();

        return mapToResponse(recipientRepository.save(recipient));
    }

    public Page<RecipientResponse> getRecipients(String groupId, String query, Pageable pageable) {
        User currentUser = getCurrentUser();
        Page<Recipient> recipients;

        if (groupId != null && !groupId.isEmpty()) {
            recipients = recipientRepository.findByOwnerUserAndGroupName(currentUser, groupId, pageable);
        } else if (query != null && !query.isEmpty()) {
            recipients = recipientRepository.searchByOwnerUserAndQuery(currentUser, query, pageable);
        } else {
            recipients = recipientRepository.findByOwnerUser(currentUser, pageable);
        }

        return recipients.map(this::mapToResponse);
    }

    public RecipientResponse getRecipientById(Long id) {
        return mapToResponse(getRecipientIfAuthorized(id));
    }

    public RecipientResponse updateRecipient(Long id, RecipientRequest request) {
        Recipient recipient = getRecipientIfAuthorized(id);

        if (!recipient.getEmail().equalsIgnoreCase(request.getEmail()) && 
            recipientRepository.existsByEmailAndOwnerUser(request.getEmail(), recipient.getOwnerUser())) {
            throw new DuplicateResourceException("Recipient with this email already exists in your list.");
        }

        recipient.setName(request.getName());
        recipient.setEmail(request.getEmail());
        recipient.setGroupName(request.getGroupName());

        return mapToResponse(recipientRepository.save(recipient));
    }

    public void deleteRecipient(Long id) {
        Recipient recipient = getRecipientIfAuthorized(id);
        recipientRepository.delete(recipient);
    }

    public BulkImportResponse importCsv(MultipartFile file, String groupName) {
        User currentUser = getCurrentUser();
        BulkImportResponse response = new BulkImportResponse(0, 0, 0, new ArrayList<>());

        if (file.isEmpty()) {
            response.getErrors().add("File is empty.");
            return response;
        }

        try (Reader reader = new InputStreamReader(file.getInputStream());
             CSVReader csvReader = new CSVReader(reader)) {

            String[] line;
            int rowNum = 0;
            while ((line = csvReader.readNext()) != null) {
                rowNum++;
                
                // Skip header if it looks like one
                if (rowNum == 1 && line.length >= 2 && line[0].equalsIgnoreCase("name") && line[1].equalsIgnoreCase("email")) {
                    continue;
                }

                if (line.length < 2) {
                    response.getErrors().add("Row " + rowNum + " is malformed (needs at least name and email).");
                    response.setSkippedCount(response.getSkippedCount() + 1);
                    continue;
                }

                String name = line[0].trim();
                String email = line[1].trim();

                if (!EMAIL_PATTERN.matcher(email).matches()) {
                    response.getErrors().add("Row " + rowNum + " has invalid email: " + email);
                    response.setSkippedCount(response.getSkippedCount() + 1);
                    continue;
                }

                if (recipientRepository.existsByEmailAndOwnerUser(email, currentUser)) {
                    response.setDuplicateCount(response.getDuplicateCount() + 1);
                    continue;
                }

                Recipient recipient = Recipient.builder()
                        .name(name)
                        .email(email)
                        .groupName(groupName)
                        .ownerUser(currentUser)
                        .build();

                recipientRepository.save(recipient);
                response.setImportedCount(response.getImportedCount() + 1);
            }
        } catch (Exception e) {
            response.getErrors().add("Failed to process CSV file: " + e.getMessage());
        }

        return response;
    }

    private Recipient getRecipientIfAuthorized(Long id) {
        Recipient recipient = recipientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found with id: " + id));

        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !recipient.getOwnerUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this recipient");
        }

        return recipient;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails.getUser();
    }

    private RecipientResponse mapToResponse(Recipient recipient) {
        return RecipientResponse.builder()
                .id(recipient.getId())
                .name(recipient.getName())
                .email(recipient.getEmail())
                .groupName(recipient.getGroupName())
                .ownerUserId(recipient.getOwnerUser().getId())
                .createdAt(recipient.getCreatedAt())
                .build();
    }
}
