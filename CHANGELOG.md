# Changelog

## [0.13.1](https://github.com/deepgram/deepgram-java-sdk/compare/v0.13.0...v0.13.1) (2026-12-17)


### Features

* **regen:** add per-word language to Flux STT turn info. **Flux STT (Listen v2):** `ListenV2TurnInfoWordsItem` adds `getLanguage()`, an `Optional<String>` with the language code attributed to each word. It is only present when `flux-general-multi-v1.5` serves the stream, and is empty for other models. Language hints in `ListenV2Configure` and `ListenV2ConfigureSuccess` are documented as valid on `flux-general-multi` and its versioned names. The new `_FinalStage` `language(...)` builder methods are default no-ops, so existing stage implementations stay source and binary compatible. ([#154](https://github.com/deepgram/deepgram-java-sdk/issues/154)) ([d47fbb5](https://github.com/deepgram/deepgram-java-sdk/commit/d47fbb53724b2cebdc5b1616e9948ea0b0d29192))
* **regen:** add versioned Flux STT model constants and Connected model_info. **Versioned Flux STT models:** `ListenV2Model` adds `FLUX_GENERAL_EN_V10` (`flux-general-en-v1.0`), `FLUX_GENERAL_EN_V15` (`flux-general-en-v1.5`), `FLUX_GENERAL_MULTI_V10` (`flux-general-multi-v1.0`) and `FLUX_GENERAL_MULTI_V15` (`flux-general-multi-v1.5`), so a stream can pin an exact model version. Bare names such as `FLUX_GENERAL_EN` still select the current default version. The versioned constants report `getEnumValue() == UNKNOWN` by design, so existing exhaustive `switch` statements and `Visitor` implementations keep compiling and running; compare `toString()` against the model name to match a specific version. **`Connected` message:** `ListenV2Connected.getModelInfo()` returns a `List<ListenV2ConnectedModelInfoItem>` (`uuid`, `name`) reporting the exact versioned model that served the stream, including when you request a bare name. The list is empty when the server sends no model info, and the new `_FinalStage` builder methods are default no-ops. ([#152](https://github.com/deepgram/deepgram-java-sdk/issues/152)) ([af243fd](https://github.com/deepgram/deepgram-java-sdk/commit/af243fd2f3eb6fdd290b5673e261d2d5aa1fe771))

## [0.13.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.12.0...v0.13.0) (2026-12-10)


### ⚠ BREAKING CHANGES

* **regen:** `AgentV1SettingsAudioInputEncoding` drops `FLAC`, `OPUS`, `OGG_OPUS`, `AMR_NB`, `AMR_WB`, `SPEEX` and `G729` and their `Visitor` methods; the Voice Agent API already rejects them, so use `LINEAR16`, `LINEAR32`, `ALAW` or `MULAW`. The think-models list item `AgentThinkModelsV1ResponseModelsItem` is now discriminated on `provider`: `...ItemZero`/`One`/`Two`/`Three`/`Id` are replaced by `AgentThinkModelOpenAi`/`Anthropic`/`Google`/`Groq`/`AwsBedrock` (plus new `Nvidia` and `Deepgram`), `...ItemZeroId`/`OneId`/`TwoId` by `AgentThinkModelOpenAiId`/`AnthropicId`/`GoogleId`; `of(...)` becomes `openAi(...)`, `anthropic(...)` and so on, `get()` becomes `getOpenAi()` and friends or `visit(...)`, and the provider types drop `getProvider()` (use `isOpenAi()` and friends or the Visitor). `AgentThinkModelsV1ResponseModelsItem.Visitor` now has seven `visit<Provider>` methods plus `_visitUnknown`. `DeepgramModel.Visitor` gains 105 abstract methods for the new Flux voices, so implementations must add them, and a Visitor compiled against 0.12.0 throws `AbstractMethodError` on a new voice. See docs/Migrating-v0.12-to-v0.13.md.

### Features

* **regen:** narrow agent input encodings, add Flux voices and Think model variants. Voice Agent `Settings` input encodings are now `LINEAR16`, `LINEAR32`, `ALAW` and `MULAW`; a value the SDK no longer models still deserializes as `UNKNOWN` and round-trips. `DeepgramModel` adds 105 Flux voices and removes none (`flux-renee-en` is no longer deprecated). The think-models list now deserializes every model to its own provider type (`AgentThinkModelOpenAi`, `Anthropic`, `Google`, `Groq`, `AwsBedrock`, plus new `Nvidia` and `Deepgram`), and a provider the SDK does not model yet is kept as raw JSON and round-trips instead of failing. A Groq think model now serializes a single `id` key. See docs/Migrating-v0.12-to-v0.13.md. ([#151](https://github.com/deepgram/deepgram-java-sdk/issues/151)) ([c362e2e](https://github.com/deepgram/deepgram-java-sdk/commit/c362e2ed15b63f1875ec894b1c96d81d094667d9))


### Bug Fixes

* **examples:** the Speak V1 and V2 WebSocket examples now write playable `.wav` files. The streaming TTS API sends headerless Linear16 PCM, so the old output had no RIFF/WAVE header and WAV decoders rejected it. The examples now stream PCM to disk and write the header on close, using the byte count and the sample rate requested on the WebSocket (24 kHz for Speak V1, 16 kHz for Speak V2). ([#146](https://github.com/deepgram/deepgram-java-sdk/issues/146)) ([011cc25](https://github.com/deepgram/deepgram-java-sdk/commit/011cc257ccb8767810e3b3846755ba4d7c976ead))
* **examples:** pace SageMaker WAV streams using the format chunk. The SageMaker live streaming example read the sample rate and block alignment at fixed offsets, so a WAV with a metadata chunk such as `JUNK` before `fmt ` paced sends wrongly (15 µs instead of 256,000 µs per 8 KiB), or stalled after the first send when a zero-filled chunk made the delay `Long.MAX_VALUE`. It now walks the RIFF chunks in order, including the padding byte after odd-sized chunks, and reads the pacing fields from the format chunk. The example still sends the original WAV bytes. ([#147](https://github.com/deepgram/deepgram-java-sdk/issues/147)) ([e5abb67](https://github.com/deepgram/deepgram-java-sdk/commit/e5abb67622e98692f801315c85d10c5f21aa03df))

## [0.12.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.11.5...v0.12.0) (2026-12-03)


### ⚠ BREAKING CHANGES

* **regen:** `com.deepgram.types.CreateKeyV1Request` was removed and replaced by the typed `com.deepgram.resources.manage.v1.projects.keys.requests.CreateKeyV1Request`. Update the import and replace `CreateKeyV1Request.of(Map)` with `CreateKeyV1Request.builder().comment(...).addScopes(...).build()`. `scopes` is required by the API. See docs/Migrating-v0.11-to-v0.12.md.

### Features

* **regen:** typed create-key request and Nvidia Think provider ([#148](https://github.com/deepgram/deepgram-java-sdk/issues/148)) ([ac7162d](https://github.com/deepgram/deepgram-java-sdk/commit/ac7162dba9ea5efe601533b08187e974c51ee1d8))

## [0.11.5](https://github.com/deepgram/deepgram-java-sdk/compare/v0.11.4...v0.11.5) (2026-11-12)


### Features

* **Listen / Speak:** add `redact_usage` to Listen V1 REST and WebSocket requests and Listen V2 connection and Configure messages, and add `normalize_volume` to Speak V2 REST and WebSocket requests. This release also expands the Deepgram model catalog and adds the canonical Think-provider PhoneLLM constant, `PHONELLM_MINI_ALPHA2FP8`; the prior `PHONELLM_MINI_ALPHA_2_FP8` name remains available for compatibility. ([#143](https://github.com/deepgram/deepgram-java-sdk/issues/143)) ([71aa65a](https://github.com/deepgram/deepgram-java-sdk/commit/71aa65a9ffa27215d2eba0518d0ab7ec80d28797))

## [0.11.4](https://github.com/deepgram/deepgram-java-sdk/compare/v0.11.3...v0.11.4) (2026-11-04)


### Features

* **Voice Agent:** Use Deepgram-hosted language models in the Think stage with `ThinkSettingsV1Provider.deepgram(DeepgramThinkProvider.builder()...)`. Select `think-fast` (requires Model Improvement Program participation) or `phonellm-mini-alpha-2-fp8` (for sessions using `mipOptOut(true)`). The provider supports `temperature(...)`, `reasoningMode(...)`, and `voicePromptOptOut(...)`; use `reasoningMode(DeepgramThinkProviderReasoningMode.NONE)` or omit it with phonellm to prevent reasoning text from being spoken. Early Access. ([#137](https://github.com/deepgram/deepgram-java-sdk/issues/137)) ([f03fe53](https://github.com/deepgram/deepgram-java-sdk/commit/f03fe5385d7bfe0c64b840babaa1db744763b33c)) ([#141](https://github.com/deepgram/deepgram-java-sdk/issues/141)) ([45ed904](https://github.com/deepgram/deepgram-java-sdk/commit/45ed9044f513e6efa03088a4c8fad8faa97f46b8))

## [0.11.3](https://github.com/deepgram/deepgram-java-sdk/compare/v0.11.2...v0.11.3) (2026-10-27)


### Features

* **Voice Agent Think Live:** Configure `agent.think_live` with the Deepgram v1 provider; update it during a session with `sendUpdateThinkLive(...)`; and receive `onThinkLiveUpdated(...)` / `onFrustrationDetected(...)` events. Use `sendInjectDynamicAgentMessage(...)` to request a Think Live-generated filler line. `ConversationText` now reports `conversational_behavior` (`default`, `backchannel`, `presence_check`, or `filler`); the service always sends it, while the Java getter remains Optional for compatibility with self-hosted and mocked payloads. ([#134](https://github.com/deepgram/deepgram-java-sdk/issues/134)) ([a2ec8a4](https://github.com/deepgram/deepgram-java-sdk/commit/a2ec8a43b06b2184356e3986f2cd67f743df60c8))
* **Flux TTS:** Flux models now support 41 languages and 230 voices. Continue to pass the model as `flux-{voice}-{language}`; text normalization is available for English, German, Dutch, French, Hindi, Italian, Japanese, Portuguese, Russian, and Spanish. ([#134](https://github.com/deepgram/deepgram-java-sdk/issues/134)) ([a2ec8a4](https://github.com/deepgram/deepgram-java-sdk/commit/a2ec8a43b06b2184356e3986f2cd67f743df60c8))


### Bug Fixes

* **Agent:** Document `ConversationText.conversational_behavior` as always sent, while retaining the Optional Java getter and builder APIs for self-hosted and mocked payload compatibility. ([#136](https://github.com/deepgram/deepgram-java-sdk/issues/136)) ([359681d](https://github.com/deepgram/deepgram-java-sdk/commit/359681ddeadb4120e0c2d18a27125d432a81b44f))

## [0.11.2](https://github.com/deepgram/deepgram-java-sdk/compare/v0.11.1...v0.11.2) (2026-10-23)


### Features

* **Listen V1 (Nova-3 multilingual):** Add `languageHint(...)` for prerecorded and streaming requests with `language("multi")`; typed results expose detected `getLanguages()` and normalized `getLanguagesHinted()` values. Live reconfiguration now emits `onConfigureSuccess(...)` or `onConfigureFailure(...)`; generic `onError(...)` receives `ListenV1ConfigureFailureException` when no typed failure handler is registered. ([#131](https://github.com/deepgram/deepgram-java-sdk/issues/131)) ([148a29a](https://github.com/deepgram/deepgram-java-sdk/commit/148a29a0684881b6a231ae7a3c5cb89ed0271a2f))

## [0.11.1](https://github.com/deepgram/deepgram-java-sdk/compare/v0.11.0...v0.11.1) (2026-10-08)


### Features

* **Listen V1:** Reconfigure an active Nova-3 stream without reconnecting with `sendConfigure(ListenV1Configure)`, including keyterms and formatting features such as numerals. Receive typed server errors with `onErrorMessage(...)`; when only the generic `onError(...)` handler is registered, the SDK delivers a `ListenV1ErrorException` carrying the `ListenV1Error`. ([#125](https://github.com/deepgram/deepgram-java-sdk/issues/125)) ([ccbe0fd](https://github.com/deepgram/deepgram-java-sdk/commit/ccbe0fda21c42544cc1f1f2af296dd4403a23d2f))
* **Voice Agent:** Exchange custom Think-provider payloads with `sendCustomToThinkProvider(...)` and `onCustomFromThinkProvider(...)`. Payload contents preserve nested objects, arrays, primitive values, and nulls. ([#125](https://github.com/deepgram/deepgram-java-sdk/issues/125)) ([ccbe0fd](https://github.com/deepgram/deepgram-java-sdk/commit/ccbe0fda21c42544cc1f1f2af296dd4403a23d2f))

## [0.11.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.10.2...v0.11.0) (2026-10-01)


### ⚠ BREAKING CHANGES

* **Topics and Intents:** `SharedTopics` and `SharedIntents` now expose `getSegments()` directly. The obsolete nested `results` wrappers and segment item types are removed. See the [v0.10 to v0.11 migration guide](docs/Migrating-v0.10-to-v0.11.md).
* **Speak v2:** `SpeakV2ConfigureFailureCode.Visitor<T>` now requires `visitControlCombinationInvalid()`.

### Features

* **Speak v2 (Flux TTS):** Add inline pause markers for batch requests and IPA pronunciation overrides for batch and WebSocket requests. Invalid pause-plus-pronunciation and non-default-speed-plus-pronunciation combinations report `CONTROL_COMBINATION_INVALID`; pause markers on WebSocket requests produce `DATA-0002`. See [Speed, Pause, Pronunciation](https://developers.deepgram.com/docs/tts-voice-controls). ([#120](https://github.com/deepgram/deepgram-java-sdk/issues/120)) ([01f75a4](https://github.com/deepgram/deepgram-java-sdk/commit/01f75a42e850a57ead4738784c522989db846969))

### Changed

* **HTTP retries:** The configured HTTP timeout now applies to each retry attempt, so retried requests can exceed the configured timeout. If a later retry fails at the transport layer, the SDK returns the earlier retryable HTTP response with its status, headers, and body.
* **Client lifecycle:** Closing an SDK-owned root client now disconnects tracked WebSocket clients before releasing OkHttp resources.

## [0.10.2](https://github.com/deepgram/deepgram-java-sdk/compare/v0.10.1...v0.10.2) (2026-09-24)


### Features

* **Client lifecycle:** `DeepgramClient` and `AsyncDeepgramClient` now implement `AutoCloseable` for try-with-resources. Closing a root client releases SDK-owned OkHttp dispatcher and connection-pool resources, while caller-provided `OkHttpClient` instances remain caller-owned; close associated WebSocket clients before the root client. ([#114](https://github.com/deepgram/deepgram-java-sdk/issues/114)) ([ff9fdd4](https://github.com/deepgram/deepgram-java-sdk/commit/ff9fdd4dda1932fa9efe564e9aed79d0f90a1601))
* **Listen v2 (Flux):** configure numerals during an active session with `wsClient.sendConfigure(ListenV2Configure.builder().numerals(true).build())`; the setting applies to turns transcribed after the update. ([#114](https://github.com/deepgram/deepgram-java-sdk/issues/114)) ([ff9fdd4](https://github.com/deepgram/deepgram-java-sdk/commit/ff9fdd4dda1932fa9efe564e9aed79d0f90a1601))

## [0.10.1](https://github.com/deepgram/deepgram-java-sdk/compare/v0.10.0...v0.10.1) (2026-09-18)


### Features

* **Agent:** add `V1WebSocketClient#onFunctionCallCancelled(...)` for cancelled function-call events. Function settings also support `deferUntilEot(true)` to defer irreversible actions until the user's turn is confirmed. ([#110](https://github.com/deepgram/deepgram-java-sdk/issues/110)) ([be27248](https://github.com/deepgram/deepgram-java-sdk/commit/be27248ae2a7f14e3532ff0c5382dd96e69bd3c1))

### Bug Fixes

* **WebSockets:** complete peer-initiated close handshakes, set the ready state to `CLOSED`, and invoke `onDisconnected(...)` when the server closes a connection.
* **Listen v2:** suppress automatic reconnect only after the active connection successfully sends `CloseStream` and receives a no-status (`1005`) close; server-initiated closes continue to follow the configured reconnect policy.

## [0.10.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.9.0...v0.10.0) (2026-09-11)

Agent force-end-turn support, Flux TTS expressivity controls, and a wider Flux TTS speed range. This pre-1.0 minor release also removes stale TTS symbols.

### ⚠ BREAKING CHANGES

* **Speak v2 (Flux TTS):** the `SpeakV2Speed` type and its named speed constants are removed. `V2ConnectOptions#speed` remains a numeric `Double`; configure speed directly, for example `.speed(1.05)`.
* **Speak v1 (Aura TTS):** remove `SpeakV1Model.AURA2PERSEO_IT`, `AudioGenerateRequestModel.AURA2PERSEO_IT`, their `Value` enum entries, and the associated `Visitor.visitAura2PerseoIt()` methods. The `aura-2-perseo-it` model was never served by the API and is no longer in the specification. Use a supported Speak v1 model instead. See the [v0.9 to v0.10 migration guide](docs/Migrating-v0.9-to-v0.10.md).

### Features

* **Agent:** add `AgentV1ForceEndTurn` and `V1WebSocketClient#sendForceEndTurn(...)` to end the current turn on demand. Agent Deepgram speak providers using Flux (`version: "v2"`) also accept `expressivity`, a whole-number calm-to-animated setting from `-2` to `2`; `0` is the default. ([#100](https://github.com/deepgram/deepgram-java-sdk/issues/100)) ([cbadf05](https://github.com/deepgram/deepgram-java-sdk/commit/cbadf05c09e012cd7fd7c1c98d8cdb877dc819b0))
* **Speak v2 (Flux TTS):** batch requests and WebSocket connections accept `expressivity` from `-2` to `2`. `speed` now accepts values from `0.5` to `1.5` in `0.05` increments, instead of `0.85` to `1.15`. ([#100](https://github.com/deepgram/deepgram-java-sdk/issues/100)) ([cbadf05](https://github.com/deepgram/deepgram-java-sdk/commit/cbadf05c09e012cd7fd7c1c98d8cdb877dc819b0))

## [0.9.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.8.0...v0.9.0) (2026-08-25)


### ⚠ BREAKING CHANGES

* **regen:** the provider and agent-history types lost their role prefixes — `AnthropicThinkProviderModel` → `AnthropicModel`, `CartesiaSpeakProviderModelId` → `CartesiaModelId`, `CartesiaSpeakProviderVoice` → `CartesiaVoice`, `DeepgramSpeakProviderModel` → `DeepgramModel`, `GoogleThinkProviderModel` → `GoogleModel`, `GoogleThinkProviderVersion` → `GoogleVersion`, `GroqThinkProviderReasoningMode` → `GroqReasoningMode`, `AgentV1HistoryContentRole` → `ConversationHistoryMessageRole`, `AgentV1HistoryFunctionCallsFunctionCallsItem` → `FunctionCallHistoryMessageFunctionCallsItem`. The duplicate `AgentV1SettingsAgentContextContextMessagesItemContentRole` and `...FunctionCallsFunctionCallsItem` are removed in favour of the canonical types. Getter return types and builder parameters on `Anthropic`, `Cartesia`, `Deepgram`, `Google`, `Groq`, `ConversationHistoryMessage` and `FunctionCallHistoryMessage` change accordingly. All wire values are unchanged, so no request payloads change. See docs/Migrating-v0.8-to-v0.9.md.

### Features

* **regen:** listen v2 force-end-turn + diarize metadata; rename provider/agent-history types ([#96](https://github.com/deepgram/deepgram-java-sdk/issues/96)) ([0ccbfd3](https://github.com/deepgram/deepgram-java-sdk/commit/0ccbfd38f21d1cc7ffa530d33dbfc08c7e29596f))

## [0.8.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.7.1...v0.8.0) (2026-08-12)


### ⚠ BREAKING CHANGES

* **regen:** `AgentV1UpdateListenListen.provider` is now `AgentV1UpdateListenListenProvider` (V1/V2 union); `Google.version` is now `Optional<GoogleThinkProviderVersion>`; `SpeakV2SpeechMetadataControlsApplied` has a new required `breaksApplied` field. See docs/Migrating-v0.7-to-v0.8.md.

### Features

* **Speak v2 (Flux TTS streaming):** barge-in and reconfigure via `sendInterrupt()` / `sendConfigure()`, with `onSpeechInterrupted` / `onConfigureSuccess` / `onConfigureFailure` callbacks; new `speed` and `expressivity` connect parameters; new Deepgram Flux TTS voices. ([#92](https://github.com/deepgram/deepgram-java-sdk/issues/92)) ([ec519da](https://github.com/deepgram/deepgram-java-sdk/commit/ec519daabb5c84ac1a75f5dc7cf0b997233ce508))
* **Listen v2:** `redact` connect parameter (`ListenV2Redact`: `numbers`, `aggressive_numbers`). ([#92](https://github.com/deepgram/deepgram-java-sdk/issues/92)) ([ec519da](https://github.com/deepgram/deepgram-java-sdk/commit/ec519daabb5c84ac1a75f5dc7cf0b997233ce508))
* **Core HTTP (generator 4.10.1 → 4.16.0):** automatic response decompression by default (`ResponseDecompressionInterceptor`; gzip/deflate transparently decoded), and new optional retry tuning on `ClientOptions.Builder` (`initialRetryDelayMillis`, `maxRetryDelayMillis`, `retryJitterFactor`, all defaulted). ([#92](https://github.com/deepgram/deepgram-java-sdk/issues/92)) ([ec519da](https://github.com/deepgram/deepgram-java-sdk/commit/ec519daabb5c84ac1a75f5dc7cf0b997233ce508))


### Compatibility

* A provider payload that omits the optional `version` discriminator (what 0.7.x emits) now deserializes as V2 (`defaultImpl = V2Value`) instead of dropping to `{"provider":null}`, so existing agent configurations keep working.

## [0.7.1](https://github.com/deepgram/deepgram-java-sdk/compare/v0.7.0...v0.7.1) (2026-07-24)


### Bug Fixes

* emit additionalProperties as query params on streaming connect ([#86](https://github.com/deepgram/deepgram-java-sdk/issues/86)) ([28229fc](https://github.com/deepgram/deepgram-java-sdk/commit/28229fcd420e2f0d9442ba3d4cde58c13d8a22e3))
* emit repeated query params for all multi-value streaming options ([#82](https://github.com/deepgram/deepgram-java-sdk/issues/82)) ([746be15](https://github.com/deepgram/deepgram-java-sdk/commit/746be15b8ef2a6d3b70ccb809d9b8a02f01cd6f7)), closes [#77](https://github.com/deepgram/deepgram-java-sdk/issues/77)
* emit repeated tag query params for multi-value speak v2 streaming ([#85](https://github.com/deepgram/deepgram-java-sdk/issues/85)) ([e748619](https://github.com/deepgram/deepgram-java-sdk/commit/e748619e57d80a3e0114f75f46b90f9deefa5552))

## [0.7.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.6.1...v0.7.0) (2026-07-22)


### ⚠ BREAKING CHANGES

* **regen:** flux stt numerals + aura-2 voices; remove AgentV1LatencyReport.stt_latency ([#78](https://github.com/deepgram/deepgram-java-sdk/issues/78))

### Features

* **regen:** flux stt numerals + aura-2 voices; remove AgentV1LatencyReport.stt_latency ([#78](https://github.com/deepgram/deepgram-java-sdk/issues/78)) ([5cafdac](https://github.com/deepgram/deepgram-java-sdk/commit/5cafdacc3323cc199167c77941d15a1cfaf270ba))

## [0.6.1](https://github.com/deepgram/deepgram-java-sdk/compare/v0.6.0...v0.6.1) (2026-07-14)


### Features

* **Streaming text-to-speech (Flux) via `speak.v2`** — new WebSocket TTS: `client.speak().v2().v2WebSocket()` streams `Speak`/`Flush`/`Close` and returns audio frames plus control messages. Also adds **agent `UpdateListen`/`ListenUpdated`** (swap the listen provider mid-session) and **Flux end-of-turn tuning** (`eotThreshold`, `eagerEotThreshold`, `eotTimeoutMs`). ([#73](https://github.com/deepgram/deepgram-java-sdk/issues/73)) ([a2b15aa](https://github.com/deepgram/deepgram-java-sdk/commit/a2b15aaa1c8e439c4a795fd77f82eaaaa97a0428))
* **Flux text-to-speech batch (REST)** endpoint and agent latency report. ([#75](https://github.com/deepgram/deepgram-java-sdk/issues/75)) ([5bfaf73](https://github.com/deepgram/deepgram-java-sdk/commit/5bfaf739108c5e71350cda601839e2beec4c1579))

## [0.6.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.5.0...v0.6.0) (2026-06-26)


### ⚠ BREAKING CHANGES

* (regen) breaking flux timestamps req-double + close-stream/hints; diarize_model, profanity ([#66](https://github.com/deepgram/deepgram-java-sdk/issues/66))

### Features

* (regen) breaking flux timestamps req-double + close-stream/hints; diarize_model, profanity ([#66](https://github.com/deepgram/deepgram-java-sdk/issues/66)) ([a1b9e9a](https://github.com/deepgram/deepgram-java-sdk/commit/a1b9e9a49995248cc5b18770f5ca2a3adf382209))

## [0.5.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.4.0...v0.5.0) (2026-05-18)


### ⚠ BREAKING CHANGES

* **`Environment` constructor signature changed (3-arg → 4-arg)** ([#57](https://github.com/deepgram/deepgram-java-sdk/issues/57), [#59](https://github.com/deepgram/deepgram-java-sdk/issues/59)). A new `agentRest` slot was added with a `getAgentRestURL()` getter and `Environment.Builder#agentRest(...)` method. `Environment.AGENT` was dropped in favor of the dedicated `agentRest` REST host. Callers building a custom `Environment` via `Environment.custom()...` must add the new `agentRest(...)` builder call.
* **Listen-provider wrapper types deleted** ([#57](https://github.com/deepgram/deepgram-java-sdk/issues/57)). `AgentV1SettingsAgentContextListenProvider{V1, V2, V2LanguageHint}` and `AgentV1SettingsAgentListenProvider{V1, V2}` were removed in favor of the canonical top-level types `DeepgramListenProviderV1`, `DeepgramListenProviderV2`, and `DeepgramListenProviderV2LanguageHint`. The sealed-type wrappers `AgentV1SettingsAgentContextListenProvider` and `AgentV1SettingsAgentListenProvider` remain.

### Features

* **Diarization v2 batch GA** ([#57](https://github.com/deepgram/deepgram-java-sdk/issues/57)) ([fccb3e3](https://github.com/deepgram/deepgram-java-sdk/commit/fccb3e314bdab92b97af790d69e32c18697fb8ba)). New listen/media request types `ListenV1RequestUrl`, `MediaTranscribeRequestOctetStream`, and `MediaTranscribeRequestDiarizeModel`. `AsyncRawMediaClient` and `RawMediaClient` updated to surface the new diarize-model and octet-stream request paths.

### Bug Fixes

* **Route `agent.v1.settings.think.models.list()` to `env.agentRest`** ([#59](https://github.com/deepgram/deepgram-java-sdk/issues/59)) ([f6fd3af](https://github.com/deepgram/deepgram-java-sdk/commit/f6fd3af8d9ac6bbbbbcf5f12813b3045fcb8fbdb)). `RawModelsClient` and `AsyncRawModelsClient` now resolve their base URL via `environment().getAgentRestURL()` instead of `getAgentURL()`. The endpoint was previously broken for any caller; this is a corrective fix paired with the `Environment` breaking change above.

## [0.4.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.3.0...v0.4.0) (2026-05-06)


### ⚠ BREAKING CHANGES

* sdk regeneration 2026-05-05 ([#49](https://github.com/deepgram/deepgram-java-sdk/issues/49))
* sdk regeneration 2026-04-29 ([#47](https://github.com/deepgram/deepgram-java-sdk/issues/47))

### Features

* sdk regeneration 2026-04-29 ([#47](https://github.com/deepgram/deepgram-java-sdk/issues/47)) ([0519ad3](https://github.com/deepgram/deepgram-java-sdk/commit/0519ad3eb148d696bb33a251cba27ce23df47fcd))
* sdk regeneration 2026-05-05 ([#49](https://github.com/deepgram/deepgram-java-sdk/issues/49)) ([f44678a](https://github.com/deepgram/deepgram-java-sdk/commit/f44678a8ad81e013a1f0aae8cb82d4edceeab658))


### Bug Fixes

* **reconnect:** listener bug fixes + transport factory policy hook ([#45](https://github.com/deepgram/deepgram-java-sdk/issues/45)) ([eac8ad2](https://github.com/deepgram/deepgram-java-sdk/commit/eac8ad27c93bd74e317efa229e6e4b105da8f335))

## [0.3.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.2.1...v0.3.0) (2026-04-27)


### ⚠ BREAKING CHANGES

* sdk regeneration 2026-04-27 ([#42](https://github.com/deepgram/deepgram-java-sdk/issues/42))

### Features

* sdk regeneration 2026-04-27 ([#42](https://github.com/deepgram/deepgram-java-sdk/issues/42)) ([f1bac65](https://github.com/deepgram/deepgram-java-sdk/commit/f1bac65f09ef0217c6bdc29ddc99dcf7e76dc22f))


### Bug Fixes

* align README and examples with v0.2.1 and validate them in CI ([#34](https://github.com/deepgram/deepgram-java-sdk/issues/34)) ([df02cdc](https://github.com/deepgram/deepgram-java-sdk/commit/df02cdc5968977e708c0449ad11bc52d84c3737c))

## [0.2.1](https://github.com/deepgram/deepgram-java-sdk/compare/v0.2.0...v0.2.1) (2026-04-07)


### Features

* add pluggable transport interface for SageMaker and custom transports ([#29](https://github.com/deepgram/deepgram-java-sdk/issues/29)) ([acecad6](https://github.com/deepgram/deepgram-java-sdk/commit/acecad639f4477c3b14d62e72472a39736662f04))


### Bug Fixes

* add `ClientOptions.java` to `.fernignore` to preserve release-please markers ([#25](https://github.com/deepgram/deepgram-java-sdk/issues/25)) ([69859cf](https://github.com/deepgram/deepgram-java-sdk/commit/69859cf39a8ef9ce7e1e76ff30f8a58111968dec))

## [0.2.0](https://github.com/deepgram/deepgram-java-sdk/compare/v0.1.0...v0.2.0) (2026-03-30)


### ⚠ BREAKING CHANGES

* fern regeneration with exception rename and forward-compatible enums ([#20](https://github.com/deepgram/deepgram-java-sdk/issues/20))
* fern regeneration with com.deepgram package prefix ([#17](https://github.com/deepgram/deepgram-java-sdk/issues/17))

### Features

* fern regeneration with com.deepgram package prefix ([#17](https://github.com/deepgram/deepgram-java-sdk/issues/17)) ([a665131](https://github.com/deepgram/deepgram-java-sdk/commit/a66513101681105d4b87fe7c5a405b874c1d3fdd))
* fern regeneration with exception rename and forward-compatible enums ([#20](https://github.com/deepgram/deepgram-java-sdk/issues/20)) ([8d65065](https://github.com/deepgram/deepgram-java-sdk/commit/8d65065243aab845f9de02e66428613b70bea2d8))


### Bug Fixes

* add release-please version annotations and fix ClientOptions SDK name ([#21](https://github.com/deepgram/deepgram-java-sdk/issues/21)) ([0f56e52](https://github.com/deepgram/deepgram-java-sdk/commit/0f56e52300b2c79f68c9ac045f1f04eb104cbe19))
* switch pom.xml to generic updater for release-please compatibility ([#22](https://github.com/deepgram/deepgram-java-sdk/issues/22)) ([8bff3b9](https://github.com/deepgram/deepgram-java-sdk/commit/8bff3b917c8f8fbcc74d4f2b9b588a2c73ac9e89))

## 0.1.0 (2026-03-27)


### ⚠ BREAKING CHANGES

* initial SDK with full API coverage ([60fe23a](https://github.com/deepgram/deepgram-java-sdk/commit/60fe23ae4b23bb937cb2de878280a3c310bc8098))

### Features

* configure release-please and Maven Central publishing ([f0320c1](https://github.com/deepgram/deepgram-java-sdk/commit/f0320c1cbe9c79fbd52220db1c3850c3ac03eb44))
* enable bump-minor-pre-major for 0.x versioning ([d54dcdd](https://github.com/deepgram/deepgram-java-sdk/commit/d54dcdd18c9395eb4a40007c0b5db885424764a4))

### Bug Fixes

* **changelog:** Removing changelog ([#15](https://github.com/deepgram/deepgram-java-sdk/issues/15)) ([8caef5a](https://github.com/deepgram/deepgram-java-sdk/commit/8caef5ad71d0976246246a14ae693cd62038e27c))
