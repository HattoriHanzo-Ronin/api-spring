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
| Internal HTTP | Shared typed request helper, headers, path/query parameters and optional request bodies |
| Transport | Configurable connection/request timeouts and disabled redirect following |
| Errors | Preservation of upstream HTTP status, application headers and error payloads |
| Configuration | YAML and environment-variable bindings |
| Logging | Configurable console logging and daily UTC JSON files for named application events |
| Tests | Contract tests, mock upstream responses and loopback HTTP transport tests |

Business endpoints and authentication have not been implemented. Unknown routes return `404 ROUTE_NOT_FOUND`.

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

The Spring entry point acts as the composition root. It builds the shared HTTP transport and injects it through the `ApiRequestHelper` contract. The HTTP implementation is `utils/http/impl/NodeApiRequestHelper`, following the responsibility-specific naming convention outside MVC.

## Getting Started

Requirements: JDK 25 and internet access for the first Maven wrapper run and dependency downloads. A separate Maven installation is not required. Run commands from the repository root.

### Configuration

`src/main/resources/application.yaml` binds these settings:

| Variable | Required | Purpose |
| --- | --- | --- |
| `NODE_API_URL` | Yes | Internal HTTP(S) base URL, without credentials, query or fragment |
| `NODE_API_CONNECT_TIMEOUT` | Yes | Connection establishment timeout |
| `NODE_API_REQUEST_TIMEOUT` | Yes | JDK transport request/read timeout |
| `SERVER_PORT` | Yes | Spring listening port |
| `LOG_LEVEL` | Yes | Root logging level |
| `APP_LOG_LEVEL` | Yes | Application logging level |
| `LOG_DIRECTORY` | Yes | Directory for daily JSON application logs |
| `LOG_RETENTION_DAYS` | Yes | Number of daily log periods to retain, a positive integer |

Timeouts accept durations such as `500ms` or `5s` and must be at least one millisecond. Supply all variables in the table. Missing or blank values fail startup. An environment postprocessor checks that all eight variables are present and nonblank before the application context is created. Spring validates typed connection and log file settings when binding their configuration, and applies the port and log level settings during startup. Configuration is validated without contacting Node.js.

For Docker deployment, provide environment variables through your deployment configuration and use the internal Node.js service address. Framework logs go to standard output. Named application events are also written as UTF-8 JSON lines to `LOG_DIRECTORY/YYYY-MM/YYYY-MM-DD.log`. Docker Compose and Traefik deployment files are not included yet.

### Running locally

Replace the illustrative address with the actual reachable Node.js URL.

Windows PowerShell:

```powershell
$env:NODE_API_URL = 'http://node-api:3000'
$env:NODE_API_CONNECT_TIMEOUT = '5s'
$env:NODE_API_REQUEST_TIMEOUT = '30s'
$env:SERVER_PORT = '8080'
$env:LOG_LEVEL = 'INFO'
$env:APP_LOG_LEVEL = 'INFO'
$env:LOG_DIRECTORY = './logs/api-spring'
$env:LOG_RETENTION_DAYS = '14'
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
export NODE_API_URL=http://node-api:3000
export NODE_API_CONNECT_TIMEOUT=5s
export NODE_API_REQUEST_TIMEOUT=30s
export SERVER_PORT=8080
export LOG_LEVEL=INFO
export APP_LOG_LEVEL=INFO
export LOG_DIRECTORY=./logs/api-spring
export LOG_RETENTION_DAYS=14
./mvnw spring-boot:run
```

The server starts with the HTTP foundation. Authentication and business routes will be added through their corresponding issues.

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

## Central HTTP Communication

Inject the `ApiRequestHelper` interface and call `request` with an `ApiRequestParams<T>` object. It groups the HTTP method, origin-relative path template, raw path variables, raw query values, explicitly selected headers, optional body and complete response type.

Use `ParameterizedTypeReference.forType(ResponseDto.class)` for a concrete response or `new ParameterizedTypeReference<List<ResponseDto>>() {}` for a parameterized contract. The returned `ResponseEntity<T>` retains HTTP status, application headers and the typed body. `Void` represents a bodyless contract; `byte[]` supports small buffered binary responses.

Path variables and query values are encoded once from raw values, including reserved characters and repeated query parameters. Absolute destinations are rejected. Callers explicitly select headers such as Authorization; caller tokens are not stored globally and incoming cookies are not forwarded automatically. This foundation does not authenticate users or validate tokens.

End-to-end headers such as Data-Version, ETag, Content-Type and Cache-Control are preserved. Hop-by-hop headers, headers nominated by Connection, Host and Content-Length are filtered because the new transport manages framing. Redirects are returned without following them. There are no application-level retries: retrying a mutation after an ambiguous failure can repeat work.

The current typed exchange buffers the selected response, including error payloads. Large file streaming, multipart proxying, resource limits and WebSocket lifecycles belong to their integration issues. The shared helper remains the common boundary for those future changes.

## Errors and Future Localization

`NodeApiRequestHelper.mapError` centralizes upstream error handling and is the extension point for future message localization. It currently preserves the original error bytes without translation or a translation database.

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
    config/
        LogFileConfiguration.java
        LogFileProperties.java
        NodeApiProperties.java
        RequiredEnvironmentVariables.java
    records/
        utils/http/ApiRequestParams.java
        utils/error/ApiErrorResponse.java
    utils/
        HttpHeadersUtils.java
        http/
            ApiRequestHelper.java
            impl/
                NodeApiRequestHelper.java
        error/
            ApiCommunicationException.java
            ApiErrorAttributes.java
            ApiExceptionHandler.java
            UpstreamApiException.java
        logger/
            JsonLogEncoder.java
src/main/resources/
    application.yaml
    META-INF/spring.factories
src/test/java/com/hhrcore/api_spring/
    config/
    records/utils/http/
    utils/
        http/impl/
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
| Authentication & API Proxy | Existing Node.js authentication, bearer tokens and secure HttpOnly cookies |
| Core Service Integration | FTP/SFTP, devices, transfers, WebSockets, API CPanel log access and consumer compatibility |
| Localization & Administration | Spring-owned persistence, languages, translations and administrative features |
| Temporary User Environments | Registration, isolated storage, quotas, expiry and simulated devices |
| Security & Production Readiness | Consolidated regression, performance, recovery and deployment validation |

Security and tests apply from the first implementation. Existing functionality and API CPanel integration must be validated before adding new business features. The shared initiative is **API Ecosystem – Spring Gateway & Web Applications**; this repository implements only the Spring API.
