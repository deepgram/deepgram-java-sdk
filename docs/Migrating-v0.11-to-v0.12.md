# v0.11 to v0.12 Migration Guide

This guide covers the breaking source change in Deepgram Java SDK `0.12.0`. The management API key creation request is now a typed request class in a new package. The release also adds the Nvidia Think provider, which is additive.

## Update the dependency

Upgrade to `0.12.0` with Gradle or Maven.

**Gradle**

```groovy
dependencies {
    implementation 'com.deepgram:deepgram-java-sdk:0.12.0'
}
```

**Maven**

```xml
<dependency>
    <groupId>com.deepgram</groupId>
    <artifactId>deepgram-java-sdk</artifactId>
    <version>0.12.0</version>
</dependency>
```

## Create key request

`CreateKeyV1Request` was an untyped union that wrapped a plain `Object`, usually a `Map`. It is now a typed request class with a builder, and it moved to the `keys.requests` package. The `keys().create(projectId, request)` method names are unchanged, but the `request` parameter is now the new class, so existing callers do not compile until they migrate.

**Always add at least one scope.** The builder only forces `comment`, so a request with no `scopes` sends `"scopes": []`, and the API rejects it with HTTP 400 (`BadRequestError`).

| Old | New |
| --- | --- |
| `com.deepgram.types.CreateKeyV1Request` | `com.deepgram.resources.manage.v1.projects.keys.requests.CreateKeyV1Request` |
| `CreateKeyV1Request.of(Object)` | `CreateKeyV1Request.builder()...build()` |
| `CreateKeyV1Request.get()`, `visit(...)` and the `CreateKeyV1Request.Visitor` interface | Removed; use the typed getters such as `getComment()` and `getScopes()` |

`comment` and `scopes` are required by the API. `tags`, `expirationDate`, and `timeToLiveInSeconds` are optional in the SDK. The published API spec lists one of `expirationDate` or `timeToLiveInSeconds` as required, but the live API currently accepts a key with neither. Set one of them if you want your code to match the spec.

**v0.11**

```java
import com.deepgram.types.CreateKeyV1Request;
import java.util.List;
import java.util.Map;

client.manage().v1().projects().keys().create(
    projectId,
    CreateKeyV1Request.of(Map.of(
        "comment", "example",
        "scopes", List.of("member")
    ))
);
```

**v0.12**

```java
import com.deepgram.resources.manage.v1.projects.keys.requests.CreateKeyV1Request;

client.manage().v1().projects().keys().create(
    projectId,
    CreateKeyV1Request.builder()
        .comment("example")
        .addScopes("member")
        .build()
);
```

To set an expiry, use `.expirationDate(OffsetDateTime)` or `.timeToLiveInSeconds(Double)`. Use `.additionalProperty(key, value)` for any field the typed request does not model.

## Nvidia Think provider

Agent Think settings now accept an Nvidia provider through `ThinkSettingsV1Provider.nvidia(Nvidia)`. This is additive and needs no code changes.

If you implement `ThinkSettingsV1Provider.Visitor`, you do not need to add `visitNvidia`. It is a default method that routes to `_visitUnknown`, the same as `visitDeepgram`, so existing implementations keep compiling. Override it to handle the new provider.

## Documentation corrections

These Javadoc changes come from API spec wording fixes. They do not change SDK code.

- `AgentV1UpdatePrompt.prompt` now says the text is appended to the current system prompt. The previous wording said it was the new system prompt.
- `ThinkSettingsV1.endpoint` now says to omit it for the `deepgram` provider. A `deepgram` provider with an endpoint is rejected with `INVALID_SETTINGS`. It stays optional for the managed LLM providers and required for `aws_bedrock`.
