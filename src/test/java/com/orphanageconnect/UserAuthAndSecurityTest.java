package com.orphanageconnect;

import com.orphanageconnect.dto.UserRegistrationDto;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.Role;
import com.orphanageconnect.exception.DuplicateEmailException;
import com.orphanageconnect.repository.UserRepository;
import com.orphanageconnect.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserAuthAndSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setup() {
        // Clear test users if needed
    }

    @Test
    @DisplayName("1 & 16. Registration and Database Persistence with BCrypt Password Hashing")
    public void testUserRegistration() {
        String testEmail = "testuser_" + System.currentTimeMillis() + "@example.com";
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Karthik Raja");
        dto.setEmail(testEmail);
        dto.setPassword("SecretPass123");
        dto.setConfirmPassword("SecretPass123");

        User registered = userService.registerUser(dto);

        assertNotNull(registered.getId());
        assertEquals("Karthik Raja", registered.getFullName());
        assertEquals(testEmail.toLowerCase(), registered.getEmail());
        assertEquals(Role.ROLE_USER, registered.getRole());
        assertTrue(registered.isEnabled());
        // Verify password is encrypted and not stored in plaintext
        assertNotEquals("SecretPass123", registered.getPassword());
        assertTrue(passwordEncoder.matches("SecretPass123", registered.getPassword()));
    }

    @Test
    @DisplayName("2. Duplicate Email Registration Rejection")
    public void testDuplicateEmailRejection() {
        String email = "duplicate_" + System.currentTimeMillis() + "@example.com";
        UserRegistrationDto dto1 = new UserRegistrationDto();
        dto1.setFullName("User One");
        dto1.setEmail(email);
        dto1.setPassword("Pass123");
        dto1.setConfirmPassword("Pass123");
        userService.registerUser(dto1);

        UserRegistrationDto dto2 = new UserRegistrationDto();
        dto2.setFullName("User Two");
        dto2.setEmail(email);
        dto2.setPassword("Pass456");
        dto2.setConfirmPassword("Pass456");

        assertThrows(DuplicateEmailException.class, () -> userService.registerUser(dto2));
    }

    @Test
    @DisplayName("3. Login Success with Valid Credentials")
    public void testLoginSuccess() throws Exception {
        String email = "loginsuccess_" + System.currentTimeMillis() + "@example.com";
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Login Success User");
        dto.setEmail(email);
        dto.setPassword("ValidPassword123");
        dto.setConfirmPassword("ValidPassword123");
        userService.registerUser(dto);

        mockMvc.perform(formLogin("/login").user("email", email).password("ValidPassword123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("4. Login Failure with Invalid Credentials")
    public void testLoginFailure() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", "nonexistent@example.com").password("WrongPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    @DisplayName("5. Unauthenticated Access to Protected Routes Redirects to Login")
    public void testUnauthenticatedAccessRedirects() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/submit-orphanage"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/my-requests"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("6. Role-Based Authorization: USER cannot access /admin/**")
    @WithMockUser(username = "regularuser@example.com", roles = {"USER"})
    public void testUserCannotAccessAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/requests"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("6b. Role-Based Authorization: ADMIN can access /admin/**")
    @WithMockUser(username = "admin@orphanageconnect.org", roles = {"ADMIN"})
    public void testAdminCanAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    @Test
    @DisplayName("17. Logout Terminates Session")
    @WithMockUser(username = "logoutuser@example.com", roles = {"USER"})
    public void testLogout() throws Exception {
        mockMvc.perform(logout("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }
}
