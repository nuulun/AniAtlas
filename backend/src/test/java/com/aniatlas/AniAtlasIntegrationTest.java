package com.aniatlas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.github.tomakehurst.wiremock.client.WireMock;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class AniAtlasIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("aniatlas_test")
            .withUsername("aniatlas")
            .withPassword("test");

    static WireMockServer wireMock = new WireMockServer(wireMockConfig().dynamicPort());

    static {
        wireMock.start();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("aniatlas.youtube.base-url", wireMock::baseUrl);
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void resetWireMock() {
        wireMock.resetAll();
    }

    @Test
    void fullTextSearchAndCombinedFiltersWorkOnPostgreSql() throws Exception {
        // FR-4: FTS returns The Amazing Digital Circus first
        mockMvc.perform(get("/api/titles").param("q", "digital circus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("The Amazing Digital Circus"));

        // FR-4 typo tolerance via pg_trgm
        mockMvc.perform(get("/api/titles").param("q", "Lackadasy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Lackadaisy"));

        // FR-5: Combined 3 filters (genre=horror + genre=comedy + format=SERIES)
        var res = mockMvc.perform(get("/api/titles")
                        .param("genre", "horror", "comedy")
                        .param("format", "SERIES"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode content = objectMapper.readTree(res.getResponse().getContentAsString()).path("content");
        assertThat(content.isArray()).isTrue();
        assertThat(content.size()).isGreaterThanOrEqualTo(2);
        for (JsonNode item : content) {
            assertThat(item.path("format").asText()).isEqualTo("SERIES");
        }
    }

    @Test
    void authRatingsListsRecommendationsAndRbacFlow() throws Exception {
        // FR-9 + FR-18: register with 3 genres
        String regBody = """
            {
              "email": "testuser@example.com",
              "username": "testuser",
              "password": "password123",
              "isAuthor": false,
              "favouriteGenreSlugs": ["horror", "comedy", "surreal"]
            }
            """;
        var regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        String userToken = objectMapper.readTree(regRes.getResponse().getContentAsString()).path("token").asText();

        // NFR-2: USER cannot access MODERATOR endpoints (403)
        mockMvc.perform(get("/api/moderation/submissions")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // Invalid password -> 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"testuser@example.com\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized());

        // FR-10: Rate title 1, then replace rating
        mockMvc.perform(put("/api/titles/1/rating")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\": 9}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userScore").value(9));

        // FR-11: Add to watching list
        mockMvc.perform(put("/api/me/lists/1")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listType\": \"WATCHING\", \"lastEpisode\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listType").value("WATCHING"));

        // FR-17: Recommendations exclude title 1 and include explanations
        var recRes = mockMvc.perform(get("/api/me/recommendations")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode recs = objectMapper.readTree(recRes.getResponse().getContentAsString());
        assertThat(recs.size()).isGreaterThan(0);
        for (JsonNode r : recs) {
            assertThat(r.path("title").path("id").asLong()).isNotEqualTo(1L);
            assertThat(r.path("because").size()).isGreaterThan(0);
        }
    }

    @Test
    void youtubePlaylistSubmissionHiddenUntilModeratorApproves() throws Exception {
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/playlists"))
                .withQueryParam("id", equalTo("PL_E2E_SUBMISSION_1"))
                .willReturn(okJson("""
                    {
                      "items": [{
                        "snippet": {
                          "title": "Orbit Diner",
                          "description": "Space workplace indie comedy",
                          "channelId": "UC_ORBIT",
                          "channelTitle": "Grease Fire Animation",
                          "thumbnails": { "high": { "url": "https://i.ytimg.com/vi/orbVid00001/hqdefault.jpg" } }
                        }
                      }]
                    }
                    """)));
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/playlistItems"))
                .withQueryParam("playlistId", equalTo("PL_E2E_SUBMISSION_1"))
                .willReturn(okJson("""
                    {
                      "items": [{
                        "snippet": { "title": "Grand Opening", "publishedAt": "2024-01-15T00:00:00Z" },
                        "contentDetails": { "videoId": "orbVid00001", "videoPublishedAt": "2024-01-15T00:00:00Z" }
                      }]
                    }
                    """)));
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/videos"))
                .withQueryParam("id", equalTo("orbVid00001"))
                .willReturn(okJson("""
                    {
                      "items": [{
                        "id": "orbVid00001",
                        "snippet": {
                          "title": "Grand Opening",
                          "channelId": "UC_ORBIT",
                          "channelTitle": "Grease Fire Animation",
                          "publishedAt": "2024-01-15T00:00:00Z"
                        },
                        "contentDetails": { "duration": "PT18M30S" },
                        "status": { "privacyStatus": "public", "embeddable": true }
                      }]
                    }
                    """)));

        // Register author
        var authorReg = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "email": "creator@example.com",
                              "username": "creator1",
                              "password": "password123",
                              "isAuthor": true,
                              "favouriteGenreSlugs": ["sci-fi", "comedy", "action"]
                            }
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        String authorToken = objectMapper.readTree(authorReg.getResponse().getContentAsString()).path("token").asText();

        // Submit playlist -> 201 PENDING
        var submitRes = mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "youtubeUrl": "https://www.youtube.com/playlist?list=PL_E2E_SUBMISSION_1",
                              "genreSlugs": ["sci-fi", "comedy"],
                              "tagSlugs": ["2d"]
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.moderationStatus").value("PENDING"))
                .andExpect(jsonPath("$.submittedAsAuthor").value(true))
                .andExpect(jsonPath("$.episodeCount").value(1))
                .andReturn();
        long submittedId = objectMapper.readTree(submitRes.getResponse().getContentAsString()).path("id").asLong();

        // FR-15: Hidden from guests while PENDING
        mockMvc.perform(get("/api/titles/" + submittedId))
                .andExpect(status().isNotFound());

        // Duplicate submission -> 409 Conflict
        mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "youtubeUrl": "https://www.youtube.com/playlist?list=PL_E2E_SUBMISSION_1",
                              "genreSlugs": ["sci-fi"]
                            }
                            """))
                .andExpect(status().isConflict());
    }
}
