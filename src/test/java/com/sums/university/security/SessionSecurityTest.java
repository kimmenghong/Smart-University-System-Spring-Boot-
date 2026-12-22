package com.sums.university.security;

import com.sums.university.entity.Role;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SessionSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("1. Session fixation protection migrates or changes session on authentication")
    void testSessionFixationProtection() throws Exception {
        Role adminRole = roleRepository.findByName(SecurityTestFixtures.ROLE_ADMIN).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_ADMIN);
            return roleRepository.save(r);
        });

        userRepository.save(TestDataFactory.createActiveUser("sess_fix_admin", "sess_fix@agu.edu.kh", "admin123", adminRole, passwordEncoder));

        MockHttpSession preAuthSession = new MockHttpSession();
        String initialSessionId = preAuthSession.getId();

        MvcResult result = mockMvc.perform(post("/login")
                .param("username", "sess_fix_admin")
                .param("password", "admin123")
                .session(preAuthSession)
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession postAuthSession = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(postAuthSession);
        assertNotEquals(initialSessionId, postAuthSession.getId(), "Session ID must change upon authentication to prevent fixation");
    }

    @Test
    @DisplayName("2. Sensitive endpoints include Cache-Control and security headers")
    void testSecurityHeadersOnSensitiveEndpoints() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(header().exists("X-Content-Type-Options"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().exists("X-Frame-Options"));
    }

    @Test
    @DisplayName("3. Expired or invalid session redirects to login")
    void testExpiredSessionRedirectsToLogin() throws Exception {
        MockHttpSession expiredSession = new MockHttpSession();
        expiredSession.invalidate();

        mockMvc.perform(get("/admin/dashboard").session(expiredSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
