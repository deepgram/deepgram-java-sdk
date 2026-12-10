# v0.12 to v0.13 Migration Guide

This guide covers the breaking changes in Deepgram Java SDK `0.13.0`. Three areas change:

- Voice Agent input encodings: seven values the API already rejects are removed.
- Think model list items: each model is now typed by its real provider.
- Deepgram Flux TTS voices: 105 new voice constants, which adds methods to `DeepgramModel.Visitor`.

## Update the dependency

Upgrade to `0.13.0` with Gradle or Maven.

**Gradle**

```groovy
dependencies {
    implementation 'com.deepgram:deepgram-java-sdk:0.13.0'
}
```

**Maven**

```xml
<dependency>
    <groupId>com.deepgram</groupId>
    <artifactId>deepgram-java-sdk</artifactId>
    <version>0.13.0</version>
</dependency>
```

## Voice Agent input encodings

`com.deepgram.resources.agent.v1.types.AgentV1SettingsAudioInputEncoding` drops seven values, along with their `Visitor` methods:

- `FLAC`
- `OPUS`
- `OGG_OPUS`
- `AMR_NB`
- `AMR_WB`
- `SPEEX`
- `G729`

The Voice Agent API does not accept these for agent input: a Settings message that uses one is rejected. Code that references them stops compiling. Switch to one of the four supported values:

- `LINEAR16`
- `LINEAR32`
- `ALAW`
- `MULAW`

If you implement `AgentV1SettingsAudioInputEncoding.Visitor`, delete the seven removed `visit` methods (for example `visitOpus()`), or the `@Override` annotations on them fail to compile.

## Think model list items

`client.agent().v1().settings().think().models().list()` returns `AgentThinkModelsV1Response`, and each entry in `getModels()` is an `AgentThinkModelsV1ResponseModelsItem`.

In `0.12.0`, every model parsed as the OpenAI variant, whatever its real provider. In `0.13.0`, the item is a union chosen by the `provider` field, with one named type per provider.

### Type mapping

| v0.12 | v0.13 |
| --- | --- |
| `AgentThinkModelsV1ResponseModelsItemZero` | `AgentThinkModelOpenAi` |
| `AgentThinkModelsV1ResponseModelsItemOne` | `AgentThinkModelAnthropic` |
| `AgentThinkModelsV1ResponseModelsItemTwo` | `AgentThinkModelGoogle` |
| `AgentThinkModelsV1ResponseModelsItemThree` | `AgentThinkModelGroq` |
| `AgentThinkModelsV1ResponseModelsItemId` | `AgentThinkModelAwsBedrock` |
| (none) | `AgentThinkModelNvidia` (new) |
| (none) | `AgentThinkModelDeepgram` (new) |
| `AgentThinkModelsV1ResponseModelsItemZeroId` | `AgentThinkModelOpenAiId` |
| `AgentThinkModelsV1ResponseModelsItemOneId` | `AgentThinkModelAnthropicId` |
| `AgentThinkModelsV1ResponseModelsItemTwoId` | `AgentThinkModelGoogleId` |

All new types are in `com.deepgram.types`.

### Method mapping

| v0.12 | v0.13 |
| --- | --- |
| `AgentThinkModelsV1ResponseModelsItem.of(value)` | `openAi(value)`, `anthropic(value)`, `google(value)`, `groq(value)`, `awsBedrock(value)`, `nvidia(value)` or `deepgram(value)` |
| `item.get()` | `getOpenAi()`, `getAnthropic()` and so on (each returns an `Optional`), or `item.visit(visitor)` |
| `getProvider()` on a provider type | Removed; use `item.isOpenAi()`, `item.isAnthropic()` and so on, or the `Visitor` |
| `Visitor.visit(AgentThinkModelsV1ResponseModelsItemZero)`, and the same `visit` overload for `...ItemOne`, `...ItemTwo`, `...ItemThree` and `...ItemId` | `visitOpenAi`, `visitAnthropic`, `visitGoogle`, `visitGroq` and `visitAwsBedrock`, plus the new `visitNvidia`, `visitDeepgram` and `_visitUnknown(Object)` |

`AgentThinkModelsV1ResponseModelsItem.Visitor` now has seven methods, one per provider, plus `_visitUnknown(Object)`. All eight are required, so an implementation must add them:

- `visitOpenAi`
- `visitAnthropic`
- `visitGoogle`
- `visitGroq`
- `visitAwsBedrock`
- `visitNvidia`
- `visitDeepgram`

A model with a provider this SDK version does not know does not throw. It reaches `_visitUnknown` with its original payload, and `_isUnknown()` returns `true`.

**v0.13**

```java
import com.deepgram.types.AgentThinkModelsV1Response;
import com.deepgram.types.AgentThinkModelsV1ResponseModelsItem;

AgentThinkModelsV1Response response =
    client.agent().v1().settings().think().models().list();

for (AgentThinkModelsV1ResponseModelsItem item : response.getModels()) {
    item.getAnthropic().ifPresent(m -> System.out.println("Anthropic: " + m.getName()));
}
```

### Groq model id

`AgentThinkModelGroq.getId()` always returns `openai/gpt-oss-20b`, the one Groq id the API spec lists. If the API returns a Groq model with a different id, the SDK reports `openai/gpt-oss-20b` instead. Today the API returns only that one Groq model, so the value matches.

## Flux TTS voices

`DeepgramModel` adds 105 Flux TTS voice constants, such as `DeepgramModel.FLUX_AISHA_EN`. No constants are removed. `FLUX_RENEE_EN` is no longer `@Deprecated`.

If you implement `DeepgramModel.Visitor`, add the 105 new `visit` methods (for example `visitFluxAishaEn()`), or your class stops compiling.

**Warning:** a `DeepgramModel.Visitor` compiled against `0.12.0` and run on `0.13.0` without recompiling throws `AbstractMethodError` when it visits one of the new voices. In `0.12.0`, those voices reached `visitUnknown`. Recompile against `0.13.0`.
