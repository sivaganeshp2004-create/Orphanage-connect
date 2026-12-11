package com.orphanageconnect;

import com.orphanageconnect.dto.OrphanageSubmissionDto;
import com.orphanageconnect.dto.UserRegistrationDto;
import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.RequestStatus;
import com.orphanageconnect.enums.Role;
import com.orphanageconnect.exception.FileStorageException;
import com.orphanageconnect.repository.OrphanageRepository;
import com.orphanageconnect.repository.OrphanageRequestRepository;
import com.orphanageconnect.repository.UserRepository;
import com.orphanageconnect.service.FileStorageService;
import com.orphanageconnect.service.OrphanageRequestService;
import com.orphanageconnect.service.OrphanageService;
import com.orphanageconnect.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OrphanageWorkflowAndAdminTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrphanageRequestService requestService;

    @Autowired
    private OrphanageService orphanageService;

    @Autowired
    private OrphanageRequestRepository requestRepository;

    @Autowired
    private OrphanageRepository orphanageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private User adminUser;

    @BeforeEach
    public void setup() {
        requestRepository.deleteAll();
        orphanageRepository.deleteAll();

        String userEmail = "submitter_" + System.currentTimeMillis() + "@test.com";
        UserRegistrationDto userDto = new UserRegistrationDto();
        userDto.setFullName("Submission User");
        userDto.setEmail(userEmail);
        userDto.setPassword("Password123");
        userDto.setConfirmPassword("Password123");
        this.testUser = userService.registerUser(userDto);

        String adminEmail = "admin_" + System.currentTimeMillis() + "@test.com";
        User admin = new User("Admin Reviewer", adminEmail, passwordEncoder.encode("AdminPass123"), Role.ROLE_ADMIN);
        this.adminUser = userRepository.save(admin);
    }

    @Test
    @DisplayName("10, 11, & 14. Submission Creates PENDING Request and Hides from Public Directory")
    public void testOrphanageSubmissionWorkflow() {
        OrphanageSubmissionDto dto = new OrphanageSubmissionDto();
        dto.setOrphanageName("Kovai Hope Home");
        dto.setDistrict("Coimbatore");
        dto.setAddress("123 Avinashi Road, Coimbatore");
        dto.setContact("+91 94444 33333");
        dto.setEmail("kovaihope@example.org");
        dto.setDescription("Shelter and care for orphaned girls.");
        dto.setChildrenCount(28);
        dto.setBankName("Canara Bank");
        dto.setAccountNumber("9988776655");
        dto.setIfscCode("CNRB0001234");
        dto.setUpiId("kovaihope@canara");

        // Submit request
        OrphanageRequest request = requestService.submitRequest(dto, testUser);

        assertNotNull(request.getId());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertEquals("Kovai Hope Home", request.getOrphanageName());
        assertNull(request.getReviewedBy());

        // Verify request tracking
        List<OrphanageRequest> userRequests = requestService.getUserRequests(testUser);
        assertEquals(1, userRequests.size());
        assertEquals("Kovai Hope Home", userRequests.get(0).getOrphanageName());

        // 14. CRITICAL: Ensure pending submission does NOT appear in public directory
        List<Orphanage> publicHomes = orphanageService.getAllApprovedOrphanages();
        assertTrue(publicHomes.stream().noneMatch(o -> o.getOrphanageName().equals("Kovai Hope Home")));
        assertEquals(0, orphanageService.countTotalApprovedOrphanages());
    }

    @Test
    @DisplayName("12. Administrator Approval Converts Request to Public Approved Orphanage")
    public void testAdminApprovalWorkflow() {
        OrphanageSubmissionDto dto = new OrphanageSubmissionDto();
        dto.setOrphanageName("Salem Karunai Illam");
        dto.setDistrict("Salem");
        dto.setAddress("5/12 Junction Main Road, Salem");
        dto.setContact("+91 94444 44444");
        dto.setDescription("Holistic development for children.");
        dto.setChildrenCount(35);
        dto.setBankName("State Bank of India");
        dto.setAccountNumber("5544332211");
        dto.setIfscCode("SBIN0005544");
        dto.setUpiId("salemkarunai@sbi");

        OrphanageRequest request = requestService.submitRequest(dto, testUser);
        Long requestId = request.getId();

        // Admin approves the request
        Orphanage approvedOrphanage = requestService.approveRequest(requestId, adminUser);

        assertNotNull(approvedOrphanage.getId());
        assertTrue(approvedOrphanage.isApproved());
        assertEquals("Salem Karunai Illam", approvedOrphanage.getOrphanageName());

        // Verify request entity updated
        OrphanageRequest updatedRequest = requestService.getRequestById(requestId).orElseThrow();
        assertEquals(RequestStatus.APPROVED, updatedRequest.getStatus());
        assertNotNull(updatedRequest.getReviewedAt());
        assertEquals(adminUser.getId(), updatedRequest.getReviewedBy().getId());

        // Verify it is now live in public directory
        List<Orphanage> publicHomes = orphanageService.getAllApprovedOrphanages();
        assertEquals(1, publicHomes.size());
        assertEquals("Salem Karunai Illam", publicHomes.get(0).getOrphanageName());
    }

    @Test
    @DisplayName("13 & 14. Administrator Rejection Stores Reason and Keeps Listing Hidden")
    public void testAdminRejectionWorkflow() {
        OrphanageSubmissionDto dto = new OrphanageSubmissionDto();
        dto.setOrphanageName("Invalid Registration Home");
        dto.setDistrict("Tiruppur");
        dto.setAddress("10 Palladam Road, Tiruppur");
        dto.setContact("+91 94444 55555");
        dto.setDescription("Suspicious listing without clear papers.");
        dto.setBankName("Unknown Bank");
        dto.setAccountNumber("00000000");
        dto.setIfscCode("UNKN0000000");
        dto.setUpiId("invalid@upi");

        OrphanageRequest request = requestService.submitRequest(dto, testUser);
        Long requestId = request.getId();

        // Admin rejects the request with a detailed reason
        String reason = "Registration certificate expired and could not verify trust bank account.";
        OrphanageRequest rejectedRequest = requestService.rejectRequest(requestId, reason, adminUser);

        assertEquals(RequestStatus.REJECTED, rejectedRequest.getStatus());
        assertEquals(reason, rejectedRequest.getRejectionReason());
        assertNotNull(rejectedRequest.getReviewedAt());
        assertEquals(adminUser.getId(), rejectedRequest.getReviewedBy().getId());

        // Ensure rejected listing does NOT appear in public listings
        List<Orphanage> publicHomes = orphanageService.getAllApprovedOrphanages();
        assertTrue(publicHomes.isEmpty());
        assertEquals(0, orphanageService.countTotalApprovedOrphanages());
    }

    @Test
    @DisplayName("15. File Upload Validation Rejects Forbidden File Types")
    public void testFileUploadValidation() {
        // Forbidden executable file upload attempt
        MockMultipartFile maliciousFile = new MockMultipartFile(
                "file", "script.exe", "application/octet-stream", "MZ...executable".getBytes()
        );

        assertThrows(FileStorageException.class, () -> fileStorageService.storePublicImage(maliciousFile));
        assertThrows(FileStorageException.class, () -> fileStorageService.storePrivateDocument(maliciousFile));

        // Allowed image file
        MockMultipartFile validImage = new MockMultipartFile(
                "file", "qr.png", "image/png", new byte[]{1, 2, 3, 4}
        );
        String storedName = fileStorageService.storePublicImage(validImage);
        assertNotNull(storedName);
        assertTrue(storedName.endsWith(".png"));
    }
}
