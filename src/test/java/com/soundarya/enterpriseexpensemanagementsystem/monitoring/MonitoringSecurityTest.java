package com.soundarya.enterpriseexpensemanagementsystem.monitoring;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.jwt;

import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MonitoringSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointShouldBePublic() throws Exception {

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void managerCanAccessMetrics() throws Exception {

        mockMvc.perform(get("/actuator/metrics")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());
    }

    @Test
    void employeeCannotAccessMetrics() throws Exception {

        mockMvc.perform(get("/actuator/metrics")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_EMPLOYEE"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserCannotAccessMetrics()
            throws Exception {

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void openApiDocumentationShouldBeAccessible()
            throws Exception {

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());
    }
}