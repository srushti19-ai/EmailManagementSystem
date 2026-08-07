package com.emailautomation.backend.controller;

import com.emailautomation.backend.entity.Recipient;
import com.emailautomation.backend.entity.User;
import com.emailautomation.backend.enums.Role;
import com.emailautomation.backend.repository.RecipientRepository;
import com.emailautomation.backend.repository.RecipientGroupRepository;
import com.emailautomation.backend.repository.EmailRecipientLogRepository;
import com.emailautomation.backend.repository.EmailCampaignRepository;
import com.emailautomation.backend.repository.EmailTemplateRepository;
import com.emailautomation.backend.repository.UserRepository;
import com.emailautomation.backend.security.JwtUtil;
import com.emailautomation.backend.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@SpringBootTest
@ActiveProfiles("test")
public class RecipientIntegrationTest {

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
    private EmailRecipientLogRepository logRepository;

    @Autowired
    private EmailCampaignRepository campaignRepository;

    @Autowired
    private EmailTemplateRepository templateRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private String token;
    private User testUser;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        logRepository.deleteAll();
        campaignRepository.deleteAll();
        templateRepository.deleteAll();
        recipientRepository.deleteAll();
        groupRepository.deleteAll();
        userRepository.deleteAll();

        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(Role.USER)
                .isActive(true)
                .build();
        userRepository.save(testUser);

        token = "Bearer " + jwtUtil.generateToken(new CustomUserDetails(testUser));
    }

    @Test
    void testBulkImport_ValidCsv() throws Exception {
        String csvContent = "name,email\nJohn Doe,john@example.com\nJane Doe,jane@example.com";
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

        mockMvc.perform(multipart("/api/recipients/bulk-import")
                        .file(file)
                        .param("groupName", "Customers")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.importedCount").value(2))
                .andExpect(jsonPath("$.data.skippedCount").value(0))
                .andExpect(jsonPath("$.data.duplicateCount").value(0))
                .andExpect(jsonPath("$.data.errors", hasSize(0)));

        assertEquals(2, recipientRepository.count());
    }

    @Test
    void testBulkImport_DuplicateEmails() throws Exception {
        // Pre-insert one user
        Recipient existing = Recipient.builder()
                .name("Existing")
                .email("john@example.com")
                .ownerUser(testUser)
                .build();
        recipientRepository.save(existing);

        String csvContent = "name,email\nJohn Doe,john@example.com\nJane Doe,jane@example.com\nDuplicate Jane,jane@example.com";
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

        mockMvc.perform(multipart("/api/recipients/bulk-import")
                        .file(file)
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.importedCount").value(1)) // only Jane Doe gets imported first time
                .andExpect(jsonPath("$.data.skippedCount").value(0))
                .andExpect(jsonPath("$.data.duplicateCount").value(2)) // john is existing, duplicate jane is duplicate
                .andExpect(jsonPath("$.data.errors", hasSize(0)));
    }

    @Test
    void testBulkImport_MalformedAndInvalidEmails() throws Exception {
        String csvContent = "name,email\nJohn Doe,invalid-email\nJustName\nJane Doe,jane@example.com";
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

        mockMvc.perform(multipart("/api/recipients/bulk-import")
                        .file(file)
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.importedCount").value(1)) // only Jane Doe
                .andExpect(jsonPath("$.data.skippedCount").value(2)) // invalid email, missing email
                .andExpect(jsonPath("$.data.errors", hasSize(2)));
    }

    @Test
    void testBulkImport_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", "".getBytes());

        mockMvc.perform(multipart("/api/recipients/bulk-import")
                        .file(file)
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.importedCount").value(0))
                .andExpect(jsonPath("$.data.errors[0]").value("File is empty."));
    }
}
