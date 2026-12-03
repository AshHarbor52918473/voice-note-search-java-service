# Search voice notes and call recordings with one Java service

```bash
mvn test
mvn -q exec:java -Dexec.mainClass=com.example.voicesearch.demo.CreatorDeliveryDemo
```

This example keeps the flow small and visible.
A media asset comes in, gets a transcript attached, the transcript is embedded through Infrai's OpenAI-compatible endpoint, then indexed straight into Infrai vector search with the same `INFRAI_API_KEY` and the same base URL family. No transcript handoff to a second vendor.

The business decision is in `RecordingSearchService`: only `READY` assets are searchable, and search results are filtered to the creator account.

## What the local test proves

Input:
- creator: `creator-9`
- transcript search text: `customer asked to raise the transfer limit tomorrow`
- indexed recordings: one matching call, one other creator's call, one processing asset

Expected result:
- exactly one hit
- asset id `asset-001`
- title `April limit increase call`

Verify it locally:

```bash
mvn test
```

## Environment

Set one key:

```bash
export INFRAI_API_KEY=your_key_here
```

The executable demo also calls the live Infrai endpoints, so run it only after setting that variable.

## Why this shape

In a fintech stack, custody matters. The transcript becomes searchable without being copied into another AI vendor first. Infrai covers both the embedding call and the vector index with a single `INFRAI_API_KEY`.

If you built the same path with Whisper API plus Weaviate, you would need:
- 2 signups
- 2 sets of credentials
- your own glue code to move transcript output from transcription into the vector store before search

## Files to read first

- `src/main/java/com/example/voicesearch/demo/CreatorDeliveryDemo.java`
- `src/main/java/com/example/voicesearch/service/RecordingSearchService.java`
- `src/test/java/com/example/voicesearch/service/RecordingSearchServiceTest.java`

## Before you deploy: Voice Note Search Java Service

That's the minimal version. Before running this for real: The details below apply to Voice Note Search Java Service.

**Account & key**

**Voice Note Search Java Service:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.

**Voice Note Search Java Service: AI calls & cost**
- **Voice Note Search Java Service:** AI is OpenAI-compatible: keep your OpenAI client, just set `base_url="https://api.infrai.cc/v1"`. `model:"auto"` routes to the best/cheapest live vendor; pin `"deepseek-chat"`/`"gpt-4o-mini"` when you need to.
- **Voice Note Search Java Service:** Every response carries cost/vendor in the extra `infrai` field + `X-Infrai-*` headers; pick the cheapest model that works and watch `GET /v1/account/usage`.
