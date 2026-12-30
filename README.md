# ApiSpring

![Java](https://img.shields.io/badge/Java-25-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)

> **The public gateway and extension layer being built for an existing Node.js API ecosystem.**

ApiSpring will connect web and Android clients to internal Node.js services and add Spring-owned features incrementally. Node.js retains its business logic, authentication authority and existing persistence. Spring accesses Node.js data through its endpoints, never directly through its database tables.

## Current Capabilities

| Area | Implemented foundation |
| --- | --- |
| HTTP server | Spring MVC application and centralized exception advice |
| Internal HTTP | Shared helper for typed authentication and transparent resource requests, including binary streams |
| Events | Bidirectional WebSocket proxy for session subscriptions and resource notifications |
| Transport | Configurable connection/request timeouts and disabled redirect following |
| Errors | Preservation of upstream HTTP status, application headers and error payloads |
| Configuration | YAML and environment-variable bindings |
| Logging | Configurable console logging and daily UTC JSON files for named application events |
| Tests | Contract tests, mock upstream responses and loopback HTTP transport tests |

Spring forwards the existing client-facing HTTP and WebSocket API to Node.js. Unknown gateway routes return `404 ROUTE_NOT_FOUND`.

## Architecture and Conventions

The planned functional flow is:

```text
Controller -> Facade -> Service
                         |-> ApiRequestHelper -> internal Node.js endpoints
                         |-> Repository -> Spring-owned PostgreSQL (future)
```

Controllers handle HTTP input/output and delegate to facades. Facades coordinate operations; services implement specific business operations and integrations. Repositories will handle Spring-owned persistence through Spring Data JPA/Hibernate. No empty MVC layers are created before their features exist.

- MVC injectable contracts retain responsibility names such as `UsersFacade`, `UsersService` and `UsersMapper`; handwritten implementations use the `Default` prefix in `impl` packages.
- Classes with injected dependencies expose interfaces; consumers use those contracts. Controllers retain their explicit interface exception.
- Environment bindings and shared configuration live under `config`. Data records live under `records`, grouped by responsibility.
- Infrastructure utilities live under `utils`. A utility interface lives in its responsibility package and its implementations in `impl`. A family package with a single utility can serve as that responsibility package.
- Pure utility classes live directly under `utils` and use the `Utils` suffix.
- Public contracts are documented on interfaces; concrete implementations keep class Javadoc only, including `@author HattoriHanzo-Ronin`.
- Production packages live below `com.hhrcore.api_spring`, with matching test packages under `src/test/java`.

The Spring entry point acts as the composition root. It builds the shared HTTP transport and injects it through the `ApiRequestHelper` contract. The HTTP implementation is `utils/http/request/impl/RestApiRequestHelper`, following the responsibility-specific naming convention outside MVC.

## Getting Started

Requirements: JDK 25 and internet access for the first Maven wrapper run and dependency downloads. A separate Maven installation is not required. Run commands from the repository root.

### Configuration

`src/main/resources/application.yaml` binds these settings:

| Variable | Required | Purpose |
| --- | --- | --- |
| `NODE_API_URL` | Yes | Internal HTTP(S) base URL, without credentials, query or fragment |
| `ROUTER_CPANEL_URL` | Yes | Internal HTTP(S) origin for the separate router panel container |
| `NODE_API_CONNECT_TIMEOUT` | Yes | Connection establishment timeout for internal services |
| `NODE_API_REQUEST_TIMEOUT` | Yes | Deadline for ordinary upstream requests. FTP entry transfers, whitelist mutations and router panel SSE retain the connection timeout without this deadline |
| `SERVER_PORT` | Yes | Spring listening port |
| `LOG_LEVEL` | Yes | Root logging level |
| `APP_LOG_LEVEL` | Yes | Application logging level |
| `LOG_DIRECTORY` | Yes | Directory for daily JSON application logs |
| `LOG_RETENTION_DAYS` | Yes | Number of daily log periods to retain, a positive integer |
| `AUTH_ALLOWED_ORIGINS` | Yes | Comma-separated exact HTTP(S) origins for credentialed CORS |
| `AUTH_ACCESS_COOKIE_MAX_AGE` | Yes | Browser access cookie lifetime, at least one second |
| `AUTH_REFRESH_COOKIE_MAX_AGE` | Yes | Browser refresh cookie lifetime, at least one second |

Timeouts accept durations such as `500ms` or `5s` and must be at least one millisecond. Supply all variables in the table. Missing or blank values fail startup. An environment postprocessor checks that all required variables are present and nonblank before the application context is created. Spring validates typed connection, browser authentication and log file settings when binding their configuration, and applies the port and log level settings during startup. Configuration is validated without contacting Node.js.

For Docker deployment, provide environment variables through your deployment configuration and use the internal Node.js service address. Framework logs go to standard output. Named application events are also written as UTF-8 JSON lines to `LOG_DIRECTORY/YYYY-MM/YYYY-MM-DD.log`. Docker Compose and Traefik deployment files are not included yet.

### Running locally

Replace the illustrative address with the actual reachable Node.js URL.

Windows PowerShell:

```powershell
$env:NODE_API_URL = 'http://node-api:3000'
$env:ROUTER_CPANEL_URL = 'http://router-cpanel-service:3000'
$env:NODE_API_CONNECT_TIMEOUT = '5s'
$env:NODE_API_REQUEST_TIMEOUT = '30s'
$env:SERVER_PORT = '8080'
$env:LOG_LEVEL = 'INFO'
$env:APP_LOG_LEVEL = 'INFO'
$env:LOG_DIRECTORY = './logs/api-spring'
$env:LOG_RETENTION_DAYS = '14'
$env:AUTH_ALLOWED_ORIGINS = 'https://localhost:5173,https://files.example.test,https://mac.example.test'
$env:AUTH_ACCESS_COOKIE_MAX_AGE = '15m'
$env:AUTH_REFRESH_COOKIE_MAX_AGE = '7d'
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
export NODE_API_URL=http://node-api:3000
export ROUTER_CPANEL_URL=http://router-cpanel-service:3000
export NODE_API_CONNECT_TIMEOUT=5s
export NODE_API_REQUEST_TIMEOUT=30s
export SERVER_PORT=8080
export LOG_LEVEL=INFO
export APP_LOG_LEVEL=INFO
export LOG_DIRECTORY=./logs/api-spring
export LOG_RETENTION_DAYS=14
export AUTH_ALLOWED_ORIGINS=https://localhost:5173,https://files.example.test,https://mac.example.test
export AUTH_ACCESS_COOKIE_MAX_AGE=15m
export AUTH_REFRESH_COOKIE_MAX_AGE=7d
./mvnw spring-boot:run
```

The server exposes the authentication and client resource routes below.

### Build and test

Windows PowerShell:

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
java -jar target/api-spring-0.0.1-SNAPSHOT.jar
```

Linux/macOS:

```bash
./mvnw test
./mvnw clean package
java -jar target/api-spring-0.0.1-SNAPSHOT.jar
```

Set all required environment variables before running the application or JAR. Tests supply their own configuration and do not require a live Node.js deployment. Packaging runs tests and produces the executable JAR under `target/`.

For a Windows UNC checkout, CMD may reset the working directory. Supply the POM explicitly if needed: `.\mvnw.cmd -f '\\server\share\api-spring\pom.xml' test`.

## Authentication

Node.js validates credentials and owns token issuance, rotation, authorization and revocation. Spring forwards the existing JSON contract for bearer clients and translates browser cookies into the credentials expected by the same upstream endpoints.

| Operation | Bearer client | Browser |
| --- | --- | --- |
| Login | POST `/auth` with username and password | POST `/auth/web` with the same JSON |
| Refresh | POST `/auth/refresh` with refreshToken | POST `/auth/web/refresh` with the refresh cookie |
| Logout and session revocation | DELETE `/auth` with Bearer access token and JSON refreshToken | DELETE `/auth/web` with both authentication cookies |

Bearer clients receive the Node session payload with user, accessToken and refreshToken. Browser login and refresh return only the user object under `user` and set or replace the access and refresh cookies. Browser logout requires a valid access token and clears the cookies after Node confirms revocation with 204. If the access token has expired, refresh the session before attempting revocation.

Browser clients first request GET `/auth/web/csrf` with credentials included. They submit the response token in `X-XSRF-TOKEN` on all browser mutations and include cookies. After successful logout they obtain a new CSRF token before starting another session. Spring Security checks CSRF and rejects missing or malformed access credentials on protected routes. Node.js validates the credentials supplied to protected upstream endpoints.

Cookies use HTTPS, host-only scope, Path=/, HttpOnly and SameSite=Lax. Deploy the browser client and API on the same site, and include each permitted frontend origin explicitly in the comma-separated `AUTH_ALLOWED_ORIGINS` list when requests cross origins. Spring uses the same list for WebSocket origins. For a local frontend on a different site from the API, use an HTTPS same-origin proxy for HTTP and WebSocket requests so the browser can send the session cookies. Match cookie lifetimes to the upstream configuration. Node enforces token expiry independently.

## Central HTTP Communication

Inject the `ApiRequestHelper` interface and call `request` with an `ApiRequestParams<T>` object. It groups the HTTP method, origin-relative path template, raw path variables, raw query values, explicitly selected headers, optional body and complete response type.

Use `ParameterizedTypeReference.forType(ResponseDto.class)` for a concrete response or `new ParameterizedTypeReference<List<ResponseDto>>() {}` for a parameterized contract. The returned `ResponseEntity<T>` retains HTTP status, application headers and the typed body. `Void` represents a bodyless contract; `byte[]` supports small buffered binary responses.

Path variables and query values are encoded once from raw values, including reserved characters and repeated query parameters. Absolute destinations are rejected. Callers explicitly select headers such as Authorization; caller tokens are not stored globally and incoming cookies are not forwarded automatically. Node.js validates the forwarded tokens.

End-to-end headers such as Data-Version, ETag, Content-Type and Cache-Control are preserved. Hop-by-hop headers, headers nominated by Connection, Host and Content-Length are filtered because the new transport manages framing. Redirects are returned without following them. There are no application-level retries: retrying a mutation after an ambiguous failure can repeat work.

The shared helper has a typed exchange for authentication and a streaming exchange for client resources. The streaming exchange preserves the raw query, request body, upstream HTTP status and application headers without decoding the response. Multipart bodies travel with their original boundary and file bytes. Download responses preserve applicable range, length and disposition headers. A connection failure before the response starts is reported as a gateway error. Interrupted downloads close the response rather than substitute a JSON error after sending bytes.

## Client API gateway

Each proxied resource has its own controller, facade and service with named operations. The services share ApiRequestHelper for communication with Node.js. The client base URL points to Spring. Spring reaches Node over the private Docker network. Configure NODE_API_URL with the HTTP(S) address of the internal Node service. The browser uses its HTTPS frontend origin. Its server can forward browser requests to Spring over Docker, including cookies and WebSocket upgrades, or the browser can access an HTTPS gateway origin authorized by CORS. Keep the cookie flow on the same site.

**Internal HTTP transport.** The shared Java HTTP client pins HTTP/1.1 for Spring-to-Node requests. On a plain HTTP connection, the JDK client can send `Upgrade: h2c` to negotiate HTTP/2. Node routes upgrade requests to its WebSocket handler, which closes the connection for paths outside `/events/{id}`. An ordinary request such as `POST /auth/refresh` can therefore end with an `EOFException` before Spring receives response headers, resulting in `502 UPSTREAM_UNAVAILABLE`. Pinning HTTP/1.1 keeps ordinary requests on the HTTP route and lets Spring relay the actual response from Node. The event WebSocket uses its dedicated client.

| Public resource | Upstream contract |
| --- | --- |
| /users and /users/password | User administration, ACL and password changes |
| /devices and /whitelist | Device lists, mutations, allowed devices and router control panel sessions |
| /ftp | Listings, directory and file operations, thumbnails, upload and download sessions and entry transfers |
| /operations/devices and /operations/ftp | Persisted operations, failure reports and resolving device operation items |
| /api/logs | Existing Node log endpoint with its original authorization, pagination and conditional responses |
| /socket-sessions | Create, renew and close Node event sessions |
| /events/{id} | WebSocket upgrade and bidirectional event stream |

The router control panel URL returned by Node stays part of its existing response contract. The internal media route /ftp/media/{id} is reserved for the thumbnail generator and stays on the private network. The log endpoint is proxied to Node. Moving log aggregation into Spring is a later change.

Native clients send the same Bearer header and WebSocket subscription as before. Browser clients use the access cookie for resource requests and send the CSRF header on mutations. An explicit Authorization header takes precedence. For browser sockets the bridge fills in accessToken from the cookie only when the first subscription object omits it. Node validates the subscription, controls expiry and sends events and close codes. On disconnect clients use the same reconnect and session renewal flow.

Automated tests exercise Spring over HTTP and WebSocket using local upstream servers. File Explorer and MAC Filter acceptance runs are performed by the project owner using the Spring base URL.

## Router CPanel

The router panel service runs in a separate container. Set `ROUTER_CPANEL_URL` to its internal Docker origin and `PUBLIC_URL` in that service to the public HTTPS origin that serves Spring. The port shown above is an example. Node handles session creation, navigation and closing through `/devices`.

Route `/router-cpanel` and its subpaths to Spring in Traefik. Spring also accepts `/router-cpanel/viewer/`, `/router-cpanel/noVNC/**` and `/router-cpanel/vnc/{id}/…` and removes the prefix on the internal request. Route the public `/viewer/`, `/noVNC/` and `/vnc/` paths on the same origin to Spring as well. If Traefik adds `/router-cpanel` before forwarding, keep the full original path after that prefix. For example, forward public `/viewer/` to Spring as `/router-cpanel/viewer/`. The URL issued by the panel service and the viewer's absolute imports use those root paths.

| Public path | Contract |
| --- | --- |
| `/router-cpanel/`, `/viewer/` and viewer assets | GET and HEAD for the viewer HTML and JavaScript |
| `/noVNC/**` | GET and HEAD for noVNC assets |
| `/vnc/{id}/socket?token=…` | Bidirectional binary WebSocket |
| `/vnc/{id}/status?token=…` | GET with server-sent events |
| `/vnc/{id}/interaction?token=…` | POST, returns 204 on success |

Spring forwards the viewer token to the panel service for validation and keeps the query encoding. The public paths use the panel token. The control endpoints under `/devices` use the Node authentication flow. Traefik needs to preserve the public Host, forward the HTTPS scheme and port through X-Forwarded-Proto and X-Forwarded-Port, pass the WebSocket upgrade, and stream SSE responses as they arrive. Add the public panel origin from PUBLIC_URL to AUTH_ALLOWED_ORIGINS. The VNC handshake accepts exact allowed origins, and Spring also uses the native Tomcat forwarded-header strategy to recognize the public HTTPS origin. Spring sends an SSE comment during idle periods to detect a disconnected client and close the internal subscription. EventSource ignores the comment and the panel session timer is independent. The panel service also ends subscriptions when the panel session closes or expires. Keep the token out of URL logs. The panel service exposes its session administration routes only to Node over the internal network.

## Errors and Future Localization

`RestApiRequestHelper.mapError` handles errors from typed authentication requests and is the extension point for future message localization. It currently preserves the original error bytes without translation or a translation database.

Node.js HTTP errors become `UpstreamApiException`. Central advice returns the same status, end-to-end headers and error body, preserving `code`, `message`, optional `details` and alternate shapes such as `{ "error": "Logs not found" }`. Upstream public payloads remain the responsibility of the Node.js contract.

Spring writes its default public error messages in Spanish. Spring-owned errors handled by the advice use `{ "code": "...", "message": "..." }`:

| Failure | HTTP status | Code |
| --- | --- | --- |
| Upstream timeout | 504 | `UPSTREAM_TIMEOUT` |
| Connection or response decoding failure | 502 | `UPSTREAM_UNAVAILABLE` |
| Unexpected Spring failure | 500 | `INTERNAL_ERROR` |
| Unknown Spring route | 404 | `ROUTE_NOT_FOUND` |
| Unsupported method | 405 | `METHOD_NOT_ALLOWED` |
| Unsupported content type | 415 | `UNSUPPORTED_MEDIA_TYPE` |
| Other MVC client errors | Original 4xx | `VALIDATION_FAILED` |

Spring responses do not expose raw exception messages, stack traces or request credentials.

## Logging

SLF4J is the logging API. Logback writes application events with an explicit event name to `LOG_DIRECTORY/YYYY-MM/YYYY-MM-DD.log` as one UTF-8 JSON record per line. Each record has `timestamp`, `level`, `service`, `source`, `event` and `message`. The current error events include `context`. The shared schema also permits an optional `error` field. Spring identifies its records as `api-spring`.

Logback rotates at the daily UTC boundary on the next recorded event, appends to the current file across restarts and cleans archived daily periods on startup and rollover according to `LOG_RETENTION_DAYS`. Dedicate a directory or volume to the Spring service. Node uses the same daily layout and applies retention by calendar week.

Spring lifecycle and framework logs go to the console. Upstream HTTP errors are passed through without duplicating Node's application logs. Spring logs its own failures with exception types and stack frames kept in the structured context. The logged context omits raw exception messages, URLs, credentials and request bodies.

The current service registry in Node has an explicit allowlist. Exposing Spring's files through a log API needs a service entry in that API. The JSON reader can use the existing record format.

## Project Structure

In IntelliJ, open `src/main/java/com/hhrcore/api_spring/ApiSpringApplication.java` to find the `main` method. The imported `java.net.http.HttpClient` comes from the JDK.

```text
src/main/java/com/hhrcore/api_spring/
    ApiSpringApplication.java
    controllers/
    facades/impl/
    services/impl/
    config/
        AuthProperties.java
        AuthSecurityConfiguration.java
        EventsSocketConfiguration.java
        NodeRoutes.java
        LogFileConfiguration.java
        LogFileProperties.java
        NodeApiProperties.java
        RequiredEnvironmentVariables.java
        RouterCpanelProperties.java
        RouterCpanelRoutes.java
        RouterCpanelSocketConfiguration.java
    records/
        utils/http/ApiRequestParams.java
        utils/error/ApiErrorResponse.java
    utils/
        HttpHeadersUtils.java
        http/
            ServletProxyExchange.java
            request/
                ApiRequestHelper.java
                ProxyResponseWriter.java
                impl/
                    RestApiRequestHelper.java
            sse/
                ServletEventStream.java
        error/
            ApiCommunicationException.java
            ApiErrorAttributes.java
            ApiExceptionHandler.java
            UpstreamApiException.java
        websocket/
            proxy/impl/
            upstream/impl/
        logger/
            JsonLogEncoder.java
src/main/resources/
    application.yaml
    META-INF/spring.factories
src/test/java/com/hhrcore/api_spring/
    controllers/
    config/
    records/utils/http/
    utils/
        http/request/impl/
        error/
    ApiSpringApplicationTests.java
    ApiSpringTransportTests.java
.mvn/wrapper/
mvnw
mvnw.cmd
pom.xml
```

## Planned Evolution

| Phase | Planned scope |
| --- | --- |
| Localization & Administration | Spring-owned persistence, languages, translations and administrative features |
| Temporary User Environments | Registration, isolated storage, quotas, expiry and simulated devices |
| Security & Production Readiness | Consolidated regression, performance, recovery and deployment validation |

Security and tests apply from the first implementation. Existing functionality and API CPanel integration must be validated before adding new business features. The shared initiative is **API Ecosystem – Spring Gateway & Web Applications**; this repository implements only the Spring API.
