package com.emailautomation.backend.controller;

import com.emailautomation.backend.dto.EmailCampaignRequest;
import com.emailautomation.backend.entity.EmailCampaign;
import com.emailautomation.backend.entity.Recipient;
import com.emailautomation.backend.entity.RecipientGroup;
import com.emailautomation.backend.entity.User;
import com.emailautomation.backend.enums.CampaignStatus;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.repository.EmailCampaignRepository;
import com.emailautomation.backend.repository.EmailRecipientLogRepository;
import com.emailautomation.backend.repository.RecipientGroupRepository;
import com.emailautomation.backend.repository.RecipientRepository;
import com.emailautomation.backend.repository.UserRepository;
import com.emailautomation.backend.security.CustomUserDetails;
import com.emailautomation.backend.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class EmailCampaignIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipientRepository recipientRepository;

    @Autowired
    private RecipientGroupRepository groupRepository;

    @Autowired
    private EmailCampaignRepository campaignRepository;

    @Autowired
    private EmailRecipientLogRepository logRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private String token;
    private User testUser;
    private Recipient recipient1;
    private Recipient recipient2;
    private RecipientGroup group;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        logRepository.deleteAll();
        campaignRepository.deleteAll();
        recipientRepository.deleteAll();
        groupRepository.deleteAll();
        userRepository.deleteAll();

        testUser = User.builder()
                .username("campuser")
                .email("camp@example.com")
                .password("password")
                .role(Role.USER)
                .isActive(true)
                .build();
        userRepository.save(testUser);

        token = "Bearer " + jwtUtil.generateToken(new CustomUserDetails(testUser));

        group = RecipientGroup.builder()
                .groupName("Test Group")
                .ownerUser(testUser)
                .build();
        groupRepository.save(group);

        recipient1 = Recipient.builder()
                .name("Recipient 1")
                .email("r1@example.com")
                .groupName("Test Group")
                .ownerUser(testUser)
                .build();

        recipient2 = Recipient.builder() // Same email, different name, not in group
                .name("Recipient 2")
                .email("r1@example.com")
                .ownerUser(testUser)
                .build();
        
        recipientRepository.saveAll(List.of(recipient1, recipient2));
    }

    @Test
    void testCreateCampaign_DeduplicatesRecipients() throws Exception {
        EmailCampaignRequest request = EmailCampaignRequest.builder()
                .subject("Test Subject")
                .bodyHtml("<h1>Hello</h1>")
                .groupIds(List.of(group.getId()))
                .recipientIds(List.of(recipient2.getId())) // r2 has same email as r1
                .build();

        mockMvc.perform(post("/api/campaigns")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("DRAFT"));

        assertEquals(1, campaignRepository.count());
        assertEquals(1, logRepository.count()); // Deduplicated to 1 log!
    }

    @Test
    void testCampaignStateTransitions() throws Exception {
        // Create draft directly
        EmailCampaign campaign = EmailCampaign.builder()
                .subject("Draft")
                .bodyHtml("Body")
                .senderUser(testUser)
                .status(CampaignStatus.DRAFT)
                .build();
        campaignRepository.save(campaign);

        // Schedule it
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        mockMvc.perform(post("/api/campaigns/{id}/schedule", campaign.getId())
                        .header("Authorization", token)
                        .param("scheduledAt", future.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SCHEDULED"));

        // Cancel it
        mockMvc.perform(post("/api/campaigns/{id}/cancel", campaign.getId())
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }
}
