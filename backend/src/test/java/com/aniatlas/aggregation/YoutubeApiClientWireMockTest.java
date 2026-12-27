package com.aniatlas.aggregation;

import com.aniatlas.catalogue.SourceType;
import com.aniatlas.common.ApiException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class YoutubeApiClientWireMockTest {

    private static WireMockServer wireMock;
    private YoutubeQuotaUsageRepository quotaRepo;
    private YoutubeQuotaTracker quotaTracker;
    private YoutubeApiClient client;

    @BeforeAll
    static void startWireMock() {
        wireMock = new WireMockServer(wireMockConfig().dynamicPort());
        wireMock.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMock.stop();
    }

    @BeforeEach
    void setUp() {
        wireMock.resetAll();
        quotaRepo = mock(YoutubeQuotaUsageRepository.class);
        YoutubeQuotaUsage[] state = { new YoutubeQuotaUsage(LocalDate.now(), 0) };
        when(quotaRepo.findById(any())).thenAnswer(inv -> Optional.of(state[0]));
        when(quotaRepo.save(any())).thenAnswer(inv -> {
            state[0] = inv.getArgument(0);
            return state[0];
        });
        quotaTracker = new YoutubeQuotaTracker(quotaRepo, 9000);
        client = new YoutubeApiClient(RestClient.builder(), quotaTracker, wireMock.baseUrl(), "test-key");
    }

    @Test
    void importsPlaylistWithDeletedAndNonEmbeddableVideosAndTracksQuota() {
        wireMock.stubFor(get(urlPathEqualTo("/playlists"))
                .withQueryParam("id", equalTo("PL_TEST_INDIE_01"))
                .willReturn(okJson("""
                    {
                      "items": [{
                        "snippet": {
                          "title": "Static Carnival",
                          "description": "Surreal indie animated series",
                          "channelId": "UC_LANTERN",
                          "channelTitle": "Lantern Bay Studio",
                          "thumbnails": { "high": { "url": "https://i.ytimg.com/vi/vid00000001/hqdefault.jpg" } }
                        }
                      }]
                    }
                    """)));

        wireMock.stubFor(get(urlPathEqualTo("/playlistItems"))
                .withQueryParam("playlistId", equalTo("PL_TEST_INDIE_01"))
                .willReturn(okJson("""
                    {
                      "items": [
                        {
                          "snippet": { "title": "Pilot", "publishedAt": "2024-03-10T12:00:00Z" },
                          "contentDetails": { "videoId": "vid00000001", "videoPublishedAt": "2024-03-10T12:00:00Z" }
                        },
                        {
                          "snippet": { "title": "Episode 2 (No Embed)", "publishedAt": "2024-06-01T12:00:00Z" },
                          "contentDetails": { "videoId": "vid00000002", "videoPublishedAt": "2024-06-01T12:00:00Z" }
                        },
                        {
                          "snippet": { "title": "Deleted video", "publishedAt": "2024-07-01T12:00:00Z" },
                          "contentDetails": { "videoId": "vid00000003" }
                        }
                      ]
                    }
                    """)));

        wireMock.stubFor(get(urlPathEqualTo("/videos"))
                .withQueryParam("id", equalTo("vid00000001,vid00000002,vid00000003"))
                .willReturn(okJson("""
                    {
                      "items": [
                        {
                          "id": "vid00000001",
                          "snippet": {
                            "title": "Pilot",
                            "channelId": "UC_LANTERN",
                            "channelTitle": "Lantern Bay Studio",
                            "publishedAt": "2024-03-10T12:00:00Z",
                            "thumbnails": { "high": { "url": "https://i.ytimg.com/vi/vid00000001/hqdefault.jpg" } }
                          },
                          "contentDetails": { "duration": "PT24M10S" },
                          "status": { "privacyStatus": "public", "embeddable": true }
                        },
                        {
                          "id": "vid00000002",
                          "snippet": {
                            "title": "Episode 2",
                            "channelId": "UC_LANTERN",
                            "channelTitle": "Lantern Bay Studio",
                            "publishedAt": "2024-06-01T12:00:00Z"
                          },
                          "contentDetails": { "duration": "PT18M00S" },
                          "status": { "privacyStatus": "public", "embeddable": false }
                        }
                      ]
                    }
                    """)));

        var media = client.fetchPlaylist("PL_TEST_INDIE_01");

        assertThat(media.sourceType()).isEqualTo(SourceType.PLAYLIST);
        assertThat(media.title()).isEqualTo("Static Carnival");
        assertThat(media.channelTitle()).isEqualTo("Lantern Bay Studio");
        assertThat(media.releaseYear()).isEqualTo(2024);
        assertThat(media.quotaUnitsConsumed()).isEqualTo(3); // 1 playlists + 1 playlistItems + 1 batched videos
        assertThat(quotaTracker.getStatus().unitsUsed()).isEqualTo(3);

        assertThat(media.episodes()).hasSize(3);
        assertThat(media.episodes().get(0).available()).isTrue();
        assertThat(media.episodes().get(0).embeddable()).isTrue();
        assertThat(media.episodes().get(0).durationSec()).isEqualTo(1450);

        assertThat(media.episodes().get(1).available()).isTrue();
        assertThat(media.episodes().get(1).embeddable()).isFalse();

        assertThat(media.episodes().get(2).available()).isFalse();
        assertThat(media.episodes().get(2).embeddable()).isFalse();
    }

    @Test
    void importsSingleVideoUsingOneQuotaUnit() {
        wireMock.stubFor(get(urlPathEqualTo("/videos"))
                .withQueryParam("id", equalTo("shortVid001"))
                .willReturn(okJson("""
                    {
                      "items": [{
                        "id": "shortVid001",
                        "snippet": {
                          "title": "Paper Moth",
                          "description": "Hand-drawn 2D short",
                          "channelId": "UC_IRI",
                          "channelTitle": "Iri Kessel",
                          "publishedAt": "2023-09-12T10:00:00Z",
                          "thumbnails": { "high": { "url": "https://i.ytimg.com/vi/shortVid001/hqdefault.jpg" } }
                        },
                        "contentDetails": { "duration": "PT11M05S" },
                        "status": { "privacyStatus": "public", "embeddable": true }
                      }]
                    }
                    """)));

        var media = client.fetchSingleVideo("shortVid001");
        assertThat(media.sourceType()).isEqualTo(SourceType.VIDEO);
        assertThat(media.title()).isEqualTo("Paper Moth");
        assertThat(media.episodes()).hasSize(1);
        assertThat(media.episodes().get(0).durationSec()).isEqualTo(665);
        assertThat(media.quotaUnitsConsumed()).isEqualTo(1);
    }

    @Test
    void throwsBadRequestWhenPlaylistMissingOrPrivate() {
        wireMock.stubFor(get(urlPathEqualTo("/playlists"))
                .willReturn(okJson("{\"items\": []}")));

        assertThatThrownBy(() -> client.fetchPlaylist("PL_PRIVATE_0001"))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void throwsServiceUnavailableWhenDailyQuotaBufferExceeded() {
        YoutubeQuotaTracker tightTracker = new YoutubeQuotaTracker(quotaRepo, 2);
        YoutubeApiClient tightClient = new YoutubeApiClient(RestClient.builder(), tightTracker, wireMock.baseUrl(), "test-key");

        wireMock.stubFor(get(urlPathEqualTo("/playlists"))
                .willReturn(okJson("{\"items\": [{\"snippet\": {\"title\": \"X\"}}]}")));
        wireMock.stubFor(get(urlPathEqualTo("/playlistItems"))
                .willReturn(okJson("{\"items\": [{\"contentDetails\": {\"videoId\": \"vid00000001\"}, \"snippet\": {\"title\": \"Ep1\"}}]}")));

        assertThatThrownBy(() -> tightClient.fetchPlaylist("PL_QUOTA_TEST_1"))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getStatus())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
