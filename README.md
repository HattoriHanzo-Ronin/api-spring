# ApiSpring

![Java](https://img.shields.io/badge/Java-25-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)

> **The planned public gateway and extension layer for an existing Node.js API ecosystem, built with Java and Spring Boot.**

ApiSpring is currently at its initial setup stage. The repository contains the Spring Boot application entry point, Maven build configuration, application properties and a context-loading test.

## Why this project?

ApiSpring will connect web and Android clients to the existing internal Node.js services and progressively add Spring-owned capabilities. Node.js retains its business logic and authentication authority. Spring will integrate those services through internal endpoints rather than rewrite them or access their database tables directly.

## Current Capabilities

| Area | Current state |
| --- | --- |
| Application | Spring Boot entry point with component scanning |
| Build | Maven wrapper and Spring Boot packaging plugin |
| Configuration | Application name configured in `application.properties` |
| Testing | Spring context-loading test using JUnit Jupiter |
| Conventions | Java and Spring development guidelines in `ai-context.md` |

HTTP endpoints, authentication, persistence and external integrations have not been implemented. The current dependencies do not include a web starter, so running the application does not start an HTTP server.

## Architecture

The application currently consists of a single entry point:

```text
ApiSpringApplication.main()
    -> SpringApplication.run()
    -> Spring application context
```

The planned request flow is `Controller → Facade → Service`, with services calling Node.js through a shared `ApiRequestHelper` or accessing repositories for Spring-owned data. Facades and services will use interfaces and `Impl` implementations with constructor injection. These components do not exist yet.

The planned deployment exposes Spring through Traefik while Node.js services remain on internal Docker networks. Spring will have its own PostgreSQL persistence for localization, configuration and later demonstration environments.

## Planned Evolution

| Phase | Planned scope |
| --- | --- |
| Architecture & Foundation | Configuration, SLF4J, common HTTP helper and exception handling |
| Authentication & API Proxy | Existing Node.js authentication, bearer tokens and secure HttpOnly cookies |
| Core Service Integration | FTP/SFTP, devices, transfers, WebSockets, log access for API CPanel and client compatibility |
| Localization & Administration | Spring-owned persistence, languages, translations and administrative features |
| Temporary User Environments | Later public registration, isolated storage, quotas, expiry and simulated devices |
| Security & Production Readiness | Consolidated regression, performance, recovery and deployment validation |

Security and tests apply from the first implementation. Existing functionality and API CPanel integration must be validated before new business features begin. Registration and temporary users are excluded from the initial authentication phase.

The intended stack also includes Spring Security, Spring Data JPA, Flyway, Bean Validation, Docker and Docker Compose. Dependencies will be added only as their issues require them. YAML and environment-based configuration are planned; the current configuration remains the properties file shown below.

## Project Documentation

- [Architecture and project plan](docs/architecture.md): ecosystem, responsibilities, integration requirements and delivery sequence
- [Decisions and open questions](docs/decisions.md): accepted direction and choices pending their implementation issues
- [Agent context and coding conventions](ai-context.md): shared instructions for future development sessions

The shared project is **API Ecosystem – Spring Gateway & Web Applications**. This repository implements only the Spring API; related repositories retain their own issues, branches, milestones and pull requests.

## Getting Started

Run the following commands from the repository root.

### Requirements

- JDK 25, available through `JAVA_HOME` or `PATH`.
- Internet access for the first Maven wrapper run and dependency downloads.

The Maven wrapper is included, so a separate Maven installation is not required.

### Configuration

Application configuration lives in `src/main/resources/application.properties`:

```properties
spring.application.name=api-spring
```

No database, external services or application secrets are required by the current code.

### Running locally

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

This initializes the Spring context. There is currently no HTTP port or API URL to open, and no server workload to keep the application running.

### Building

On Linux or macOS:

```bash
./mvnw clean package
java -jar target/api-spring-0.0.1-SNAPSHOT.jar
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
java -jar target/api-spring-0.0.1-SNAPSHOT.jar
```

The `package` phase runs the tests and produces the executable JAR under `target/`. The artifact name follows the version declared in `pom.xml`.

### Testing

On Linux or macOS:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

The current `ApiSpringApplicationTests.contextLoads()` test checks that the Spring application context can load. Add focused unit tests and integration tests as behavior is introduced.

## Project Structure

```text
.mvn/
    wrapper/
        maven-wrapper.properties
src/
    main/
        java/com/hhrcore/api_spring/
            ApiSpringApplication.java
        resources/
            application.properties
    test/
        java/com/hhrcore/api_spring/
            ApiSpringApplicationTests.java
AGENTS.md
CLAUDE.md
ai-context.md
mvnw
mvnw.cmd
pom.xml
README.md
```

Production and test packages share the `com.hhrcore.api_spring` base package. Maven writes generated build output to `target/`.

## Design Principles

- Keep responsibilities clear and methods readable.
- Prefer simple solutions over premature abstractions.
- Encapsulate internal state and preserve explicit public contracts.
- Use constructor injection for required Spring dependencies.
- Test behavior with checks proportionate to each change.
- Introduce layers and dependencies when the application needs them.

Read [ai-context.md](ai-context.md) before contributing changes. `AGENTS.md` and `CLAUDE.md` direct coding assistants to that shared context.

## Status

**Initial development: documentation and planning.** The Spring Boot skeleton is present. Gateway behavior, authentication proxying, service integrations and Spring-owned features are planned and await their corresponding issues. No feature implementation is authorized by the roadmap alone.

