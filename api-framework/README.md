# API Automation Framework — Interview Reference

Java 17 + Maven + RestAssured + TestNG + Jackson + Lombok + JSON Schema Validator + Log4j2 + Jenkins.

Demo API: **ReqRes** (`https://reqres.in`). Real public API with auth endpoints, CRUD, and paginated lists.

---

## Run

```bash
# Smoke (default)
mvn clean test

# Regression
mvn clean test -Dgroups=regression

# Contract tests (schema validation)
mvn clean test -Dgroups=contract

# Different env
mvn clean test -Denv=staging
```

Output: `test-output/logs/api-tests.log`, `target/surefire-reports/`.

---

## Architecture (4 layers — memorize this)

```
┌──────────────────────────────────────────────────┐
│  Test (UserApiTests)                             │  ← describes business intent
│  "createUser_returnsCreatedWithId"               │
├──────────────────────────────────────────────────┤
│  Service (UserService)                           │  ← knows endpoints
│  userService.createUser(payload)                 │
├──────────────────────────────────────────────────┤
│  Client (ApiClient)                              │  ← generic HTTP wrapper
│  client.post(endpoint, body)                     │
├──────────────────────────────────────────────────┤
│  RestAssured / Auth Strategy                     │  ← HTTP transport
└──────────────────────────────────────────────────┘
```

**Why layered?** When the endpoint changes, only Service updates. When auth changes, only the Strategy class updates. Tests never touch URLs, headers, or auth tokens.

---

## Project structure

```
src/main/java/
├── auth/                                ← Strategy Pattern for auth
│   ├── AuthStrategy.java                  interface
│   ├── NoAuth.java                        public endpoints
│   ├── BasicAuth.java                     username:password (base64)
│   ├── BearerTokenAuth.java               Bearer <token>
│   ├── ApiKeyAuth.java                    header or query param
│   ├── OAuth2ClientCredentialsAuth.java   service-to-service
│   └── TokenManager.java                  thread-safe token cache
├── base/BaseTest.java                   ← global RestAssured config
├── client/
│   ├── ApiClient.java                     generic HTTP wrapper
│   ├── RequestSpecFactory.java            builds RestAssured spec
│   ├── UserService.java                   per-resource service
│   └── AuthService.java
├── config/ConfigReader.java
├── constants/
│   ├── Endpoints.java                     compile-time-checked paths
│   └── HttpStatus.java
├── exceptions/ApiException.java
├── models/
│   ├── request/                           POJOs for request bodies
│   │   ├── CreateUserRequest.java
│   │   └── LoginRequest.java
│   └── response/                          POJOs for response bodies
│       ├── User.java
│       ├── SingleUserResponse.java        nested {"data": {...}}
│       ├── UserListResponse.java          paginated
│       ├── CreateUserResponse.java        with OffsetDateTime
│       ├── LoginResponse.java
│       └── ErrorResponse.java
└── utils/
    ├── JsonUtils.java                     centralized Jackson
    └── SchemaValidator.java               JSON Schema contract checks

src/test/java/tests/
├── UserApiTests.java                    ← CRUD coverage
└── AuthApiTests.java                    ← Login, register, chaining

src/test/resources/
├── schemas/single-user-schema.json      ← Contract test schema
├── config/                              ← Environment configs
└── log4j2.xml
```

---

## Interview cheat sheet — 15 questions you WILL be asked

### 1. "Walk me through your API framework architecture"
4 layers: Test → Service → Client → RestAssured. Tests describe intent. Services know endpoints. Client wraps HTTP. Auth is a pluggable Strategy.

### 2. "How do you handle serialization/deserialization?"
Jackson with a single shared ObjectMapper (`JsonUtils`). POJOs are annotated with Lombok `@Data`/`@Builder` + Jackson `@JsonProperty` for snake_case mapping + `@JsonIgnoreProperties(ignoreUnknown=true)` so new server fields don't break tests. For dates, `@JsonFormat` + `jackson-datatype-jsr310` for `OffsetDateTime`.

### 3. "Why separate request and response POJOs?"
Request fields differ from response fields. Request has what the CLIENT sends (name, job). Response adds server-generated stuff (id, createdAt). Merging them encourages tests to set fake IDs in requests — accidental coverage gap.

### 4. "What auth types have you handled?"
Four implementations of `AuthStrategy`:
- **BasicAuth** — `username:password` base64. Only safe over HTTPS.
- **BearerToken** — `Authorization: Bearer <jwt>`. Most common.
- **ApiKey** — header OR query param. For service integrations.
- **OAuth2 Client Credentials** — POST to token endpoint, get access_token, use as Bearer.

Strategy Pattern means new auth = new class. No changes to existing code.

### 5. "OAuth2 flows — explain the difference"
- **Client Credentials** — service-to-service, no user
- **Authorization Code** — user logs in via browser → server gets code → exchanges for token. Web apps.
- **Authorization Code + PKCE** — same, plus PKCE challenge. Mobile/SPA.
- **Password Grant** — deprecated, don't recommend
- **Implicit Grant** — also deprecated
- **Refresh Token** — extends access_token without re-login

### 6. "How do you handle token expiry?"
`TokenManager` caches tokens with TTL in a `ConcurrentHashMap`. `computeIfAbsent` is atomic — two parallel threads can't double-fetch. We refresh 30 seconds before expiry. On a 401 response in production, you'd invalidate the cache and retry once.

### 7. "How do you do contract / schema testing?"
JSON Schema Validator. Each contract test asserts the response matches a `.json` schema file in resources. The schema lives in git, gets PR'd when the API team intentionally changes it. POJO `@JsonIgnoreProperties(ignoreUnknown=true)` silently allows new fields — schema validation catches removed fields and type changes.

### 8. "How do you run negative tests?"
Same service methods, assert error status + deserialize into `ErrorResponse` POJO. Critical: never assume the test will fail with an exception — RestAssured returns the response even for 4xx/5xx, so you assert it explicitly.

### 9. "How would you handle chained tests? (login → use token → cleanup)"
Two approaches:
- Within ONE test: chain explicitly, like `register_thenUseToken_succeeds` in AuthApiTests
- Across tests: use TestNG `dependsOnMethods` OR setup token in `@BeforeClass`, pass via instance variable. Avoid global state.

### 10. "How is your framework parallel-safe?"
- TestNG `parallel="methods" thread-count="10"` (API tests are I/O-bound; high concurrency is safe)
- ObjectMapper is thread-safe (Jackson guarantees this)
- TokenManager uses `ConcurrentHashMap` + atomic `computeIfAbsent`
- Service classes are stateless — no shared mutable state
- RestAssured request spec is built fresh per call

### 11. "How do you validate response time?"
`response.time()` returns ms. We assert `< 2000` in critical-path tests. For SLA enforcement across the suite, you'd extract response times into a metrics file and fail the build if p95 exceeds threshold. Don't do this on individual tests — use a separate performance suite.

### 12. "Difference between PUT and PATCH?"
- **PUT** = full replacement. Send the entire resource.
- **PATCH** = partial update. Send only changed fields.
- Idempotency: PUT is idempotent (same call N times = same result). PATCH is usually idempotent but not always — e.g. `{"increment": 1}` PATCH is NOT idempotent.

### 13. "How do you handle environment-specific configs?"
`config-${env}.properties` files. `-Denv=staging` picks the right one. CLI `-Dkey=value` overrides any file value via `System.getProperty` lookup first.

### 14. "How would you handle file upload via API?"
RestAssured: `.multiPart("file", new File("path"))` + `.contentType("multipart/form-data")`. You'd add a method on ApiClient: `public Response postMultipart(String endpoint, File file, ...)`.

### 15. "REST vs GraphQL — would your framework handle both?"
The Service + POJO layers stay the same. GraphQL changes the Client layer:
- Single endpoint (`/graphql`), all POST
- Body is `{ "query": "...", "variables": {...} }`
- Schema introspection replaces JSON Schema for contract testing
You'd add a `GraphQLClient` alongside `ApiClient`. Same Strategy auth.

---

## What's HONESTLY missing (don't bluff)

- **No real OAuth2 server tested** — ReqRes is a fake API with mock auth. Code shows the pattern; in production you'd point `OAuth2ClientCredentialsAuth` at your actual identity provider (Okta, Auth0, Keycloak).
- **No retry on transient failures** — production code retries on 5xx + connection errors. Add via RestAssured filter or Failsafe library.
- **No mocking layer** — third-party APIs in tests = network flakiness. Add WireMock for hermetic tests.
- **No performance/load tests** — those use JMeter or Gatling. Different tool, separate framework.
- **No DB validation** — many "API tests" actually need to read the DB to verify side effects. Add a `DatabaseUtils` class with JDBC if needed.
- **Reporting** — log4j + surefire only. Add Allure or ExtentReports if interviewer asks; the structure supports it (see the BDD framework).

---

## Note on ReqRes auth quirk

ReqRes recently started rejecting unauthenticated requests with 401. If you see 401s, add the API key header to `RequestSpecFactory.baseSpec()`:

```java
.addHeader("x-api-key", ConfigReader.get("apiKey"))
```

Don't be surprised in interviews if asked "why isn't ReqRes responding" — the answer is the API key. It's a free public key (`reqres-free-v1`) but required.
