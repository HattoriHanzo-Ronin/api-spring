# Project context

## Mandatory application of the context

* Before modifying code, read this entire document and turn its applicable rules into a concrete check for the requested scope
* Before considering a review complete, systematically check the entire scope against every applicable rule and correct every violation found
* Do not claim that a file, change, or project complies with this context without having run those proportionate checks and validations
* If a rule cannot be applied due to a contract, technical limitation, or explicit decision, report the exception and its reason before closing the work
* Do not expand the scope or alter unrequested contracts or behavior; if an additional change is necessary, identify it and request confirmation before applying it

## Project scope and confirmed Java adaptations

* This context is adapted from api-node-express by changing language-specific mechanisms, not by replacing its architecture or conventions
* Follow the user's prescribed way of working; do not substitute your own preferred architecture, style or conventions. If a rule is ambiguous, conflicting or technically incompatible, ask before choosing an alternative
* The user explicitly confirmed the Default prefix, repositories instead of models for Spring Data JPA/Hibernate, and Java/Maven test locations
* Every class with injected dependencies must expose an interface and consumers must depend on that interface; controllers retain the explicit interface exception below
* Keep environment bindings and shared configuration in `config`. Use records for parameter objects, responses, and other data carriers. Keep them in `records`, grouped by the responsibility that owns them
* Place utility behavior outside MVC under `utils`. Pure utility classes go directly in `utils`
* Keep every utility interface together with all of its concrete implementations under one responsibility package. Place the interface at the root of that package and all of its implementations in its `impl/` subpackage. If that responsibility is the only one in the family, the family package itself can serve as the responsibility package. When the family contains other utilities, give the interface and its implementations a dedicated subpackage. Standalone classes can share the family root only when they serve the same responsibility. Group classes with different responsibilities into their own packages, even when they have no interface
* Do not create standalone architectural folders for infrastructure concerns merely because they are common in other Spring projects; apply the utils placement rule and ask when ownership is unclear
* For utility components outside MVC, preserve responsibility-specific implementation names; do not add Default or Impl mechanically where the original convention does not prescribe them
* Read docs/architecture.md and docs/decisions.md for project planning, and the current issue and upstream contract when relevant. Earlier planning conventions that conflict with the user's confirmed decisions do not override this context
* Spring is the planned public gateway and extension layer for the existing Node.js ecosystem; Node.js remains the authority for authentication and its existing business data
* Access Node.js-owned data through its internal API, never directly through its database tables. Repositories persist only Spring-owned data
* Centralize Spring-to-Node HTTP communication in utils/http; do not introduce independent per-service HTTP clients or translations before the corresponding authorized issue
* The current foundation includes Spring MVC, YAML configuration, ApiRequestHelper with RestApiRequestHelper, centralized exception advice and SLF4J logging. The gateway forwards the existing public Node HTTP resources and event sockets for native and browser clients. Spring-owned persistence and new business functionality remain planned
* Use pom.xml as the source of truth for Java, Spring Boot and Maven dependencies; do not introduce dependencies, empty classes or packages in anticipation of future issues
* Production sources belong in src/main/java beneath com.hhrcore.api_spring, and application resources in src/main/resources; package names and files must follow Java's type and package requirements
* Preserve public contracts, HTTP behavior and serialization when translating language mechanisms; ask before making any change that exceeds a necessary Java adaptation

## Implemented foundation

* Inject utils/http/request/ApiRequestHelper; its RestApiRequestHelper implementation lives in utils/http/request/impl and uses two RestClient configurations backed by a shared JDK transport. Regular requests use the request deadline. FTP entry transfers and whitelist mutations keep the connection timeout without the regular request deadline
* `records/utils/http/ApiRequestParams` groups the complete request contract and response type. Pass raw path/query values, explicitly selected headers and the full expected response type
* The Spring entry point composes the shared RestClient/JDK transport and helper through constructor injection; connection settings belong to `config/NodeApiProperties`
* Keep exceptions and exception advice under `utils/error`. The Spring error response data contract belongs in `records/utils/error`. `HttpHeadersUtils` is pure and belongs directly in `utils`
* RestApiRequestHelper.mapError handles typed authentication errors. The streaming proxy relays upstream error bodies directly. Preserve upstream error status, application headers and body; do not duplicate Node.js logs or implement translations prematurely
* Use the typed HTTP exchange for authentication and the streaming exchange for public resources. Preserve raw query and content, multipart boundaries, binary streams and upstream response metadata. Do not buffer whole transfers
* YAML binds NODE_API_URL, ROUTER_CPANEL_URL, NODE_API_CONNECT_TIMEOUT, NODE_API_REQUEST_TIMEOUT, SERVER_PORT, LOG_LEVEL and APP_LOG_LEVEL. The foundation and authentication settings declared in application.yaml are required and must be nonblank. Do not define fallback values for required environment variables. Timeouts must be positive
* Logback persists named application events as UTF-8 JSON lines using the shared log schema under LOG_DIRECTORY/YYYY-MM/YYYY-MM-DD.log in UTC. Require LOG_DIRECTORY and a positive LOG_RETENTION_DAYS without defaults. Keep framework lifecycle logs on the console
* Default public error messages generated by Spring are written in Spanish. Preserve messages received from Node.js and keep diagnostic logs in English
* Upstream errors are not logged again; Spring-owned failures log diagnostic types and stack frames without raw exception messages or request credentials

## Authentication proxy

* Use the Controller → Facade → Service flow and the shared HTTP helper for every Node.js authentication request. Node.js owns validation, token issuance, authorization, refresh and revocation
* Keep the Node bearer contract on /auth and /auth/refresh. Use /auth/web for the browser cookie contract with CSRF checks on mutations and exact configured CORS origins
* Preserve upstream authentication errors and user information. Return credentials in secure HttpOnly cookies for web clients, and only the user in the web session JSON

## Client API proxy

* Give each Node.js resource its own controller, facade and service with named operations. Keep transport reuse in ApiRequestHelper and servlet stream adaptation in ServletProxyExchange
* Use the public allowlist in NodeRoutes and keep Node as the authority for resource permissions, storage, operation state and events
* Forward public resources through the existing helper, with no multipart parsing in Spring. Preserve the client-facing Node contract and keep the thumbnail generator media route private
* Use the dedicated WebSocket bridge for /events/{id}. Preserve native subscription frames, forward Node events and lifecycle, and supply cookie credentials only to browser subscriptions that omit a token
* Publish Router CPanel through its own controller, facade and service. Route the allowlisted viewer, noVNC and VNC paths to ROUTER_CPANEL_URL. Preserve both the /router-cpanel prefix and the root paths used by the viewer. Keep /devices control operations on Node, keep the panel /sessions endpoints private and pass viewer tokens unchanged without logging their URLs. Relay panel SSE using the shared HTTP helper without the regular request deadline. Send SSE keep-alive comments between events to detect idle client disconnects and close the upstream subscription
* Keep registration, Spring log aggregation and new business features outside the compatibility phase. The owner performs File Explorer and MAC Filter acceptance testing

## Code conventions

* Use descriptive and consistent names
* Prioritize readability over complexity
* Prioritize simple solutions over premature optimization
* Keep methods small whenever reasonable
* Extract repeated logic only when it provides real value
* Do not create layers, helpers, or abstractions that only add noise
* Avoid code duplication

## Naming conventions for injectable implementations

* Controllers do not use interfaces or an `impl/` package; keep their responsibility names and declare their HTTP handlers in the concrete controller.
* Injectable facade, service, repository, and mapper contracts retain their responsibility names: `UsersFacade`, `UsersService`, `UsersRepository`, and `UsersMapper`.
* Persistence interfaces belong directly in `repositories/`, replacing the original models layer as explicitly agreed for Spring Data JPA and Hibernate. Use the framework-provided implementations when appropriate; do not create manual SQL implementations or empty implementation packages merely to reproduce the Node.js persistence mechanism.
* Handwritten concrete facade, service, repository, and mapper classes in `impl/` use the `Default` prefix: `DefaultUsersFacade`, `DefaultUsersService`, `DefaultUsersRepository`, and `DefaultUsersMapper`. Spring-generated repository implementations do not require a handwritten Default class.
* Outside MVC, name implementations for their concrete responsibility; do not apply an `Impl` suffix by default.
* Reserve the `Utils` suffix for pure utility classes.
* Place pure utility classes directly in `src/main/java/com/hhrcore/api_spring/utils/`, with their tests directly in the corresponding `src/test/java/com/hhrcore/api_spring/utils/` directory.
* The `impl/` directory identifies concrete implementations, but does not require an `Impl` suffix.
* Use Java packages and type declarations instead of module exports; public top-level types belong in files matching their names.
* Java has no export declarations for individual types or constants; control access through Java visibility modifiers.
* Avoid unnecessary abstractions
* Maintain the project's compact style
* If it fits on one line and remains readable, keep it inline
* When a Java lambda spans more than one line, use a block body with braces and an explicit return when it must return a value; this does not require replacing ordinary methods or loops with lambdas
* Do not write inline `if` statements; always use a block with braces
* Keep method bodies with code on separate lines inside braces, even when they contain only one statement
* Preserve intentional `value == null` and `value != null` checks. Java has no undefined value; use value equality rather than reference equality when comparing object contents
* Allow simple `if/else` statements when they clearly express two paths, and shallow nesting when it keeps the code clear
* Avoid `else if` chains and deeply nested `if` trees. Prefer early returns, independent conditions, or `continue` when they simplify the code; do not flatten conditions at the cost of readability or added complexity
* Use `switch` when it more clearly represents several discrete cases
* If more code continues in the same block after an `if` block, add a blank line
* Declare each Java variable separately; do not group multiple declarations in the same statement
* Name constants in uppercase with words separated by underscores, including reusable local regexes
* Name static class fields in uppercase with words separated by underscores, preserving the original convention
* Keep global constants, or those that may be needed globally, such as environment variables, in configuration files
* Keep constants that are only consumed by a class or belong to its responsibility as private static final fields of that class
* Java has no top-level module constants: declare class constants at the beginning of the class, before other fields, constructors and methods. Separate imports from the class with a blank line, keep constants sharing a responsibility together, and separate semantic groups with a blank line
* Declare extracted values and constants in the narrowest scope possible; if only one method consumes them, obtain them inside that method. If several methods use the same values, decide whether their shared use justifies class scope
* Do not add unnecessary line breaks
* Do not add comments to explain obvious code
* Do not split strings or expressions only for style if the line is readable and does not clearly exceed the horizontal limit
* Java has no general object destructuring: in methods, lambdas and iterators, obtain the needed values through the existing accessors when the full object is not needed; when retaining the object, use a descriptive name instead of it
* Do not create intermediate variables only to satisfy style tools when direct access or a clear local declaration expresses the operation
* Do not add unreachable returns after a throw. If Java cannot infer that a helper always throws, express the throwing contract correctly rather than fabricate a return value
* When consuming a grouped configuration constant, access its value directly if it is only used once
* When multiple configuration values or the same value are needed repeatedly, group the needed local accesses in the same scope; Java has no object destructuring syntax
* Group related extracted configuration values together instead of scattering their declarations throughout a method
* For nested configuration, keep related accesses together using the existing Java accessors; do not introduce artificial nested objects merely to imitate TypeScript destructuring
* Prefer retaining the original property name for extracted values; use a descriptive alias only if it avoids confusion
* Do not unnecessarily rename extracted property values; keep the original name unless a descriptive alias prevents real confusion
* Declare validation regexes inline when used only once; keep a named constant when reused within the same validation responsibility
* Reference other static fields and methods through the class name, never through an instance; Java static members have no instance this context
* Helpers used only by one class become private methods of that class unless doing so breaks a contract or creates a technical conflict; do not expose helpers without a consumer that requires them
* Preserve typed arrays, collections and structures in mappings when other components need to filter them; convert them to text only in the final presentation layer
* Service and facade methods that receive parameters must group them in a typed parameter object to allow their contract to be extended; use a Java class or record matching the contract, even for an initially small parameter set
* Methods in other layers that receive parameters and may grow should also group them in an object
* Methods that do not need any parameters must not declare or receive an empty object, and must not introduce an empty parameter type solely to satisfy the object-parameter convention
* Group controller HTTP handlers by HTTP method and separate each group with a blank line. Keep filter and interceptor registrations in their own configuration group; Java/Spring does not use Express use registrations

## Encapsulation and property access

Apply the principles of object-oriented programming encapsulation consistently, using Java fields, methods and visibility modifiers without changing the established architecture.

### 1. Internal class state

* Declare internal properties as `private` by default.
* Use `protected` when child classes need to access the state or extend its behavior.
* Avoid exposing internal properties directly through public fields.
* Keep state control within the responsible class.
* Separate the constructor from class properties with a blank line.

### 2. Getters and setters

* Expose encapsulated class state through explicit Java getters (`getX()` or `isX()`) only when external access is needed. Keep fields private by default and access them through the public contract from consumers.
* Implement explicit Java setters (`setX(...)`) only when external modification is part of the public contract.
* Do not indiscriminately generate getters and setters for every property.
* Use Java getters and setters (`getX()`, `isX()` and `setX()`) for simple property access; Java has no TypeScript get/set accessor syntax.
* Always declare getters and setters at the end of the public section of the class, immediately before private methods.
* Use specific methods when a modification represents a business operation or involves significant side effects.
* Do not allow external modification of properties that should only be read.

### 3. DTOs and data contracts

* DTOs defined as classes must follow the same encapsulation principles as other classes.
* Declare their properties as `private` or `protected`, according to inheritance needs.
* Expose their values through getters and allow modifications through setters when appropriate.
* Use getters only for read-only properties.
* Avoid unnecessary setters in immutable DTOs.
* For immutable data-only structures represented by Java records, use the generated component accessors without artificial getters or setters. This does not relax encapsulation for DTO classes or justify converting existing contracts mechanically.
* Maintain the property names and types established in public contracts.
* Ensure that introducing getters and setters does not alter DTO serialization or deserialization.
* When a DTO must be converted to JSON, ensure its properties are correctly included, using an appropriate serialization mechanism when necessary.

### 4. Interfaces and inheritance

* Interfaces must define public contracts without exposing internal implementation details.
* Do not bind an interface or its public data types to an implementation-specific package or technology; use a generic parameter when the implementation determines the type, as with token providers and socket gateways.
* Interfaces that describe class behavior expose methods only. Declare read access through explicit getters such as `getRevision()` and setters only when modification is part of the contract.
* Use records or encapsulated data classes for data, DTOs, configuration, state and dependency groups. Records expose generated component accessors. Data classes expose getters and only the setters their contracts require. Use final fields for immutable state; Java interfaces do not declare instance properties.
* Do not include `private` or `protected` members in interfaces.
* Child classes should preferably use the available getters, setters, or methods, avoiding direct manipulation of inherited properties when controlled access exists.
* Use `protected` only when inheritance justifies it.

### 5. Compatibility and refactoring

* Maintain existing public contracts whenever possible.
* Use Java getters when they improve encapsulation, after checking the effect on existing callers and serialization contracts.
* Do not modify public contracts for aesthetic reasons alone.
* Review compatibility before replacing public properties with getters or setters.
* Consider serialization, reflection and property discovery, mutability, and runtime behavior.
* Avoid refactorings that add complexity without genuinely improving the architecture.

### 6. Access modifiers

* Declare public visibility explicitly where the Java contract requires it; omitted visibility is package-private, not public. Interface methods retain their implicit public contract.
* Explicitly declare `private` and `protected` when appropriate.
* Use Java private fields for internal state; ECMAScript # fields have no Java equivalent syntax.
* Do not use `protected` indiscriminately if a property can remain `private`.

### General principle

**Encapsulate the state and behavior of classes while maintaining clear and stable public contracts.**

Encapsulation must also apply to DTOs defined as classes, without imposing artificial accessors on constants or record-based data structures that do not require additional object-oriented behavior.

Prioritize architectural consistency, maintainability, and compatibility over the mechanical generation of getters and setters.

## Typing and Javadoc

* Use Java enums for closed sets of named values and preserve their established external representations

* Define each data type under the entity that owns its data, even when another entity needs it before the owning entity is migrated; add only the types needed at that stage and complete the rest when that entity is migrated

* Reuse dependency contracts already defined under the corresponding responsibility in `records`; Java classes, interfaces and records replace TypeScript type aliases. Do not redeclare equivalent dependency types in implementations
* When a class receives more than one dependency, store them as a single object using its existing dependency type, represented by a Java class or record. Assemble that object at the composition point; do not silently replace this convention with unrelated constructor fields
* When a class receives one dependency, declare its field using the interface type already established by the dependency contract; Java has no indexed property-type syntax
* Use generic types only when the contract must preserve a caller-defined type, defer an implementation-specific dependency to the implementation, or model a genuinely variable result
* Do not introduce a generic when a concrete application-owned type expresses the complete contract
* When a method supports a fixed set of input and output types, prefer concrete overloads that preserve each input-to-output relationship over introducing a generic; for example, a mapper can overload its method for each supported model and mapped result
* Implementations must reuse the parameter and data-contract types declared for their public interface; do not recreate equivalent types locally
* Model actual control flow and contracts with precise Java types and checked conditions; do not use casts or assumed non-null values as a substitute for correct typing
* Use a cast only when existing flow or a verified contract guarantees its validity but Java cannot express or infer that guarantee; casts must not invent a guarantee or replace necessary validation
* When an error class is available, prefer checking the error with `instanceof` in the condition before accessing its properties rather than casting it without a check
* Java requires explicit return types on both contracts and implementations. Reuse the contract types and use @Override; do not infer a different contract from implementation details
* Java has no non-null assertion operator. After validation that guarantees an exception for null, preserve that validated value and control flow; do not replace it with a fabricated fallback value
* Use the most specific available type that respects the complete contract of the parameter
* Typing and Javadoc must reflect the complete contract received by the method, not only the properties it uses internally
* If a parameter receives a complete object, preserve and reference its complete type; do not replace it with a partial type, a reduced inline object, or the type of a used property
* For example, a parameter object containing authUser must retain the complete authenticated user type even if the method only uses its username; do not replace the user contract with String or a reduced DTO
* Before documenting a parameter, check its contract and existing types; do not infer or redefine the contract from local use
* Avoid generic types when a more precise alternative exists
* Document base types such as `ApiResponse` and `ApiErrorResponse`
* Document shared data types whose purpose is not obvious
* Do not document CRUD DTOs, such as `LoginRequest`, `UserResponse`, or `UpdateDeviceRequest`
* Behavior interfaces implemented by classes always require a multiline declaration header with a brief responsibility description and `@author HattoriHanzo-Ronin`, even when their name explains their purpose
* Data-only records and classes, including DTOs, configuration, state and dependencies, do not require class-style headers or `@author`. Add brief documentation only when their purpose needs explanation or a base type is explicitly required to be documented
* Do not add descriptions that merely call params an intermediate object; document the actual contract and meaningful fields
* Java @param tags refer to actual declared parameters, not dotted property names. For grouped parameter objects, document id, data and other meaningful fields in the parameter type contract and reference that type from the method instead of inventing @param params.id tags
* Do not add @return to void methods or constructors
* Maintain consistency throughout the project

## Documentation

### Classes

* All public classes with behavior must be documented and include `@author HattoriHanzo-Ronin`
* Behavior interfaces implemented by classes use the same multiline declaration header as classes, with a brief responsibility description and `@author HattoriHanzo-Ronin`. Keep method contract documentation on the interface
* Data-only records and classes follow the data documentation rules above. Brief documentation of a data declaration does not require `@author`
* The description must be brief and direct
* Do not use a period at the end of descriptions

Example:

```java
/**
 * Devices manager
 *
 * @author HattoriHanzo-Ronin
 */
```

### Implementation classes

* Keep Javadoc only on the class declaration in concrete implementations. Place public contract Javadoc on the interface or abstract declaration. Java interfaces are implemented nominally; do not invent structural interface conformance for static utility methods

### Public methods

* Document public methods at their contract declaration, or on the class method when it defines its own contract outside a concrete implementation
* Do not document controller handlers; their HTTP input/output contract is expressed by the Spring handler signatures, mappings and data contracts
* Descriptions must be short and focused on the method's responsibility
* Use `Returns`, `Creates`, `Updates`, `Deletes`, `Inserts` as appropriate
* Do not overexplain internal operation

Example:

```java
/**
 * Returns a device by its identifier
 *
 * @param params Device lookup parameters, including the identifier
 * @return Device
 */
```

### Private methods

* Outside concrete implementations, document only when:

  * The name does not clearly explain its behavior
  * They contain relevant logic
  * They perform complex transformations
  * Their operation is not obvious at a glance

* Do not document obvious private helpers

## Logging

* Follow the complete operation and error flow before choosing where to log; record each failure once at the layer that knows its original cause and has the information needed to diagnose it
* Do not log the same failure again when another layer transforms or propagates it; log a separate event only when it describes a distinct outcome, such as a failed rollback, and include all resources that could not be restored
* Log relevant identifiers and operation context available at the responsible layer, such as the user, session, transfer, router, device MAC, whitelist key, and affected routers when applicable; do not introduce dependencies or catch blocks solely to obtain unnecessary context
* Use error, warning, and information levels according to the outcome and its operational value; do not treat expected cancellations or ordinary validation failures as unexpected errors or generate noise from routine activity
* Keep log messages and text context in English, keep context as readable text, and preserve diagnostic details needed to identify the original failure without exposing credentials or tokens
* Separate context fields with newline characters when constructing the text so each field can be displayed on its own line; preserve commas within field values
* Do not hide identifiers such as MAC addresses or whitelist keys; verify the actual output written by the logger, including sanitization and truncation, rather than assuming that the supplied context is preserved
* When log events are intended for metrics, ensure their meaning and placement do not count the same operation failure more than once
* Measure duration for completed operations when it helps assess performance, especially long-running work; include the total size for completed transfers when available, and make clear whether duration includes preparation, waiting, or pauses
* Record completion and its measurements only when the complete operation has actually succeeded, not for individual internal steps, cancelled work, failed work, or operations without a completion signal; account for retries, resumed transfers, and concurrent work to avoid duplicate or misleading metrics
* For sampled resource peaks, state whether consumption belongs to a process, session, or shared container, record the sampling period and relevant concurrent workload, and report unavailable data as unavailable rather than zero

## Testing

* Keep tests outside production sources, under `src/test/java`, following the explicitly agreed Java/Maven convention; test resources belong in `src/test/resources`
* Replicate the production package structure under `src/test/java`; for example, `src/main/java/com/hhrcore/api_spring/utils` corresponds to `src/test/java/com/hhrcore/api_spring/utils`
* Test behavior, not implementations
* Avoid duplicate tests
* Prioritize cases that provide real value
* Keep tests compact
* Do not add unnecessary blank lines
* Keep inline whenever readable

## Design decisions

* Prioritize clarity over micro-optimizations
* When several valid solutions exist, choose the simplest one that is consistent with the existing architecture
* Do not mix responsibilities
* Respect the existing architecture and placement of each responsibility before creating new files
* Do not rethink the architecture unless there is a real problem
* Use Spring composition/configuration as the Java equivalent of server-postgres: construct and inject dependencies with shared state or configuration through constructors. For stateless pure utility methods use the class directly; when construction needs data available only to the consumer, preserve that construction requirement instead of sharing inappropriate singleton state
* Apply protection to the specific Spring routes that require it and preserve the route-not-found contract, so a nonexistent route responds with 404 before an authentication error. Spring handler/security ordering must preserve that behavior rather than copy Express registration syntax

## Expected way of working

* Do not create commits unless the user explicitly requests them
* Commit changes to `ai-context.md` and `README.md` together in a documentation commit separate from code changes
* When commits are requested, separate dependency updates, implementation, tests, and documentation according to their responsibility
* Strictly limit changes to the requested scope; do not modify, fix, or refactor files or code that the user has not asked to touch
* If refactoring is requested, generate the refactored code directly
* Do not respond with plans when the result can be delivered
* Do not propose alternatives unless there is a real decision to make
* If context is missing, request all necessary context at once
* If something cannot be done, say so clearly and immediately
* Maintain decisions already made in the project
* Every excluded file or directory must remain excluded, whether or not it is included in `.gitignore`
* Do not add, track, commit, remove, or reveal excluded files; their changes are kept locally only
