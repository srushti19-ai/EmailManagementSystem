package com.emailautomation.backend.service;

import com.emailautomation.backend.dto.RecipientGroupRequest;
import com.emailautomation.backend.dto.RecipientGroupResponse;
import com.emailautomation.backend.entity.RecipientGroup;
import com.emailautomation.backend.entity.User;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.exception.DuplicateResourceException;
import com.emailautomation.backend.exception.ResourceNotFoundException;
import com.emailautomation.backend.repository.RecipientGroupRepository;
import com.emailautomation.backend.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class RecipientGroupService {

    private final RecipientGroupRepository groupRepository;

    public RecipientGroupService(RecipientGroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    public RecipientGroupResponse createGroup(RecipientGroupRequest request) {
        User currentUser = getCurrentUser();

        if (groupRepository.existsByGroupNameAndOwnerUser(request.getGroupName(), currentUser)) {
            throw new DuplicateResourceException("You already have a group with this name.");
        }

        RecipientGroup group = RecipientGroup.builder()
                .groupName(request.getGroupName())
                .description(request.getDescription())
                .ownerUser(currentUser)
                .build();

        return mapToResponse(groupRepository.save(group));
    }

    public Page<RecipientGroupResponse> getGroups(Pageable pageable) {
        User currentUser = getCurrentUser();
        if (currentUser.getRole() == Role.ADMIN) {
            return groupRepository.findAll(pageable).map(this::mapToResponse);
        }
        return groupRepository.findByOwnerUser(currentUser, pageable).map(this::mapToResponse);
    }

    public RecipientGroupResponse getGroupById(Long id) {
        return mapToResponse(getGroupIfAuthorized(id));
    }

    public RecipientGroupResponse updateGroup(Long id, RecipientGroupRequest request) {
        RecipientGroup group = getGroupIfAuthorized(id);

        if (!group.getGroupName().equals(request.getGroupName()) && 
            groupRepository.existsByGroupNameAndOwnerUser(request.getGroupName(), group.getOwnerUser())) {
            throw new DuplicateResourceException("You already have a group with this name.");
        }

        group.setGroupName(request.getGroupName());
        group.setDescription(request.getDescription());

        return mapToResponse(groupRepository.save(group));
    }

    public void deleteGroup(Long id) {
        RecipientGroup group = getGroupIfAuthorized(id);
        groupRepository.delete(group);
    }

    private RecipientGroup getGroupIfAuthorized(Long id) {
        RecipientGroup group = groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + id));

        User currentUser = getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !group.getOwnerUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this group");
        }

        return group;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails.getUser();
    }

    private RecipientGroupResponse mapToResponse(RecipientGroup group) {
        return RecipientGroupResponse.builder()
                .id(group.getId())
                .groupName(group.getGroupName())
                .description(group.getDescription())
                .ownerUserId(group.getOwnerUser().getId())
                .build();
    }
}
