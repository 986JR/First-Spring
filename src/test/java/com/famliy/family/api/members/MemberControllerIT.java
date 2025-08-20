package com.famliy.family.api.members;

import com.famliy.family.api.TestcontainersConfig;
import com.famliy.family.api.common.dto.MemberDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@TestPropertySource(properties = {
    "spring.security.api-key.value=test-api-key"
})
class MemberControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateMember() throws Exception {
        // Given
        String memberJson = """
                {
                    "fullName": "John Doe",
                    "email": "john.doe@example.com",
                    "phone": "1234567890"
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/v1/members")
                .header("X-API-Key", "test-api-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(memberJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.phone").value("1234567890"));
    }

    @Test
    void shouldReturnUnauthorizedWhenApiKeyIsMissing() throws Exception {
        // Given
        String memberJson = """
                {
                    "fullName": "John Doe",
                    "email": "john.doe@example.com",
                    "phone": "1234567890"
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/v1/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(memberJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnBadRequestWhenValidationFails() throws Exception {
        // Given
        String invalidMemberJson = """
                {
                    "fullName": "",
                    "email": "invalid-email",
                    "phone": ""
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/v1/members")
                .header("X-API-Key", "test-api-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidMemberJson))
                .andExpect(status().isBadRequest());
    }
}