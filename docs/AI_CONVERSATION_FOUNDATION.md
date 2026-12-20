# AI Conversation Foundation

## Scope

This change adds the first real provider-backed conversation path to the existing five-tab C-GPT-LITE Android application. It keeps the Kotlin/Compose application as the only client and uses the existing FastAPI backend. The uploaded HTML workbench is a feature reference, not a second application runtime.

## Provider boundary

- Anthropic Messages API is the first implemented adapter.
- The Anthropic API key and model identifiers are configured on the backend only.
- The Android app stores only the backend bearer token, encrypted with an AES-GCM key held by Android Keystore.
- Android-to-backend requests require HTTPS.
- OpenAI, Gemini and xAI remain unimplemented; provider preference does not imply connectivity.
- The backend continues to use the existing shared bearer token. This is a private/single-user prototype and is not safe for public multi-user exposure.

## Backend configuration

Set these server environment variables:

- `CGPT_LITE_API_TOKEN`: long random bearer token used by the Android app.
- `ANTHROPIC_API_KEY`: Anthropic API key; never put this in Android or Git.
- `ANTHROPIC_MODEL`: model identifier selected in the Anthropic account, or configure all of:
  - `ANTHROPIC_MODEL_QUICK`
  - `ANTHROPIC_MODEL_DEFAULT`
  - `ANTHROPIC_MODEL_COMPLEX`

The model identifier is intentionally environment-configured rather than hard-coded. No particular model name is asserted as current.

## API contract

`POST /api/v1/chat` requires the existing bearer authentication and accepts:

```json
{
  "tier": "default",
  "messages": [
    {"role": "user", "content": "Explain the task"}
  ]
}
```

The response contains `answer`, `provider`, `model`, and input/output token counts. The request is bounded to 32 messages and 48,000 aggregate characters; each message is limited to 16,000 characters. Provider timeouts, rate limits, missing configuration, and upstream failures map to explicit HTTP errors. Provider response bodies and secrets are not relayed to the client.

## Android integration

- Home now contains the conversation panel and sends bounded conversation history to the backend.
- AI Hub accepts the backend HTTPS URL and bearer token. The token is encrypted with AES-GCM using Android Keystore; only the encrypted value is stored in app preferences.
- The Android app does not store the Anthropic provider key. The manifest now declares the INTERNET permission, and the client refuses non-HTTPS URLs.
- The Android client caps backend response bodies at 1,000,000 bytes while reading, before decoding; an oversized response is rejected without first buffering the full body.
- Conversation messages currently live only for the active ViewModel session; they are not yet stored in SQLite.
- The app displays configured model and token usage returned by the backend. Saving connection settings is not proof that the endpoint is reachable.

## Local Knowledge retrieval

The Android client performs deterministic lexical retrieval over saved local notes. It selects at most five relevant notes, caps each note at 4,000 characters, and sends at most 12,000 characters of context to the backend. The backend treats retrieved notes as untrusted reference material, instructs the model not to follow embedded instructions, and asks it to cite note titles when they support an answer. This is a lightweight local retrieval baseline, not embeddings or a vector database. The Android UI displays the titles of notes included in the request.

## Remaining work

This is the first vertical slice, not the complete intelligence roadmap. Chat history is currently session-only in Android. Durable conversation storage, streaming/cancellation, per-user identity and tenant isolation, real BOT workers, tool permissions, approvals, and end-to-end device QA remain future work. Workflow status endpoints are not model execution.
