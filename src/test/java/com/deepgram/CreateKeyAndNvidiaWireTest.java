package com.deepgram;

import static org.assertj.core.api.Assertions.assertThat;

import com.deepgram.core.Environment;
import com.deepgram.core.ObjectMappers;
import com.deepgram.resources.manage.v1.projects.keys.requests.CreateKeyV1Request;
import com.deepgram.types.CreateKeyV1Response;
import com.deepgram.types.Nvidia;
import com.deepgram.types.NvidiaReasoningMode;
import com.deepgram.types.ThinkSettingsV1;
import com.deepgram.types.ThinkSettingsV1Provider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Guards two types introduced by the generator 4.23.1 regen: the typed
 * {@code CreateKeyV1Request} (previously an untyped union in {@code com.deepgram.types}) and the
 * Nvidia Think provider.
 */
class CreateKeyAndNvidiaWireTest {
    private static final ObjectMapper MAPPER = ObjectMappers.JSON_MAPPER;

    private MockWebServer server;
    private DeepgramClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
        String base = server.url("/").toString().replaceAll("/$", "");
        Environment environment = Environment.custom()
                .base(base)
                .production(base)
                .agent(base)
                .agentRest(base)
                .build();
        client = DeepgramClient.builder().apiKey("test").environment(environment).build();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.shutdown();
    }

    @Test
    void createKeySendsTypedBodyWithSnakeCaseFields() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"api_key_id\":\"id-1\",\"comment\":\"ci\",\"scopes\":[\"member\"]}"));

        CreateKeyV1Response response = client.manage()
                .v1()
                .projects()
                .keys()
                .create(
                        "project-1",
                        CreateKeyV1Request.builder()
                                .comment("ci")
                                .addScopes("member")
                                .addScopes("usage:write")
                                .tags(java.util.List.of("sdk"))
                                .timeToLiveInSeconds(120.0)
                                .expirationDate(OffsetDateTime.parse("2027-01-02T03:04:05Z"))
                                .build());

        RecordedRequest request = server.takeRequest(5, TimeUnit.SECONDS);
        assertThat(request).isNotNull();
        assertThat(request.getMethod()).isEqualTo("POST");
        assertThat(request.getPath()).isEqualTo("/v1/projects/project-1/keys");
        JsonNode body = MAPPER.readTree(request.getBody().readUtf8());
        assertThat(body.get("comment").asText()).isEqualTo("ci");
        assertThat(body.get("scopes")).hasSize(2);
        assertThat(body.get("scopes").get(0).asText()).isEqualTo("member");
        assertThat(body.get("tags").get(0).asText()).isEqualTo("sdk");
        assertThat(body.get("time_to_live_in_seconds").asDouble()).isEqualTo(120.0);
        assertThat(OffsetDateTime.parse(body.get("expiration_date").asText()))
                .isEqualTo(OffsetDateTime.parse("2027-01-02T03:04:05Z"));
        assertThat(response.getApiKeyId()).contains("id-1");
    }

    @Test
    void createKeyWithoutScopesSendsEmptyScopesArray() throws Exception {
        // Documented in docs/Migrating-v0.11-to-v0.12.md: the builder only forces `comment`, so an
        // omitted `scopes` is sent as [] (which the live API rejects with HTTP 400).
        String json = MAPPER.writeValueAsString(CreateKeyV1Request.builder().comment("x").build());
        JsonNode body = MAPPER.readTree(json);
        assertThat(body.get("comment").asText()).isEqualTo("x");
        assertThat(body.get("scopes").isArray()).isTrue();
        assertThat(body.get("scopes")).isEmpty();
    }

    @Test
    void nvidiaProviderSerializesAndRoundTrips() throws Exception {
        ThinkSettingsV1Provider provider = ThinkSettingsV1Provider.nvidia(Nvidia.builder()
                .model("nvidia/nemotron-3.5-lightning-30b-a3b")
                .temperature(0.5)
                .reasoningMode(NvidiaReasoningMode.LOW)
                .build());

        JsonNode json = MAPPER.readTree(MAPPER.writeValueAsString(provider));
        assertThat(json.get("type").asText()).isEqualTo("nvidia");
        assertThat(json.get("model").asText()).isEqualTo("nvidia/nemotron-3.5-lightning-30b-a3b");
        assertThat(json.get("temperature").asDouble()).isEqualTo(0.5);
        assertThat(json.get("reasoning_mode").asText()).isEqualTo("low");

        ThinkSettingsV1Provider parsed = MAPPER.readValue(json.toString(), ThinkSettingsV1Provider.class);
        assertThat(parsed.isNvidia()).isTrue();
        assertThat(parsed.getNvidia().get().getModel()).isEqualTo("nvidia/nemotron-3.5-lightning-30b-a3b");
        assertThat(parsed.getNvidia().get().getReasoningMode()).contains(NvidiaReasoningMode.LOW);
        assertThat(parsed).isEqualTo(provider);
    }

    @Test
    void nvidiaProviderRoundTripsInsideThinkSettings() throws Exception {
        ThinkSettingsV1 think = ThinkSettingsV1.builder()
                .provider(ThinkSettingsV1Provider.nvidia(Nvidia.builder()
                        .model("nvidia/nemotron-3.5-lightning-30b-a3b")
                        .build()))
                .prompt("You are a helpful assistant.")
                .build();

        JsonNode json = MAPPER.readTree(MAPPER.writeValueAsString(think));
        assertThat(json.get("provider").get("type").asText()).isEqualTo("nvidia");
        assertThat(json.get("prompt").asText()).isEqualTo("You are a helpful assistant.");

        ThinkSettingsV1 parsed = MAPPER.readValue(json.toString(), ThinkSettingsV1.class);
        assertThat(parsed.getProvider().isNvidia()).isTrue();
        assertThat(parsed).isEqualTo(think);
    }
}
