package com.deepgram;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.deepgram.core.ObjectMappers;
import com.deepgram.resources.agent.v1.types.AgentV1AgentAudioDone;
import com.deepgram.resources.agent.v1.types.AgentV1ConversationText;
import com.deepgram.resources.agent.v1.types.AgentV1ConversationTextConversationalBehavior;
import com.deepgram.resources.agent.v1.types.AgentV1ConversationTextRole;
import com.deepgram.resources.agent.v1.types.AgentV1ForceEndTurn;
import com.deepgram.resources.agent.v1.types.AgentV1KeepAlive;
import com.deepgram.resources.agent.v1.types.AgentV1ListenUpdated;
import com.deepgram.resources.agent.v1.types.AgentV1PromptUpdated;
import com.deepgram.resources.agent.v1.types.AgentV1SettingsApplied;
import com.deepgram.resources.agent.v1.types.AgentV1SettingsAudioInputEncoding;
import com.deepgram.resources.agent.v1.types.AgentV1SpeakUpdated;
import com.deepgram.resources.agent.v1.types.AgentV1ThinkLiveUpdated;
import com.deepgram.resources.agent.v1.types.AgentV1ThinkUpdated;
import com.deepgram.resources.agent.v1.types.AgentV1UpdateListenListenProvider;
import com.deepgram.resources.agent.v1.types.AgentV1UserStartedSpeaking;
import com.deepgram.resources.listen.v1.media.requests.ListenV1RequestUrl;
import com.deepgram.resources.listen.v1.media.requests.MediaTranscribeRequestOctetStream;
import com.deepgram.resources.listen.v1.types.ListenV1ResultsChannelAlternativesItem;
import com.deepgram.resources.listen.v1.types.ListenV1ResultsMetadata;
import com.deepgram.resources.listen.v1.websocket.V1ConnectOptions;
import com.deepgram.resources.listen.v2.types.ListenV2CloseStream;
import com.deepgram.resources.listen.v2.types.ListenV2Connected;
import com.deepgram.resources.listen.v2.types.ListenV2ConnectedModelInfoItem;
import com.deepgram.resources.listen.v2.types.ListenV2ForceEndTurn;
import com.deepgram.resources.listen.v2.types.ListenV2TurnInfo;
import com.deepgram.resources.listen.v2.types.ListenV2TurnInfoEvent;
import com.deepgram.resources.listen.v2.types.ListenV2TurnInfoWordsItem;
import com.deepgram.resources.listen.v2.types.ListenV2Warning;
import com.deepgram.resources.speak.v2.types.SpeakV2Close;
import com.deepgram.resources.speak.v2.types.SpeakV2ConfigureFailureCode;
import com.deepgram.resources.speak.v2.types.SpeakV2Flush;
import com.deepgram.types.AgentThinkModelAnthropic;
import com.deepgram.types.AgentThinkModelAwsBedrock;
import com.deepgram.types.AgentThinkModelDeepgram;
import com.deepgram.types.AgentThinkModelGoogle;
import com.deepgram.types.AgentThinkModelGroq;
import com.deepgram.types.AgentThinkModelNvidia;
import com.deepgram.types.AgentThinkModelOpenAi;
import com.deepgram.types.AgentThinkModelDeepgramId;
import com.deepgram.types.AgentThinkModelsV1Response;
import com.deepgram.types.AgentThinkModelsV1ResponseModelsItem;
import com.deepgram.types.Deepgram;
import com.deepgram.types.DeepgramListenProviderV2;
import com.deepgram.types.DeepgramModel;
import com.deepgram.types.DeepgramThinkProvider;
import com.deepgram.types.DeepgramThinkProviderModel;
import com.deepgram.types.DeepgramThinkProviderReasoningMode;
import com.deepgram.types.Google;
import com.deepgram.types.GoogleModel;
import com.deepgram.types.GoogleVersion;
import com.deepgram.types.ListenV1LanguageHint;
import com.deepgram.types.ListenV1ResponseMetadata;
import com.deepgram.types.ListenV1ResponseResultsChannelsItemAlternativesItem;
import com.deepgram.types.ListenV1ResponseResultsChannelsItemAlternativesItemWordsItem;
import com.deepgram.types.ListenV2Model;
import com.deepgram.types.ListenV2Redact;
import com.deepgram.types.SharedIntents;
import com.deepgram.types.SharedTopics;
import com.deepgram.types.ThinkSettingsV1;
import com.deepgram.types.ThinkSettingsV1FunctionsItem;
import com.deepgram.types.ThinkSettingsV1Provider;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Coverage for type-shape changes introduced by the 2026-06-15 regeneration:
 *
 * <ul>
 *   <li>{@link ListenV2TurnInfoWordsItem} {@code start}/{@code end} became {@code Optional<Double>} (were required
 *       {@code double}) — the client must tolerate words that omit timestamps.
 *   <li>{@link ListenV2CloseStream} {@code type} is now a fixed {@code "CloseStream"} constant, and its manually
 *       patched {@code equals}/{@code hashCode} pair must honour the {@link Object} contract.
 *   <li>{@link DeepgramListenProviderV2} {@code language_hint} was renamed to {@code language_hints} (a list).
 *   <li>Fields-less message types generate {@code equals()} but no {@code hashCode()}; we patch a consistent
 *       {@code hashCode()} onto each (frozen in {@code .fernignore}). This test guards those patches against a
 *       future regen silently dropping them again — see {@code FieldsLessMessageContract}.
 * </ul>
 */
public class RegenTypesTest {

    private static final ObjectMapper MAPPER = ObjectMappers.JSON_MAPPER;

    @Nested
    @DisplayName("ListenV2TurnInfoWordsItem optional start/end")
    class TurnInfoWordsItem {

        @Test
        @DisplayName("round-trips when start and end are present")
        void roundTripsWithTimestamps() throws Exception {
            ListenV2TurnInfoWordsItem word = ListenV2TurnInfoWordsItem.builder()
                    .word("hello")
                    .confidence(0.97f)
                    .start(1.5)
                    .end(2.25)
                    .build();

            String json = MAPPER.writeValueAsString(word);
            ListenV2TurnInfoWordsItem parsed = MAPPER.readValue(json, ListenV2TurnInfoWordsItem.class);

            assertThat(parsed.getStart()).contains(1.5);
            assertThat(parsed.getEnd()).contains(2.25);
            assertThat(parsed).isEqualTo(word);
        }

        @Test
        @DisplayName("deserializes with start and end absent (no longer required)")
        void toleratesMissingTimestamps() throws Exception {
            String json = "{\"word\":\"hello\",\"confidence\":0.97}";

            ListenV2TurnInfoWordsItem parsed = MAPPER.readValue(json, ListenV2TurnInfoWordsItem.class);

            assertThat(parsed.getWord()).isEqualTo("hello");
            assertThat(parsed.getStart()).isEmpty();
            assertThat(parsed.getEnd()).isEmpty();
        }

        @Test
        @DisplayName("round-trips the per-word language sent by flux-general-multi-v1.5")
        void roundTripsLanguage() throws Exception {
            String json = "{\"word\":\"recuerdo\",\"confidence\":0.97,\"start\":0.2,\"end\":0.6,\"language\":\"es\"}";

            ListenV2TurnInfoWordsItem parsed = MAPPER.readValue(json, ListenV2TurnInfoWordsItem.class);

            assertThat(parsed.getLanguage()).contains("es");
            assertThat(parsed.getAdditionalProperties()).doesNotContainKey("language");
            assertThat(MAPPER.readValue(MAPPER.writeValueAsString(parsed), ListenV2TurnInfoWordsItem.class))
                    .isEqualTo(parsed);
            assertThat(ListenV2TurnInfoWordsItem.builder()
                            .word("recuerdo")
                            .confidence(0.97f)
                            .language("es")
                            .build()
                            .getLanguage())
                    .contains("es");
        }

        @Test
        @DisplayName("language is empty when the model does not send it")
        void languageAbsentIsEmpty() throws Exception {
            ListenV2TurnInfoWordsItem parsed =
                    MAPPER.readValue("{\"word\":\"hello\",\"confidence\":0.97}", ListenV2TurnInfoWordsItem.class);

            assertThat(parsed.getLanguage()).isEmpty();
            assertThat(MAPPER.writeValueAsString(parsed)).doesNotContain("language");
        }

        @Test
        @DisplayName("language builder methods stay default for existing stage implementations")
        void languageMethodsRemainDefault() throws Exception {
            assertThat(ListenV2TurnInfoWordsItem._FinalStage.class
                            .getMethod("language", Optional.class)
                            .isDefault())
                    .isTrue();
            assertThat(ListenV2TurnInfoWordsItem._FinalStage.class
                            .getMethod("language", String.class)
                            .isDefault())
                    .isTrue();
        }
    }

    @Nested
    @DisplayName("ListenV2CloseStream")
    class CloseStream {

        @Test
        @DisplayName("type is the fixed CloseStream constant")
        void typeIsFixedConstant() throws Exception {
            ListenV2CloseStream message = ListenV2CloseStream.builder().build();

            assertThat(message.getType()).isEqualTo("CloseStream");
            assertThat(MAPPER.writeValueAsString(message)).contains("\"type\":\"CloseStream\"");
        }

        @Test
        @DisplayName("equals and hashCode honour the Object contract")
        void equalsHashCodeContract() {
            ListenV2CloseStream a = ListenV2CloseStream.builder().build();
            ListenV2CloseStream b = ListenV2CloseStream.builder().build();

            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }
    }

    @Nested
    @DisplayName("ThinkSettingsV1FunctionsItem deferUntilEot")
    class DeferUntilEot {

        @Test
        @DisplayName("round-trips defer_until_eot")
        void roundTrips() throws Exception {
            ThinkSettingsV1FunctionsItem function =
                    ThinkSettingsV1FunctionsItem.builder().deferUntilEot(true).build();

            String json = MAPPER.writeValueAsString(function);
            ThinkSettingsV1FunctionsItem parsed = MAPPER.readValue(json, ThinkSettingsV1FunctionsItem.class);

            assertThat(json).contains("\"defer_until_eot\":true");
            assertThat(parsed.getDeferUntilEot()).contains(true);
        }
    }

    @Nested
    @DisplayName("Fields-less message types: manual hashCode() patch honours the Object contract")
    class FieldsLessMessageContract {

        @Test
        @DisplayName("equal instances share a hash code across all patched fields-less types")
        void equalsHashCodeContract() {
            // Each type generates equals() (all instances equal) but no hashCode(); we patch a
            // consistent hashCode(). Two freshly-built instances must be equal AND share a hash.
            assertContract(SpeakV2Close.builder().build(), SpeakV2Close.builder().build());
            assertContract(SpeakV2Flush.builder().build(), SpeakV2Flush.builder().build());
            assertContract(AgentV1ListenUpdated.builder().build(), AgentV1ListenUpdated.builder().build());
            assertContract(AgentV1SpeakUpdated.builder().build(), AgentV1SpeakUpdated.builder().build());
            assertContract(AgentV1AgentAudioDone.builder().build(), AgentV1AgentAudioDone.builder().build());
            assertContract(AgentV1SettingsApplied.builder().build(), AgentV1SettingsApplied.builder().build());
            assertContract(
                    AgentV1UserStartedSpeaking.builder().build(),
                    AgentV1UserStartedSpeaking.builder().build());
            assertContract(AgentV1KeepAlive.builder().build(), AgentV1KeepAlive.builder().build());
            assertContract(AgentV1ThinkUpdated.builder().build(), AgentV1ThinkUpdated.builder().build());
            assertContract(AgentV1ThinkLiveUpdated.builder().build(), AgentV1ThinkLiveUpdated.builder().build());
            assertContract(AgentV1PromptUpdated.builder().build(), AgentV1PromptUpdated.builder().build());
            assertContract(AgentV1ForceEndTurn.builder().build(), AgentV1ForceEndTurn.builder().build());
            assertContract(ListenV2ForceEndTurn.builder().build(), ListenV2ForceEndTurn.builder().build());
        }

        private void assertContract(Object a, Object b) {
            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }
    }

    @Nested
    @DisplayName("Agent V1 ConversationText builder compatibility")
    class AgentV1ConversationTextBuilderCompatibility {

        @Test
        void conversationalBehaviorPreservesExistingBuilderStage() throws Exception {
            assertThat(AgentV1ConversationText.ContentStage.class
                            .getMethod("content", String.class)
                            .getReturnType())
                    .isEqualTo(AgentV1ConversationText._FinalStage.class);
            assertThat(AgentV1ConversationText._FinalStage.class
                            .getMethod(
                                    "conversationalBehavior",
                                    AgentV1ConversationTextConversationalBehavior.class)
                            .isDefault())
                    .isTrue();

            AgentV1ConversationText legacy = AgentV1ConversationText.builder()
                    .role(AgentV1ConversationTextRole.ASSISTANT)
                    .content("hello")
                    .build();
            AgentV1ConversationText fromValue = AgentV1ConversationText.builder()
                    .role(AgentV1ConversationTextRole.ASSISTANT)
                    .content("hello")
                    .conversationalBehavior(AgentV1ConversationTextConversationalBehavior.FILLER)
                    .build();
            AgentV1ConversationText fromOptional = AgentV1ConversationText.builder()
                    .role(AgentV1ConversationTextRole.ASSISTANT)
                    .content("hello")
                    .conversationalBehavior(Optional.of(AgentV1ConversationTextConversationalBehavior.BACKCHANNEL))
                    .build();
            AgentV1ConversationText fromEmpty = AgentV1ConversationText.builder()
                    .role(AgentV1ConversationTextRole.ASSISTANT)
                    .content("hello")
                    .conversationalBehavior(Optional.empty())
                    .build();

            assertThat(legacy.getConversationalBehavior())
                    .contains(AgentV1ConversationTextConversationalBehavior.DEFAULT);
            assertThat(fromValue.getConversationalBehavior())
                    .contains(AgentV1ConversationTextConversationalBehavior.FILLER);
            assertThat(fromOptional.getConversationalBehavior())
                    .contains(AgentV1ConversationTextConversationalBehavior.BACKCHANNEL);
            assertThat(fromEmpty.getConversationalBehavior())
                    .contains(AgentV1ConversationTextConversationalBehavior.DEFAULT);
            assertThat(MAPPER.writeValueAsString(fromEmpty))
                    .contains("\"conversational_behavior\":\"default\"");
        }
    }

    @Nested
    @DisplayName("DeepgramListenProviderV2 languageHints")
    class ListenProviderV2 {

        @Test
        @DisplayName("language_hints round-trips as a list")
        void languageHintsRoundTrip() throws Exception {
            DeepgramListenProviderV2 provider = DeepgramListenProviderV2.builder()
                    .model("flux-general-multi")
                    .languageHints(Arrays.asList("en", "es"))
                    .build();

            String json = MAPPER.writeValueAsString(provider);
            assertThat(json).contains("\"language_hints\"");

            DeepgramListenProviderV2 parsed = MAPPER.readValue(json, DeepgramListenProviderV2.class);
            assertThat(parsed.getLanguageHints()).contains(Arrays.asList("en", "es"));
        }
    }

    @Nested
    @DisplayName("Deepgram agent speak provider")
    class AgentSpeakProvider {

        @Test
        @DisplayName("expressivity serializes as an integer")
        void expressivitySerializes() throws Exception {
            Deepgram provider = Deepgram.builder()
                    .model(DeepgramModel.FLUX_KELSEY_EN)
                    .version("v2")
                    .expressivity(1)
                    .build();

            assertThat(MAPPER.writeValueAsString(provider)).contains("\"expressivity\":1");
        }
    }

    @Nested
    @DisplayName("Deepgram think provider")
    class DeepgramThinkProviderShape {

        @Test
        @DisplayName("PhoneLLM round-trips its supported settings")
        void phoneLlmRoundTrips() throws Exception {
            DeepgramThinkProvider provider = DeepgramThinkProvider.builder()
                    .model(DeepgramThinkProviderModel.PHONELLM_MINI_ALPHA2FP8)
                    .version("v1")
                    .temperature(0.4)
                    .reasoningMode(DeepgramThinkProviderReasoningMode.NONE)
                    .build();
            ThinkSettingsV1 settings = ThinkSettingsV1.builder()
                    .provider(ThinkSettingsV1Provider.deepgram(provider))
                    .build();

            String json = MAPPER.writeValueAsString(settings);
            ThinkSettingsV1 parsed = MAPPER.readValue(json, ThinkSettingsV1.class);

            assertThat(json).contains("\"provider\":{\"type\":\"deepgram\"");
            assertThat(json).contains("\"model\":\"phonellm-mini-alpha-2-fp8\"");
            assertThat(json).contains("\"temperature\":0.4");
            assertThat(json).contains("\"reasoning_mode\":\"none\"");
            assertThat(json).doesNotContain("voice_prompt_opt_out");
            assertThat(parsed.getProvider().isDeepgram()).isTrue();
            assertThat(parsed.getProvider().getDeepgram()).contains(provider);
        }

        @Test
        @DisplayName("Think Fast round-trips voice prompt opt out")
        void thinkFastRoundTrips() throws Exception {
            DeepgramThinkProvider provider = DeepgramThinkProvider.builder()
                    .model(DeepgramThinkProviderModel.THINK_FAST)
                    .version("v1")
                    .temperature(0.7)
                    .reasoningMode(DeepgramThinkProviderReasoningMode.LOW)
                    .voicePromptOptOut(true)
                    .build();

            String json = MAPPER.writeValueAsString(ThinkSettingsV1.builder()
                    .provider(ThinkSettingsV1Provider.deepgram(provider))
                    .build());
            ThinkSettingsV1 parsed = MAPPER.readValue(json, ThinkSettingsV1.class);

            assertThat(json).contains("\"model\":\"think-fast\"");
            assertThat(json).contains("\"temperature\":0.7");
            assertThat(json).contains("\"reasoning_mode\":\"low\"");
            assertThat(json).contains("\"voice_prompt_opt_out\":true");
            assertThat(parsed.getProvider().getDeepgram()).contains(provider);
        }

        @Test
        @DisplayName("all reasoning modes round-trip their wire values")
        void reasoningModesRoundTrip() throws Exception {
            for (DeepgramThinkProviderReasoningMode reasoningMode : List.of(
                    DeepgramThinkProviderReasoningMode.NONE,
                    DeepgramThinkProviderReasoningMode.MINIMAL,
                    DeepgramThinkProviderReasoningMode.LOW,
                    DeepgramThinkProviderReasoningMode.MEDIUM,
                    DeepgramThinkProviderReasoningMode.HIGH)) {
                String json = MAPPER.writeValueAsString(reasoningMode);

                assertThat(MAPPER.readValue(json, DeepgramThinkProviderReasoningMode.class)).isEqualTo(reasoningMode);
            }
        }

        @Test
        @DisplayName("canonical PhoneLLM constant and deprecated alias share the wire value")
        void phoneLlmCanonicalConstantAndAliasRoundTrip() throws Exception {
            DeepgramThinkProviderModel canonical = DeepgramThinkProviderModel.PHONELLM_MINI_ALPHA2FP8;
            DeepgramThinkProviderModel deprecated = DeepgramThinkProviderModel.PHONELLM_MINI_ALPHA_2_FP8;

            assertThat(canonical).isSameAs(deprecated);
            assertThat(canonical.getEnumValue())
                    .isEqualTo(DeepgramThinkProviderModel.Value.PHONELLM_MINI_ALPHA_2_FP8);
            assertThat(DeepgramThinkProviderModel.valueOf(canonical.toString())).isSameAs(canonical);
            assertThat(DeepgramThinkProviderModel.valueOf(deprecated.toString())).isSameAs(canonical);
            assertThat(MAPPER.writeValueAsString(canonical)).isEqualTo("\"phonellm-mini-alpha-2-fp8\"");
            assertThat(MAPPER.writeValueAsString(deprecated)).isEqualTo("\"phonellm-mini-alpha-2-fp8\"");
            assertThat(MAPPER.readValue("\"phonellm-mini-alpha-2-fp8\"", DeepgramThinkProviderModel.class))
                    .isSameAs(canonical);
        }

        @Test
        @DisplayName("canonical PhoneLLM constant matches legacy enum switch cases")
        void phoneLlmMatchesLegacyEnumSwitchCase() {
            DeepgramThinkProviderModel model = DeepgramThinkProviderModel.PHONELLM_MINI_ALPHA2FP8;

            String result;
            switch (model.getEnumValue()) {
                case PHONELLM_MINI_ALPHA_2_FP8:
                    result = "phonellm";
                    break;
                default:
                    result = "unknown";
            }

            assertThat(result).isEqualTo("phonellm");
        }
    }

    @Nested
    @DisplayName("DeepgramModel public constants")
    class DeepgramModelConstants {

        @Test
        @DisplayName("all public constants parse and JSON round-trip as known values")
        void publicConstantsRoundTrip() throws Exception {
            for (Field field : DeepgramModel.class.getFields()) {
                if (field.getType() != DeepgramModel.class || !Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                DeepgramModel model = (DeepgramModel) field.get(null);

                assertThat(model.getEnumValue()).as(field.getName()).isNotEqualTo(DeepgramModel.Value.UNKNOWN);
                assertThat(DeepgramModel.valueOf(model.toString())).as(field.getName()).isEqualTo(model);
                String json = MAPPER.writeValueAsString(model);
                assertThat(MAPPER.readValue(json, DeepgramModel.class)).as(field.getName()).isEqualTo(model);
            }
        }
    }

    @Nested
    @DisplayName("DeepgramModel.FLUX_RENEE_EN")
    class FluxReneeConstant {

        @Test
        @DisplayName("resolves, carries the right wire value, and round-trips")
        void reneeConstantSurvives() throws Exception {
            // Docs PR #1414 relisted flux-renee-en, so Fern generates it again and the manual patch
            // is gone. This guards the constant against a future spec delisting dropping it unnoticed.
            assertThat(DeepgramModel.FLUX_RENEE_EN.toString()).isEqualTo("flux-renee-en");
            assertThat(DeepgramModel.FLUX_RENEE_EN.getEnumValue()).isEqualTo(DeepgramModel.Value.FLUX_RENEE_EN);
            assertThat(DeepgramModel.valueOf("flux-renee-en")).isEqualTo(DeepgramModel.FLUX_RENEE_EN);

            String json = MAPPER.writeValueAsString(DeepgramModel.FLUX_RENEE_EN);
            assertThat(json).isEqualTo("\"flux-renee-en\"");
            assertThat(MAPPER.readValue(json, DeepgramModel.class)).isEqualTo(DeepgramModel.FLUX_RENEE_EN);
        }
    }

    @Nested
    @DisplayName("2026-10-23 multilingual Listen V1 fields")
    class MultilingualListenV1 {

        @Test
        void deserializesStreamingAndPreRecordedLanguageMetadata() throws Exception {
            String json = "{\"transcript\":\"hola\",\"confidence\":0.9,\"languages\":[\"es\"],"
                    + "\"languages_hinted\":[\"en\",\"es\"],\"words\":[]}";

            ListenV1ResultsChannelAlternativesItem streaming =
                    MAPPER.readValue(json, ListenV1ResultsChannelAlternativesItem.class);
            ListenV1ResponseResultsChannelsItemAlternativesItem prerecorded =
                    MAPPER.readValue(json, ListenV1ResponseResultsChannelsItemAlternativesItem.class);

            assertThat(streaming.getLanguages()).contains(List.of("es"));
            assertThat(streaming.getLanguagesHinted()).contains(List.of("en", "es"));
            assertThat(prerecorded.getLanguages()).contains(List.of("es"));
            assertThat(prerecorded.getLanguagesHinted()).contains(List.of("en", "es"));
        }
    }

    @Nested
    @DisplayName("2026-10-23 Listen V1 builder compatibility")
    class ListenV1BuilderCompatibility {

        @Test
        void languageHintMethodsRemainDefaultForExistingBuilderImplementations() throws Exception {
            assertThat(V1ConnectOptions._FinalStage.class
                            .getMethod("languageHint", Optional.class)
                            .isDefault())
                    .isTrue();
            assertThat(V1ConnectOptions._FinalStage.class
                            .getMethod("languageHint", ListenV1LanguageHint.class)
                            .isDefault())
                    .isTrue();
            assertLanguageHintDefaults(ListenV1RequestUrl._FinalStage.class);
            assertLanguageHintDefaults(MediaTranscribeRequestOctetStream._FinalStage.class);
        }

        private void assertLanguageHintDefaults(Class<?> builderStage) throws Exception {
            assertThat(builderStage.getMethod("languageHint", Optional.class).isDefault()).isTrue();
            assertThat(builderStage.getMethod("languageHint", List.class).isDefault()).isTrue();
            assertThat(builderStage.getMethod("languageHint", String.class).isDefault()).isTrue();
        }
    }

    /**
     * Coverage for public-surface changes introduced by the 2026-08-11 regeneration. These are
     * breaking (documented in {@code docs/Migrating-v0.7-to-v0.8.md}); the tests pin the new typed
     * API shapes so a future regen can't silently reshape them again without a failing guard.
     */
    @Nested
    @DisplayName("2026-08-11 regen type shapes")
    class Regen20260811 {

        @Test
        @DisplayName("AgentV1UpdateListenListen provider is a V1/V2 union: v2 variant round-trips")
        void updateListenProviderUnionV2() throws Exception {
            // provider was retyped from a bare DeepgramListenProviderV2 to this discriminated union.
            // Guard the v2 factory + accessors (the migration path) and that the payload survives
            // serialization (the nested provider model must appear on the wire).
            DeepgramListenProviderV2 v2 =
                    DeepgramListenProviderV2.builder().model("flux-general-en").build();
            AgentV1UpdateListenListenProvider provider = AgentV1UpdateListenListenProvider.v2(v2);

            assertThat(provider.isV2()).isTrue();
            assertThat(provider.isV1()).isFalse();
            assertThat(provider.getV2()).contains(v2);
            assertThat(MAPPER.writeValueAsString(provider)).contains("flux-general-en");
        }

        @Test
        @DisplayName("Google.version is a GoogleVersion enum serializing to its wire value")
        void googleVersionEnum() throws Exception {
            Google google = Google.builder()
                    .model(GoogleModel.GEMINI25FLASH)
                    .version(GoogleVersion.V1BETA)
                    .build();

            assertThat(google.getVersion()).contains(GoogleVersion.V1BETA);
            assertThat(MAPPER.writeValueAsString(google)).contains("\"version\":\"v1beta\"");
        }

        @Test
        @DisplayName("ListenV2Redact enum serializes to its raw wire value")
        void listenV2RedactWireValue() {
            assertThat(ListenV2Redact.NUMBERS.toString()).isEqualTo("numbers");
            assertThat(ListenV2Redact.AGGRESSIVE_NUMBERS.toString()).isEqualTo("aggressive_numbers");
        }
    }

    @Nested
    @DisplayName("2026-08-19 regen read-side fields")
    class Regen20260819 {

        @Test
        @DisplayName("ListenV2TurnInfo.trigger is surfaced when the server sends it")
        void turnInfoTriggerPresent() throws Exception {
            // trigger identifies what ended a turn. Typed as an open String rather than an enum, so a
            // new server-side value cannot break a deployed client. "manual" is the value a
            // ForceEndTurn produces; this fixture mirrors the live EndOfTurn frame exactly.
            String json = "{\"type\":\"TurnInfo\",\"request_id\":\"req-1\",\"sequence_id\":3,"
                    + "\"event\":\"EndOfTurn\",\"turn_index\":0,\"audio_window_start\":0.0,"
                    + "\"audio_window_end\":1.5,\"transcript\":\"hello\",\"end_of_turn_confidence\":0.91,"
                    + "\"trigger\":\"manual\"}";

            ListenV2TurnInfo turn = MAPPER.readValue(json, ListenV2TurnInfo.class);

            assertThat(turn.getTrigger()).contains("manual");
            assertThat(turn.getEvent()).isEqualTo(ListenV2TurnInfoEvent.END_OF_TURN);
        }

        @Test
        @DisplayName("ListenV2TurnInfo.trigger is empty when the server omits it")
        void turnInfoTriggerAbsent() throws Exception {
            // trigger is documented as present on EndOfTurn and only there, and a deployment without
            // the feature omits it entirely. Either way the absent case must parse cleanly rather
            // than failing or defaulting to a value.
            String json = "{\"type\":\"TurnInfo\",\"request_id\":\"req-1\",\"sequence_id\":1,"
                    + "\"event\":\"Update\",\"turn_index\":0,\"audio_window_start\":0.0,"
                    + "\"audio_window_end\":0.5,\"transcript\":\"\",\"end_of_turn_confidence\":0.1}";

            ListenV2TurnInfo turn = MAPPER.readValue(json, ListenV2TurnInfo.class);

            assertThat(turn.getTrigger()).isEmpty();
        }

        @Test
        @DisplayName("ListenV1 results metadata exposes diarize_info (model_uuid + arch)")
        void resultsMetadataDiarizeInfo() throws Exception {
            String json = "{\"request_id\":\"req-2\",\"model_uuid\":\"m-uuid\","
                    + "\"model_info\":{\"name\":\"nova-3\",\"version\":\"1\",\"arch\":\"nova-3\"},"
                    + "\"diarize_info\":{\"model_uuid\":\"d-uuid\",\"arch\":\"v1\"}}";

            ListenV1ResultsMetadata meta = MAPPER.readValue(json, ListenV1ResultsMetadata.class);

            assertThat(meta.getDiarizeInfo()).isPresent();
            assertThat(meta.getDiarizeInfo().get().getModelUuid()).isEqualTo("d-uuid");
            assertThat(meta.getDiarizeInfo().get().getArch()).isEqualTo("v1");
        }

        @Test
        @DisplayName("ListenV1 results metadata diarize_info is empty when diarization is off")
        void resultsMetadataDiarizeInfoAbsent() throws Exception {
            String json = "{\"request_id\":\"req-2\",\"model_uuid\":\"m-uuid\","
                    + "\"model_info\":{\"name\":\"nova-3\",\"version\":\"1\",\"arch\":\"nova-3\"}}";

            ListenV1ResultsMetadata meta = MAPPER.readValue(json, ListenV1ResultsMetadata.class);

            assertThat(meta.getDiarizeInfo()).isEmpty();
        }

        @Test
        @DisplayName("ListenV1 response metadata exposes its own diarize_info variant")
        void responseMetadataDiarizeInfo() throws Exception {
            // The pre-recorded response carries a parallel DiarizeInfo type under com.deepgram.types;
            // both were added this regen, so both need a guard.
            String json = "{\"request_id\":\"req-3\",\"created\":\"2026-08-19T00:00:00Z\","
                    + "\"duration\":1.0,\"channels\":1,\"sha256\":\"abc\",\"transaction_key\":\"tk\","
                    + "\"model_info\":{},\"diarize_info\":{\"model_uuid\":\"d-uuid\",\"arch\":\"v1\"}}";

            ListenV1ResponseMetadata meta = MAPPER.readValue(json, ListenV1ResponseMetadata.class);

            assertThat(meta.getDiarizeInfo()).isPresent();
            assertThat(meta.getDiarizeInfo().get().getModelUuid()).isEqualTo("d-uuid");
            assertThat(meta.getDiarizeInfo().get().getArch()).isEqualTo("v1");
        }

        @Test
        @DisplayName("pre-recorded words item exposes speaker_confidence alongside speaker")
        void wordsItemSpeakerConfidence() throws Exception {
            String json = "{\"word\":\"hello\",\"start\":0.1,\"end\":0.4,\"confidence\":0.99,"
                    + "\"speaker\":0,\"speaker_confidence\":0.87}";

            ListenV1ResponseResultsChannelsItemAlternativesItemWordsItem word =
                    MAPPER.readValue(json, ListenV1ResponseResultsChannelsItemAlternativesItemWordsItem.class);

            assertThat(word.getSpeaker()).contains(0);
            assertThat(word.getSpeakerConfidence()).isPresent();
            assertThat(word.getSpeakerConfidence().get()).isEqualTo(0.87f);
        }

        @Test
        @DisplayName("words item speaker_confidence is empty when diarization is off")
        void wordsItemSpeakerConfidenceAbsent() throws Exception {
            // speaker_confidence is pre-recorded only -- it is never returned for streaming, so the
            // empty case must stay clean rather than throwing on a streaming-shaped payload.
            String json = "{\"word\":\"hello\",\"start\":0.1,\"end\":0.4,\"confidence\":0.99}";

            ListenV1ResponseResultsChannelsItemAlternativesItemWordsItem word =
                    MAPPER.readValue(json, ListenV1ResponseResultsChannelsItemAlternativesItemWordsItem.class);

            assertThat(word.getSpeakerConfidence()).isEmpty();
            assertThat(word.getSpeaker()).isEmpty();
        }
    }

    /**
     * Coverage for the 2026-09-30 correction that removes the nonexistent nested {@code results}
     * wrappers from Topics and Intents response objects.
     */
    @Nested
    @DisplayName("2026-09-30 Topics and Intents response shapes")
    class TopicsAndIntentsShapes {

        @Test
        @DisplayName("SharedTopics deserializes direct segments from the server payload")
        void topicsDeserializeDirectSegments() throws Exception {
            SharedTopics topics = MAPPER.readValue(
                    "{\"segments\":[{\"text\":\"Spacewalk\",\"topics\":[{\"topic\":\"Spacewalk\",\"confidence_score\":0.9}]}]}",
                    SharedTopics.class);

            assertThat(topics.getSegments()).hasValueSatisfying(segments -> {
                assertThat(segments).singleElement().satisfies(segment -> {
                    assertThat(segment.getText()).contains("Spacewalk");
                    assertThat(segment.getTopics()).hasValueSatisfying(values -> assertThat(values)
                            .singleElement()
                            .satisfies(value -> assertThat(value.getTopic()).contains("Spacewalk")));
                });
            });
        }

        @Test
        @DisplayName("SharedIntents deserializes direct segments from the server payload")
        void intentsDeserializeDirectSegments() throws Exception {
            SharedIntents intents = MAPPER.readValue(
                    "{\"segments\":[{\"text\":\"Book a flight\",\"intents\":[{\"intent\":\"Book travel\",\"confidence_score\":0.9}]}]}",
                    SharedIntents.class);

            assertThat(intents.getSegments()).hasValueSatisfying(segments -> {
                assertThat(segments).singleElement().satisfies(segment -> {
                    assertThat(segment.getText()).contains("Book a flight");
                    assertThat(segment.getIntents()).hasValueSatisfying(values -> assertThat(values)
                            .singleElement()
                            .satisfies(value -> assertThat(value.getIntent()).contains("Book travel")));
                });
            });
        }

    }

    @Nested
    @DisplayName("2026-12-11 Listen V2 versioned model compatibility")
    class ListenV2VersionedModelCompatibility {

        @Test
        @DisplayName("versioned Flux models route through visitUnknown with their wire value")
        void versionedModelsUseUnknownVisitorMethod() {
            ListenV2Model.Visitor<String> visitor = new ListenV2Model.Visitor<>() {
                @Override
                public String visitFluxGeneralEn() {
                    return "flux-general-en";
                }

                @Override
                public String visitFluxGeneralMulti() {
                    return "flux-general-multi";
                }

                @Override
                public String visitUnknown(String unknownType) {
                    return "unknown:" + unknownType;
                }
            };

            assertThat(ListenV2Model.FLUX_GENERAL_EN_V10.visit(visitor)).isEqualTo("unknown:flux-general-en-v1.0");
            assertThat(ListenV2Model.FLUX_GENERAL_EN_V15.visit(visitor)).isEqualTo("unknown:flux-general-en-v1.5");
            assertThat(ListenV2Model.FLUX_GENERAL_MULTI_V10.visit(visitor))
                    .isEqualTo("unknown:flux-general-multi-v1.0");
            assertThat(ListenV2Model.FLUX_GENERAL_MULTI_V15.visit(visitor))
                    .isEqualTo("unknown:flux-general-multi-v1.5");
            assertThat(ListenV2Model.FLUX_GENERAL_EN.visit(visitor)).isEqualTo("flux-general-en");
        }

        @Test
        @DisplayName("versioned Flux models add no Value constants, so exhaustive enum switches keep compiling")
        void versionedModelsKeepValueEnumUnchanged() {
            assertThat(ListenV2Model.Value.values())
                    .containsExactly(
                            ListenV2Model.Value.FLUX_GENERAL_EN,
                            ListenV2Model.Value.FLUX_GENERAL_MULTI,
                            ListenV2Model.Value.UNKNOWN);
            assertThat(ListenV2Model.FLUX_GENERAL_EN_V15.getEnumValue()).isEqualTo(ListenV2Model.Value.UNKNOWN);
            assertThat(ListenV2Model.valueOf("flux-general-en-v1.5")).isSameAs(ListenV2Model.FLUX_GENERAL_EN_V15);
            assertThat(ListenV2Model.valueOf("flux-general-en-v1.5").toString()).isEqualTo("flux-general-en-v1.5");
        }

        @Test
        @DisplayName("Connected modelInfo builder methods stay default for existing stage implementations")
        void connectedModelInfoMethodsRemainDefault() throws Exception {
            assertThat(ListenV2Connected._FinalStage.class
                            .getMethod("modelInfo", List.class)
                            .isDefault())
                    .isTrue();
            assertThat(ListenV2Connected._FinalStage.class
                            .getMethod("addModelInfo", ListenV2ConnectedModelInfoItem.class)
                            .isDefault())
                    .isTrue();
            assertThat(ListenV2Connected._FinalStage.class
                            .getMethod("addAllModelInfo", List.class)
                            .isDefault())
                    .isTrue();
        }

        @Test
        @DisplayName("Connected model_info is a required list, empty when the server omits it")
        void connectedModelInfoIsRequiredList() throws Exception {
            assertThat(ListenV2Connected.class.getMethod("getModelInfo").getReturnType())
                    .isEqualTo(List.class);

            ListenV2Connected parsed = MAPPER.readValue(
                    "{\"type\":\"Connected\",\"request_id\":\"r1\",\"sequence_id\":0}", ListenV2Connected.class);

            assertThat(parsed.getModelInfo()).isEmpty();
        }

        @Test
        @DisplayName("Connected model_info round-trips with a resolved versioned model")
        void connectedModelInfoRoundTrips() throws Exception {
            String json = "{\"type\":\"Connected\",\"request_id\":\"r1\",\"sequence_id\":0,"
                    + "\"model_info\":[{\"uuid\":\"u1\",\"name\":\"flux-general-en-v1.5\"}]}";

            ListenV2Connected parsed = MAPPER.readValue(json, ListenV2Connected.class);

            assertThat(parsed.getModelInfo())
                    .singleElement()
                    .satisfies(item -> assertThat(item.getName()).isEqualTo("flux-general-en-v1.5"));
            assertThat(MAPPER.readValue(MAPPER.writeValueAsString(parsed), ListenV2Connected.class))
                    .isEqualTo(parsed);
        }

        @Test
        @DisplayName("Connected builder add methods store model_info on the concrete builder")
        void connectedModelInfoAddMethodsStoreOnBuilder() {
            ListenV2ConnectedModelInfoItem item = ListenV2ConnectedModelInfoItem.builder()
                    .uuid("u1")
                    .name("flux-general-en-v1.5")
                    .build();

            assertThat(ListenV2Connected.builder()
                            .requestId("r1")
                            .sequenceId(0)
                            .addModelInfo(item)
                            .build()
                            .getModelInfo())
                    .containsExactly(item);

            assertThat(ListenV2Connected.builder()
                            .requestId("r1")
                            .sequenceId(0)
                            .addAllModelInfo(List.of(item))
                            .build()
                            .getModelInfo())
                    .containsExactly(item);
        }

        @Test
        @DisplayName("Connected omits model_info from JSON and toString() when it is empty")
        void connectedEmptyModelInfoIsOmitted() throws Exception {
            ListenV2Connected connected =
                    ListenV2Connected.builder().requestId("r1").sequenceId(0).build();

            assertThat(connected.getModelInfo()).isEmpty();
            assertThat(MAPPER.writeValueAsString(connected)).doesNotContain("model_info");
            assertThat(connected.toString()).doesNotContain("model_info");
        }
    }

    @Nested
    @DisplayName("SpeakV2 ConfigureFailure visitor compatibility")
    class ConfigureFailureVisitorCompatibility {

        @Test
        @DisplayName("control combination invalid uses visitUnknown when an older visitor omits it")
        void controlCombinationInvalidUsesUnknownVisitorMethod() {
            SpeakV2ConfigureFailureCode.Visitor<String> visitor = new SpeakV2ConfigureFailureCode.Visitor<>() {
                @Override
                public String visitSpeedOutOfRange() {
                    return "speed-out-of-range";
                }

                @Override
                public String visitSpeedIncrementInvalid() {
                    return "speed-increment-invalid";
                }

                @Override
                public String visitSpeedNotSupported() {
                    return "speed-not-supported";
                }

                @Override
                public String visitInternalError() {
                    return "internal-error";
                }

                @Override
                public String visitUnknown(String unknownType) {
                    return "unknown:" + unknownType;
                }
            };

            assertThat(SpeakV2ConfigureFailureCode.CONTROL_COMBINATION_INVALID.visit(visitor))
                    .isEqualTo("unknown:CONTROL_COMBINATION_INVALID");
        }
    }

    @Nested
    @DisplayName("ThinkSettingsV1Provider visitor compatibility")
    class ThinkSettingsVisitorCompatibility {

        @Test
        @DisplayName("Deepgram provider uses _visitUnknown when an older visitor omits it")
        void deepgramUsesUnknownVisitorMethod() throws Exception {
            ThinkSettingsV1Provider.Visitor<String> visitor = new ThinkSettingsV1Provider.Visitor<>() {
                @Override
                public String visitOpenAi(com.deepgram.types.OpenAiThinkProvider openAi) {
                    return "open-ai";
                }

                @Override
                public String visitAwsBedrock(com.deepgram.types.AwsBedrockThinkProvider awsBedrock) {
                    return "aws-bedrock";
                }

                @Override
                public String visitAnthropic(com.deepgram.types.Anthropic anthropic) {
                    return "anthropic";
                }

                @Override
                public String visitGoogle(Google google) {
                    return "google";
                }

                @Override
                public String visitGroq(com.deepgram.types.Groq groq) {
                    return "groq";
                }

                @Override
                public String _visitUnknown(Object unknownType) {
                    return "unknown:" + unknownType.getClass().getSimpleName();
                }
            };

            DeepgramThinkProvider deepgram = DeepgramThinkProvider.builder()
                    .model(DeepgramThinkProviderModel.PHONELLM_MINI_ALPHA2FP8)
                    .build();

            assertThat(ThinkSettingsV1Provider.deepgram(deepgram).visit(visitor))
                    .isEqualTo("unknown:DeepgramThinkProvider");
            assertThat(ThinkSettingsV1Provider.Visitor.class
                            .getMethod("visitDeepgram", DeepgramThinkProvider.class)
                            .isDefault())
                    .isTrue();
            assertThat(ThinkSettingsV1Provider.Visitor.class
                            .getMethod("visitNvidia", com.deepgram.types.Nvidia.class)
                            .isDefault())
                    .isTrue();
        }
    }

    @Nested
    @DisplayName("2026-09-30 Listen V2 Warning")
    class ListenV2WarningShape {

        @Test
        @DisplayName("deserializes all server fields")
        void warningDeserializes() throws Exception {
            ListenV2Warning warning = MAPPER.readValue(
                    "{\"type\":\"Warning\",\"request_id\":\"request-123\",\"sequence_id\":1,\"code\":\"FORCE_END_TURN_NO_ACTIVE_TURN\",\"description\":\"No active turn\"}",
                    ListenV2Warning.class);

            assertThat(warning.getType()).isEqualTo("Warning");
            assertThat(warning.getRequestId()).isEqualTo("request-123");
            assertThat(warning.getSequenceId()).isEqualTo(1);
            assertThat(warning.getCode()).isEqualTo("FORCE_END_TURN_NO_ACTIVE_TURN");
            assertThat(warning.getDescription()).isEqualTo("No active turn");
        }
    }

    @Nested
    @DisplayName("2026-12-07 regen")
    class Regen20261207 {

        @Test
        @DisplayName("Settings audio.input.encoding is limited to the four supported values")
        void inputEncodingsNarrowed() {
            List<AgentV1SettingsAudioInputEncoding.Value> known = Arrays.stream(
                            AgentV1SettingsAudioInputEncoding.Value.values())
                    .filter(v -> v != AgentV1SettingsAudioInputEncoding.Value.UNKNOWN)
                    .collect(Collectors.toList());

            assertThat(known)
                    .extracting(Enum::name)
                    .containsExactlyInAnyOrder("ALAW", "LINEAR16", "LINEAR32", "MULAW");
            assertThat(AgentV1SettingsAudioInputEncoding.LINEAR16.toString()).isEqualTo("linear16");
        }

        @Test
        @DisplayName("an encoding the SDK no longer models still deserializes as UNKNOWN and round-trips")
        void removedEncodingIsForwardCompatible() throws Exception {
            AgentV1SettingsAudioInputEncoding flac =
                    MAPPER.readValue("\"flac\"", AgentV1SettingsAudioInputEncoding.class);

            assertThat(flac.getEnumValue()).isEqualTo(AgentV1SettingsAudioInputEncoding.Value.UNKNOWN);
            assertThat(MAPPER.writeValueAsString(flac)).isEqualTo("\"flac\"");
        }

        @Test
        @DisplayName("think models response deserializes a model from every provider without throwing")
        void thinkModelsItemDeserializesEveryProvider() throws Exception {
            // Providers: open_ai, anthropic, groq, google, aws_bedrock, nvidia, deepgram. The union
            // has seven variants, so a Visitor that misses one no longer compiles.
            for (String provider :
                    List.of("open_ai", "anthropic", "groq", "google", "aws_bedrock", "nvidia", "deepgram")) {
                String json = "{\"id\":\"model-" + provider + "\",\"name\":\"Model " + provider
                        + "\",\"provider\":\"" + provider + "\"}";

                AgentThinkModelsV1ResponseModelsItem item =
                        MAPPER.readValue(json, AgentThinkModelsV1ResponseModelsItem.class);

                String roundTripped = MAPPER.writeValueAsString(item);
                assertThat(roundTripped).as(provider).contains("\"id\":\"model-" + provider + "\"");
                assertThat(roundTripped).as(provider).contains("\"name\":\"Model " + provider + "\"");
            }
        }

        @Test
        @DisplayName("think models item resolves each provider to its own variant and keeps one provider key")
        void thinkModelsItemIsDiscriminatedOnProvider() throws Exception {
            for (String provider :
                    List.of("open_ai", "anthropic", "groq", "google", "aws_bedrock", "nvidia", "deepgram")) {
                String json = "{\"id\":\"m\",\"name\":\"n\",\"provider\":\"" + provider + "\"}";

                AgentThinkModelsV1ResponseModelsItem item =
                        MAPPER.readValue(json, AgentThinkModelsV1ResponseModelsItem.class);

                String variant = item.visit(new AgentThinkModelsV1ResponseModelsItem.Visitor<String>() {
                    public String visitOpenAi(AgentThinkModelOpenAi v) { return "open_ai"; }
                    public String visitAnthropic(AgentThinkModelAnthropic v) { return "anthropic"; }
                    public String visitGoogle(AgentThinkModelGoogle v) { return "google"; }
                    public String visitGroq(AgentThinkModelGroq v) { return "groq"; }
                    public String visitAwsBedrock(AgentThinkModelAwsBedrock v) { return "aws_bedrock"; }
                    public String visitNvidia(AgentThinkModelNvidia v) { return "nvidia"; }
                    public String visitDeepgram(AgentThinkModelDeepgram v) { return "deepgram"; }
                    public String _visitUnknown(Object o) { return "unknown"; }
                });

                assertThat(variant).isEqualTo(provider);
                String out = MAPPER.writeValueAsString(item);
                assertThat(out.split("\"provider\"", -1)).as(out).hasSize(2);
            }
        }

        @Test
        @DisplayName("think models response keeps a mixed-provider list in order with typed ids")
        void thinkModelsResponseMixedProviders() throws Exception {
            String json = "{\"models\":["
                    + "{\"id\":\"think-fast\",\"name\":\"Think Fast\",\"provider\":\"deepgram\"},"
                    + "{\"id\":\"claude-3-5-haiku-latest\",\"name\":\"Haiku\",\"provider\":\"anthropic\"},"
                    + "{\"id\":\"gpt-5\",\"name\":\"GPT 5\",\"provider\":\"open_ai\"},"
                    + "{\"id\":\"openai/gpt-oss-20b\",\"name\":\"GPT OSS\",\"provider\":\"groq\"}"
                    + "]}";

            AgentThinkModelsV1Response response = MAPPER.readValue(json, AgentThinkModelsV1Response.class);

            assertThat(response.getModels()).hasSize(4);
            assertThat(response.getModels().get(0).isDeepgram()).isTrue();
            assertThat(response.getModels().get(1).isAnthropic()).isTrue();
            assertThat(response.getModels().get(2).isOpenAi()).isTrue();
            assertThat(response.getModels().get(3).isGroq()).isTrue();

            AgentThinkModelDeepgram dg = response.getModels().get(0).getDeepgram().orElseThrow();
            assertThat(dg.getId()).isEqualTo(AgentThinkModelDeepgramId.THINK_FAST);
            assertThat(dg.getName()).isEqualTo("Think Fast");
            // The spec lists a single Groq id, which the generator emits as a literal.
            AgentThinkModelGroq groq = response.getModels().get(3).getGroq().orElseThrow();
            assertThat(groq.getId()).isEqualTo("openai/gpt-oss-20b");
        }

        @Test
        @DisplayName("think models item keeps an unknown or missing provider payload and does not throw")
        void thinkModelsItemKeepsUnknownProvider() throws Exception {
            for (String json : List.of(
                    "{\"id\":\"x\",\"name\":\"Future\",\"provider\":\"xai\"}",
                    "{\"id\":\"x\",\"name\":\"NoProvider\"}",
                    "{\"id\":\"x\",\"name\":\"NumberProvider\",\"provider\":7}",
                    "{\"id\":\"x\",\"name\":\"NullProvider\",\"provider\":null}")) {
                AgentThinkModelsV1ResponseModelsItem item =
                        MAPPER.readValue(json, AgentThinkModelsV1ResponseModelsItem.class);
                AgentThinkModelsV1ResponseModelsItem again =
                        MAPPER.readValue(json, AgentThinkModelsV1ResponseModelsItem.class);

                assertThat(item._isUnknown()).as(json).isTrue();
                @SuppressWarnings("unchecked")
                Map<String, Object> payload = (Map<String, Object>) item._getUnknown().orElseThrow();
                assertThatThrownBy(() -> payload.put("x", "y")).as(json).isInstanceOf(UnsupportedOperationException.class);
                assertThat(item._getUnknown()).as(json).isPresent();
                assertThat(item).as(json).isEqualTo(again);
                assertThat(item.hashCode()).as(json).isEqualTo(again.hashCode());
                assertThat(MAPPER.writeValueAsString(item).split("\"provider\"", -1).length - 1)
                        .as(json)
                        .isEqualTo(json.contains("provider") ? 1 : 0);
                assertThat(MAPPER.readTree(MAPPER.writeValueAsString(item)))
                        .as(json)
                        .isEqualTo(MAPPER.readTree(json));
            }
        }

        @Test
        @DisplayName("groq model with a non-literal id serializes a single id key")
        void groqModelWritesOneIdKey() throws Exception {
            AgentThinkModelsV1ResponseModelsItem item = MAPPER.readValue(
                    "{\"id\":\"other/model\",\"name\":\"G\",\"provider\":\"groq\"}",
                    AgentThinkModelsV1ResponseModelsItem.class);

            String out = MAPPER.writeValueAsString(item);

            assertThat(out.split("\"id\"", -1).length - 1).as(out).isEqualTo(1);
            assertThat(item.getGroq().orElseThrow().getAdditionalProperties()).doesNotContainKey("id");
            assertThat(item.getGroq().orElseThrow().getId()).isEqualTo("other/model");
        }

        @Test
        @DisplayName("groq model without an id falls back to the spec literal")
        void groqModelDefaultsId() throws Exception {
            AgentThinkModelsV1ResponseModelsItem item = MAPPER.readValue(
                    "{\"name\":\"G\",\"provider\":\"groq\"}", AgentThinkModelsV1ResponseModelsItem.class);

            assertThat(item.getGroq().orElseThrow().getId()).isEqualTo("openai/gpt-oss-20b");
        }

        @Test
        @DisplayName("think models Visitor has exactly the seven provider variants")
        void thinkModelsVisitorArity() {
            long visitMethods = Arrays.stream(AgentThinkModelsV1ResponseModelsItem.Visitor.class.getMethods())
                    .filter(m -> m.getName().startsWith("visit") && !m.getName().equals("_visitUnknown"))
                    .count();

            assertThat(visitMethods).isEqualTo(7);
        }
    }
}
