package com.voxlens.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voxlens.api.repository.DeviceConsentRepository;
import com.voxlens.api.repository.TaskItemRepository;
import com.voxlens.api.repository.TaskKeywordRepository;
import com.voxlens.api.service.PhotoStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VoxLensController.class)
class VoxLensControllerHealthTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DeviceConsentRepository consentRepo;

    @MockitoBean
    private TaskItemRepository taskRepo;

    @MockitoBean
    private TaskKeywordRepository keywordRepo;

    @MockitoBean
    private PhotoStorageService photoService;

    @Test
    void healthReturnsStatusServiceAndIsoTimestamp() throws Exception {
        Instant before = Instant.now();

        MvcResult result = mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("voxlens-api"))
                .andExpect(jsonPath("$.timestamp").isString())
                .andReturn();

        Instant after = Instant.now();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        String rawTimestamp = body.get("timestamp").asText();
        assertThat(rawTimestamp).endsWith("Z");
        Instant parsed = Instant.parse(rawTimestamp);
        assertThat(parsed).isBetween(before, after);

        verifyNoInteractions(consentRepo, taskRepo, keywordRepo, photoService);
    }

    @Test
    void healthGeneratesFreshTimestampPerRequest() throws Exception {
        MvcResult firstResult = mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timestamp").isString())
                .andReturn();

        Thread.sleep(2);

        MvcResult secondResult = mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timestamp").isString())
                .andReturn();

        Instant firstTs = Instant.parse(
                objectMapper.readTree(firstResult.getResponse().getContentAsString()).get("timestamp").asText());
        Instant secondTs = Instant.parse(
                objectMapper.readTree(secondResult.getResponse().getContentAsString()).get("timestamp").asText());
        assertThat(secondTs).isAfter(firstTs);
    }

    @Test
    void healthRejectsPostMethod() throws Exception {
        mockMvc.perform(post("/api/v1/health"))
                .andExpect(status().isMethodNotAllowed());
    }
}
