package com.guifelipetto.feedback.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guifelipetto.feedback.dto.CreateFeedbackRequest;
import com.guifelipetto.feedback.dto.ModerateFeedbackRequest;
import com.guifelipetto.feedback.domain.FeedbackStatus;
import com.guifelipetto.feedback.repository.FeedbackRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FeedbackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FeedbackRepository repository;

    @Value("${app.security.jwt-secret}")
    private String jwtSecret;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void fullModerationLifecycleAndStatsEndpoint() throws Exception {
        CreateFeedbackRequest payload = new CreateFeedbackRequest(
                "Recrutador Tech",
                "Projetos",
                "Excelente organização do código e design muito moderno!"
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/feedbacks")
                        .header("X-Forwarded-For", "192.168.0.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.category", is("UI_UX")))
                .andExpect(jsonPath("$.sentiment", is("POSITIVE")))
                .andReturn();

        String createdId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").asText();

        // Pending feedback is NOT publicly visible yet
        mockMvc.perform(get("/api/v1/feedbacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // Admin endpoint rejects unauthenticated calls
        mockMvc.perform(get("/api/v1/admin/feedbacks"))
                .andExpect(status().isUnauthorized());

        String adminToken = generateAdminJwt();

        // Admin approves feedback
        mockMvc.perform(patch("/api/v1/admin/feedbacks/{id}/status", createdId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ModerateFeedbackRequest(FeedbackStatus.APPROVED))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));

        // Now feedback appears on public list
        mockMvc.perform(get("/api/v1/feedbacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].authorName", is("Recrutador Tech")));

        // Stats endpoint reflects approved positive feedback
        mockMvc.perform(get("/api/v1/feedbacks/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.approved", is(1)))
                .andExpect(jsonPath("$.pending", is(0)))
                .andExpect(jsonPath("$.positive", is(1)));

        // Admin deletes feedback
        mockMvc.perform(delete("/api/v1/admin/feedbacks/{id}", createdId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsInvalidFeedbackPayloadWithProblemDetail() throws Exception {
        CreateFeedbackRequest invalid = new CreateFeedbackRequest("", "", "oi");

        mockMvc.perform(post("/api/v1/feedbacks")
                        .header("X-Forwarded-For", "192.168.0.20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Validation failed")));
    }

    @Test
    void enforcesRateLimitPerClientIp() throws Exception {
        CreateFeedbackRequest payload = new CreateFeedbackRequest(
                "Visitante",
                "Home",
                "Testando proteção contra spam no envio."
        );

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/feedbacks")
                            .header("X-Forwarded-For", "10.99.0.1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/v1/feedbacks")
                        .header("X-Forwarded-For", "10.99.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isTooManyRequests());
    }

    private String generateAdminJwt() {
        return Jwts.builder()
                .subject("admin")
                .claim("roles", List.of("ROLE_ADMIN"))
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
