---
name: deepgram-java-conversational-stt
description: Use when writing or reviewing Java code in this repo that calls Deepgram Conversational STT v2 / Flux over `/v2/listen`. Covers `client.listen().v2().v2WebSocket()`, `V2ConnectOptions`, `onTurnInfo`, and turn-aware close handling. Use `deepgram-java-speech-to-text` for standard v1 transcription and `deepgram-java-voice-agent` for fully interactive assistants. Triggers include "flux", "conversational stt", "listen v2", "turn detection", "end of turn", and "eot".
---

# Using Deepgram Conversational STT / Flux (Java SDK)

Turn-aware streaming transcription over `/v2/listen` for conversational audio.

## When to use this product

- You want explicit turn events, not just regular interim/final transcript chunks.
- You are building conversational UX where end-of-turn timing matters.

**Use a different skill when:**
- You need general-purpose STT over REST or classic streaming → `deepgram-java-speech-to-text`.
- You need a hosted interactive assistant → `deepgram-java-voice-agent`.

## Authentication

```java
import com.deepgram.DeepgramClient;

DeepgramClient client = DeepgramClient.builder()
        .apiKey(System.getenv("DEEPGRAM_API_KEY"))
        .build();
```

## Quick start

```java
import com.deepgram.resources.listen.v2.types.ListenV2CloseStream;
import com.deepgram.resources.listen.v2.websocket.V2ConnectOptions;
import com.deepgram.resources.listen.v2.websocket.V2WebSocketClient;
import com.deepgram.types.ListenV2Model;
import java.util.concurrent.TimeUnit;

V2WebSocketClient wsClient = client.listen().v2().v2WebSocket();

wsClient.onConnected(connected ->
        System.out.println("request_id=" + connected.getRequestId()
                + " model_info=" + connected.getModelInfo()));

wsClient.onTurnInfo(turnInfo -> {
    System.out.printf("[%s] turn=%d transcript=\"%s\"%n",
            turnInfo.getEvent(),
            turnInfo.getTurnIndex(),
            turnInfo.getTranscript());
});

wsClient.connect(V2ConnectOptions.builder()
        .model(ListenV2Model.FLUX_GENERAL_EN)
        .build())
        .get(10, TimeUnit.SECONDS);

// wsClient.sendMedia(okio.ByteString.of(audioChunk));

wsClient.sendCloseStream(ListenV2CloseStream.builder().build());
```

## Key parameters / API surface

- Entry point: `client.listen().v2().v2WebSocket()`
- Required connect field: `model(ListenV2Model)`
- Verified connect options in source: `encoding`, `sampleRate`, `eagerEotThreshold`, `eotThreshold`, `eotTimeoutMs`, `keyterm`, `languageHint`, `mipOptOut`, `numerals`, `profanityFilter`, `redact`, `redactUsage`, `tag`
- Send methods: `sendMedia(...)`, `sendCloseStream(...)`, `sendForceEndTurn(...)`, `sendConfigure(...)`
- Event handlers: `onConnected(Consumer<ListenV2Connected>)`, `onTurnInfo(...)`, `onConfigureSuccess(...)`, `onConfigureFailure(...)`, `onWarning(...)`, `onErrorMessage(...)`, plus generic connection/error hooks
- Models: `ListenV2Model.FLUX_GENERAL_EN` and `FLUX_GENERAL_MULTI` are bare names that Deepgram resolves to a specific version (not necessarily the newest). `FLUX_GENERAL_EN_V10`, `FLUX_GENERAL_EN_V15`, `FLUX_GENERAL_MULTI_V10` and `FLUX_GENERAL_MULTI_V15` pin one. `connected.getModelInfo()` reports which version served the stream (an empty list when the server sends none). The versioned constants return `Value.UNKNOWN` from `getEnumValue()` and reach `visitUnknown(...)` in a `Visitor`, so compare with `equals()` or `toString()`.
- Per-word language: on `flux-general-multi-v1.5`, each word in `turnInfo.getWords()` carries `getLanguage()` (`Optional<String>`, a language code such as `es`). v1.0 and English models leave it empty, so always check `isPresent()`. `turnInfo.getLanguages()` lists the languages detected across the turn.

## API reference (layered)

1. **In-repo source of truth**: `src/main/java/com/deepgram/resources/listen/v2/` and `examples/listen/LiveStreamingV2.java`. No `reference.md` exists in this checkout.
2. **Canonical AsyncAPI**: https://developers.deepgram.com/asyncapi.yaml
3. **Context7**: `/llmstxt/developers_deepgram_llms_txt`
4. **Product docs**:
   - https://developers.deepgram.com/reference/speech-to-text/listen-flux
   - https://developers.deepgram.com/docs/flux/quickstart
   - https://developers.deepgram.com/docs/flux/language-prompting

## Gotchas

1. **This is WebSocket-only in the Java SDK.** There is no REST helper for `/v2/listen` here.
2. **`model` takes a `ListenV2Model`, not a `String`.** Use the constants (`ListenV2Model.FLUX_GENERAL_MULTI_V15`) or `ListenV2Model.valueOf("flux-general-en")` for a name the SDK does not list yet.
3. **Close with `sendCloseStream(...)`, not Listen V1 finalize.** The message type is different from v1.
4. **`languageHint(...)` on `V2ConnectOptions` constrains Flux STT Multilingual language detection.** Pass `ListenV2LanguageHint.of(List.of("en", "es"))` at connect time, or `ListenV2Configure.builder().languageHints(...)` with `sendConfigure(...)` mid-stream. Supported codes depend on the model version: see https://developers.deepgram.com/docs/flux/language-prompting.
5. **Turn events are the main payload.** Handle `onTurnInfo(...)`, not Listen V1 `onResults(...)`.
6. **You still need to stream binary audio manually.** The example only wires handlers and close flow.
7. **Wait for `connect(...).get(...)` before sending media.** The client is async but not fire-and-forget.

## Example files in this repo

- `examples/listen/LiveStreamingV2.java`
- `examples/listen/ForceEndTurn.java`

## Central product skills

For cross-language Deepgram product knowledge — the consolidated API reference, documentation finder, focused runnable recipes, third-party integration examples, and MCP setup — install the central skills:

```bash
npx skills add deepgram/skills
```

This SDK ships language-idiomatic code skills; `deepgram/skills` ships cross-language product knowledge (see `api`, `docs`, `recipes`, `examples`, `starters`, `setup-mcp`).
