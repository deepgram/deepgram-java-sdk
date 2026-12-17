package com.deepgram;

import static org.assertj.core.api.Assertions.assertThat;

import com.deepgram.core.ClientOptions;
import com.deepgram.resources.listen.v2.types.ListenV2ConfigureSuccess;
import com.deepgram.resources.listen.v2.types.ListenV2TurnInfo;
import com.deepgram.resources.listen.v2.types.ListenV2TurnInfoWordsItem;
import com.deepgram.resources.listen.v2.types.ListenV2Warning;
import com.deepgram.resources.listen.v2.websocket.V2WebSocketClient;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Forward-compatibility guard for the Listen v2 WebSocket dispatcher.
 *
 * <p>A message type this SDK version does not recognize must NOT be routed to the error handler:
 * GA adds benign control frames to this endpoint over time, and a deployed client must survive
 * them rather than treat them as fatal. The raw frame is still delivered to {@code onMessage(String)}.
 * Mirrors {@code SpeakV2ForwardCompatTest} and the JS/Python SDKs.
 *
 * <p>Drives the private {@code handleIncomingMessage} dispatcher directly (no network) via reflection.
 */
public class ListenV2ForwardCompatTest {

    @Test
    @DisplayName("unknown server message is delivered raw and not routed to onError")
    void unknownMessageIsNotAnError() throws Exception {
        V2WebSocketClient client = new V2WebSocketClient(ClientOptions.builder().build());

        AtomicInteger errorCount = new AtomicInteger();
        AtomicReference<String> rawMessage = new AtomicReference<>();
        client.onError(e -> errorCount.incrementAndGet());
        client.onMessage(rawMessage::set);

        String unknownFrame = "{\"type\":\"FutureMessage\",\"brand_new_field\":123}";

        Method handle = V2WebSocketClient.class.getDeclaredMethod("handleIncomingMessage", String.class);
        handle.setAccessible(true);
        handle.invoke(client, unknownFrame);

        // The unknown frame reached onMessage(String) verbatim...
        assertThat(rawMessage.get()).isEqualTo(unknownFrame);
        // ...and did NOT look like a fatal error to the consumer.
        assertThat(errorCount).hasValue(0);
    }

    @Test
    @DisplayName("Warning server message reaches onWarning without routing to onError")
    void warningMessageReachesWarningHandler() throws Exception {
        V2WebSocketClient client = new V2WebSocketClient(ClientOptions.builder().build());

        AtomicInteger errorCount = new AtomicInteger();
        AtomicReference<ListenV2Warning> warning = new AtomicReference<>();
        client.onError(e -> errorCount.incrementAndGet());
        client.onWarning(warning::set);

        Method handle = V2WebSocketClient.class.getDeclaredMethod("handleIncomingMessage", String.class);
        handle.setAccessible(true);
        handle.invoke(
                client,
                "{\"type\":\"Warning\",\"request_id\":\"request-123\",\"sequence_id\":1,\"code\":\"FORCE_END_TURN_NO_ACTIVE_TURN\",\"description\":\"No active turn\"}");

        assertThat(warning.get()).isNotNull();
        assertThat(warning.get().getCode()).isEqualTo("FORCE_END_TURN_NO_ACTIVE_TURN");
        assertThat(errorCount).hasValue(0);
    }

    @Test
    @DisplayName("ConfigureSuccess redact_usage reaches the typed handler")
    void configureSuccessRedactUsageReachesTypedHandler() throws Exception {
        V2WebSocketClient client = new V2WebSocketClient(ClientOptions.builder().build());

        AtomicReference<ListenV2ConfigureSuccess> configureSuccess = new AtomicReference<>();
        client.onConfigureSuccess(configureSuccess::set);

        Method handle = V2WebSocketClient.class.getDeclaredMethod("handleIncomingMessage", String.class);
        handle.setAccessible(true);
        handle.invoke(
                client,
                "{\"type\":\"ConfigureSuccess\",\"request_id\":\"request-123\",\"thresholds\":{},"
                        + "\"keyterms\":[\"Deepgram\"],\"redact_usage\":true,\"sequence_id\":1}");

        assertThat(configureSuccess.get()).isNotNull();
        assertThat(configureSuccess.get().getRedactUsage()).isEqualTo(Optional.of(true));
    }

    @Test
    @DisplayName("TurnInfo per-word language from flux-general-multi-v1.5 reaches onTurnInfo")
    void turnInfoWordLanguageReachesTypedHandler() throws Exception {
        V2WebSocketClient client = new V2WebSocketClient(ClientOptions.builder().build());

        AtomicInteger errorCount = new AtomicInteger();
        AtomicReference<ListenV2TurnInfo> turnInfo = new AtomicReference<>();
        client.onError(e -> errorCount.incrementAndGet());
        client.onTurnInfo(turnInfo::set);

        Method handle = V2WebSocketClient.class.getDeclaredMethod("handleIncomingMessage", String.class);
        handle.setAccessible(true);
        handle.invoke(
                client,
                "{\"type\":\"TurnInfo\",\"request_id\":\"request-123\",\"sequence_id\":3,"
                        + "\"event\":\"EndOfTurn\",\"turn_index\":0,\"audio_window_start\":0.0,"
                        + "\"audio_window_end\":1.2,\"transcript\":\"No recuerdo mi password.\","
                        + "\"words\":["
                        + "{\"word\":\"No\",\"confidence\":0.98,\"start\":0.0,\"end\":0.2,\"language\":\"es\"},"
                        + "{\"word\":\"recuerdo\",\"confidence\":0.97,\"start\":0.2,\"end\":0.6,\"language\":\"es\"},"
                        + "{\"word\":\"mi\",\"confidence\":0.96,\"start\":0.6,\"end\":0.7,\"language\":\"es\"},"
                        + "{\"word\":\"password.\",\"confidence\":0.95,\"start\":0.7,\"end\":1.1,\"language\":\"en\"}],"
                        + "\"end_of_turn_confidence\":0.9,\"trigger\":\"model\",\"languages\":[\"es\",\"en\"]}");

        assertThat(turnInfo.get()).isNotNull();
        assertThat(turnInfo.get().getWords())
                .extracting(ListenV2TurnInfoWordsItem::getLanguage)
                .containsExactly(Optional.of("es"), Optional.of("es"), Optional.of("es"), Optional.of("en"));
        assertThat(turnInfo.get().getLanguages()).contains(List.of("es", "en"));
        assertThat(errorCount).hasValue(0);
    }

    @Test
    @DisplayName("TurnInfo words without language (v1.0 and English models) parse with an empty language")
    void turnInfoWordWithoutLanguageIsEmpty() throws Exception {
        V2WebSocketClient client = new V2WebSocketClient(ClientOptions.builder().build());

        AtomicReference<ListenV2TurnInfo> turnInfo = new AtomicReference<>();
        client.onTurnInfo(turnInfo::set);

        Method handle = V2WebSocketClient.class.getDeclaredMethod("handleIncomingMessage", String.class);
        handle.setAccessible(true);
        handle.invoke(
                client,
                "{\"type\":\"TurnInfo\",\"request_id\":\"request-123\",\"sequence_id\":3,"
                        + "\"event\":\"Update\",\"turn_index\":0,\"audio_window_start\":0.0,"
                        + "\"audio_window_end\":0.3,\"transcript\":\"Hello\","
                        + "\"words\":[{\"word\":\"Hello\",\"confidence\":0.99,\"start\":0.0,\"end\":0.3}],"
                        + "\"end_of_turn_confidence\":0.1}");

        assertThat(turnInfo.get()).isNotNull();
        assertThat(turnInfo.get().getWords()).singleElement().satisfies(w -> assertThat(w.getLanguage())
                .isEmpty());
    }
}
