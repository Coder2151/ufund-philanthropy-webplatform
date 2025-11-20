---
geometry: margin=1in
---
# PROJECT Design Documentation



## Team Information
* Team name: GENIE
* Team members
  * Aarush Shetty
  * Alan Wheeler
  * RG Stracks
  * CJ Refsnider

## Executive Summary

This is a summary of the project.

### Purpose


The U-Fund web application is designed to connect helpers—users who wish to financially support local needs—with U-Fund Managers, who oversee and manage those needs. The primary goal is to simplify the process of viewing, funding, and managing charitable needs through an intuitive online platform.

The application’s most important user groups are:

Helpers, who browse and fund needs.

U-Fund Managers, who create, edit, and maintain records of needs.

Through this system, users can easily view available needs, add them to a funding basket, and complete funding transactions, while managers maintain the data for these needs through an administrative interface.

### Glossary and Acronyms


| Term | Definition |
|------|------------|
| SPA | Single Page Application — the Angular frontend served to the browser. |
| DAO | Data Access Object — file-backed classes that read/write JSON (`NeedFileDAO`, `BasketFileDAO`). |
| MVP | Minimum Viable Product — the minimal feature set for the semester (file persistence, stateless auth). |
| Helper | Non-admin user who browses needs and funds items (frontend role). |
| Manager | Admin user (username `admin`) who manages needs. |
| DTO | Data Transfer Object — model classes used to serialize/deserialize JSON between tiers. |
| CORS | Cross-Origin Resource Sharing — enabled in `WebConfig` to allow the dev SPA to call the API. |


## Requirements

This section describes the features of the application.



### Definition of MVP

The Minimum Viable Product (MVP) for the U-Fund application provides a working prototype that allows both Helpers and U-Fund Managers to perform their basic roles. The MVP includes minimal authentication, needs management, and persistent data storage through file I/O rather than a database.

The MVP ensures that:

Users can log in and out (as a Helper or Manager).

Helpers can view and fund needs.

Managers can create and maintain need data.

All changes persist between sessions through saved files.

### MVP Features

1. Minimal Authentication

Simple login system with minimal credential handling.

U-Fund Manager logs in using the reserved username admin.

Any other username is treated as a Helper.

System behavior changes based on user type (Helper or Manager).

Full credential management and session control are not required at this stage.

2. Helper Functionality

View a complete list of needs.

Search for specific needs by name or category.

Add or remove needs from a personal funding basket.

Check out and fund all needs currently in their basket.

3. Needs Management (U-Fund Manager)

Add, remove, or edit needs within the needs cupboard.

Manage the master list of available needs.

Cannot view or access any helper’s funding basket.

4. Data Persistence

All data must persist through file storage.

When a user logs out and logs back in, they will see updates made by previous users.

File I/O replaces database usage for this semester to maintain simplicity.

### Enhancements
> Sprint 4 Enhancements For the final sprint, the team focused on enriching the domain model to drive user engagement and allow for more complex funding scenarios.

Need Prioritization & Deadlines:

Feature: We extended the Need entity to include a needByDate (deadline) and a priority level (Low, Medium, High).

Impact: This allows the "Search" functionality to filter and sort needs by urgency. Helpers can now identify and fund "High Priority" items or items expiring soon, increasing the likelihood of urgent needs being met.

Need Bundles:

Feature: We introduced the concept of "Bundles," allowing multiple related needs to be grouped together as a single funding unit.

Impact: This improves the Helper experience by allowing them to fund a comprehensive goal (e.g., a "Back to School Bundle" containing a backpack, pencils, and notebooks) with a single click, rather than searching for individual items.


## Application Domain

This section describes the application domain.

![Domain Model](domainAnalysisTeam.png)

The U-Fund domain centers on three primary entities: Needs, Bundles, and Baskets.

A Need represents a charitable item or cause. In Sprint 4, the domain was expanded to include Priority (Low/Medium/High) and Need-By Date, allowing for better organization of urgent items.

A Bundle represents a logical grouping of multiple related Needs (e.g., a "Classroom Starter Pack"), allowing Helpers to fund a collection of items simultaneously.

A Basket represents a Helper's temporary collection of needs or bundles they intend to fund. It links a specific user (Helper) to a set of items. When a Helper checks out, the system updates the central inventory in real-time.


## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers model shows a high-level view of the webapp's architecture. 
**NOTE**: detailed diagrams are required in later sections of this document.


![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application, is built using the Model–View–ViewModel (MVVM) architecture pattern. 

The Model stores the application data objects including any functionality to provide persistance. 

The View is the client-side SPA built with Angular utilizing HTML, CSS and TypeScript. The ViewModel provides RESTful APIs to the client (View) as well as any logic required to manipulate the data objects from the Model.

Both the ViewModel and Model are built using Java and Spring Framework. Details of the components within these tiers are supplied below.


### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.


Sprint 4 Interface Overview The user interface has evolved into a polished dashboard. Below are the current views for the Helper flow.

Figure 1: Helper Dashboard
![Helper Dashboard](INSERT_SCREENSHOT_OF_YOUR_NEEDS_LIST_SEARCH_PAGE_HERE)

Figure 2: Shopping Basket
![Shopping Basket](INSERT_SCREENSHOT_OF_YOUR_BASKET_PAGE_HERE)

### 



### View Tier
The View Tier is implemented as a Single Page Application (SPA) using Angular. It serves as the primary interface for both Helpers and Managers, dynamically adjusting its layout and available actions based on the logged-in user's role.

The application starts at the `LoginComponent`, where users authenticate. The `AuthService` manages the user's identity and state. Upon successful login, the router directs the user to their dashboard: `NeedsComponent` for Helpers or `AdminComponent` for Managers.

For Helpers, the `NeedsComponent` displays the catalog of charitable needs. Users can search and filter this list. Clicking on a need opens the `NeedDetailComponent`, providing more information and an "Add to Basket" action. The `BasketComponent` allows Helpers to review their selected items, adjust quantities, and proceed to checkout.

For Managers, the `AdminComponent` provides a table view of all needs with controls to create, edit, or delete entries. These actions communicate directly with the backend API to update the persistent data.

All components rely on shared services (`NeedService`, `BasketService`) to handle HTTP communication with the backend, ensuring a clean separation between UI logic and data retrieval.
**Diagram 1: Helper Searching for Needs**
![Sequence Diagram: Helper Searching for Needs](Searching_For_Need.png)
*This diagram illustrates the flow when a Helper searches for a need by name, showing the interaction from the Angular View down to the File DAO.*

**Diagram 2: Helper Checkout Flow**
![Sequence Diagram: Helper Checkout Flow](Checkout_Flow.png)



These show the end-to-end interactions between Angular components/services and Spring Boot controllers/services for the key Sprint 1/2 flows.



### ViewModel Tier

### Sprint 1 — ViewModel implementation

The server-side REST API required for the Sprint 1 demo is implemented in the `cupboard.controller` package. Below is a concise endpoint reference capturing the current implementation and simple access rules used for the MVP.

| Method | URL | Purpose | Auth/Notes |
|---|---:|---|---|
| POST | /api/auth/login | Login with username; returns JSON {username, role} | none (stateless) |
| POST | /api/auth/logout | Logout (no server state) | none |
| GET | /api/auth/me | Return inferred identity from `X-User` header | none |
| GET | /api/needs | List all needs | none |
| GET | /api/needs/{name} | Get need by name | none |
| GET | /api/needs/search?q= | Search needs by partial name | none |
| POST | /api/needs | Create a need | manager only (`X-User: admin`) |
| PUT | /api/needs/{name} | Update a need | manager only (`X-User: admin`) |
| DELETE | /api/needs/{name} | Delete a need | manager only (`X-User: admin`) |
| GET | /api/basket | Get current user's basket | helpers only (requests from `admin` are forbidden) |
| POST | /api/basket/{name}?qty= | Add item to basket (qty optional) | helpers only |
| DELETE | /api/basket/{name}?qty= | Remove item or quantity from basket | helpers only |
| POST | /api/basket/checkout | Checkout: deduct stock and clear basket | helpers only |

Design notes (Sprint 1):
- The acting user identity is supplied by the client in the `X-User` request header. Controllers use that header to grant or deny manager-only operations (the `admin` username is treated as manager).
- `WebConfig` in the application enables CORS so the Angular SPA (View) can call these APIs from the development server.


> 
![Replace with your ViewModel Tier class diagram 1, etc.](model-placeholder.png)

Class diagram (VM/Model minimal): see `docs/diagrams/vm-model-class.puml`.

### Model Tier

### Sprint 1 — Persistence configuration and behavior

Persistence in the Sprint 1 MVP is file-based JSON using the DAO classes in `cupboard.persistence`:

- `NeedFileDAO` — reads and writes the list of `Need` objects to a JSON file. The file path is configurable via the Spring property `files.needs` and defaults to `data/needs.json`.
- `BasketFileDAO` — reads and writes the list of `Basket` objects to a JSON file. The file path is configurable via the Spring property `files.baskets` and defaults to `data/baskets.json`.

DAO behavior (Sprint 1):
- On startup the DAOs load the entire JSON file into memory (the services materialize maps/lists from these values).
- On each mutation the DAOs write the entire list to disk (simple snapshot persistence). This keeps the persistence layer clear and easy to reason about for the MVP but is not optimized for large data or concurrent updates.


> 
![Replace with your Model Tier class diagram 1, etc.](model-placeholder.png)

## OO Design Principles



Sprint 2 — additional OO design principles considered

- Low coupling & testability: Services and DAOs are injected via constructors which allows unit tests to mock dependencies (see Mockito usage in tests under `ufund-api/src/test`).
- Principle of Least Knowledge (Law of Demeter): Controllers delegate business logic to services rather than performing logic inline; this keeps HTTP concerns separate from domain logic and reduces coupling.
- Single Responsibility: DAOs handle file I/O only; services encapsulate business rules; controllers handle HTTP and minor authorization checks.

These principles are reflected in the code structure: constructor-based DI in controllers and services, small focused DAO classes (`NeedFileDAO`, `BasketFileDAO`), and services (`NeedService`, `BasketService`) containing the business rules.

Sprint 4 — Final OO Design Review

1. Single Responsibility Principle (SRP):
   We adhered to SRP by ensuring that each class has a distinct purpose. For example, `NeedController` handles only HTTP requests and response formatting, while `NeedService` contains the business logic for validating and processing needs. The `NeedFileDAO` is solely responsible for reading and writing to the JSON file. This separation made the code easier to test and maintain.

2. Dependency Injection (DI):
   We used Spring's Dependency Injection to manage component dependencies. Instead of classes instantiating their own dependencies (e.g., a Controller creating a new Service), they are injected via constructors. This allowed us to easily swap out real implementations for mock objects during unit testing (e.g., injecting a mock `NeedDAO` into `NeedServiceTest`).

3. Open/Closed Principle:
   Our architecture allows for extension without modification. For instance, if we wanted to switch from file-based persistence to a SQL database, we could create a new implementation of the `NeedDAO` interface (e.g., `NeedSqlDAO`) without changing the `NeedService` or `NeedController` code. The system is open for extension (new storage types) but closed for modification (core logic remains untouched).

4. Law of Demeter (Principle of Least Knowledge):
   We minimized coupling by ensuring classes only talk to their immediate friends. The `NeedController` speaks only to the `NeedService`, never directly to the `NeedDAO`. This layering ensures that changes in the data access layer do not ripple up to the presentation layer, making the system more robust and easier to refactor.

## Static Code Analysis/Future Design Improvements
![Static Code Analysis](image.png)
![Before and After of code alterations of static code issues Image 1](image-1.png)
![Before and After of code alterations of static code issues Image 2](image-2.png)
![Before and After of code alterations of static code issues Image 3](image-3.png)
1. Naming Conventions (Java): Instance variables in test classes (e.g., TEST_PATH) were named using UPPER_SNAKE_CASE, which is reserved for static final constants, instead of the standard camelCase.
2. Unused Exceptions (Java): Several test methods declared throws IOException in their signature, but the exception was never actually thrown by the code within the method body.
3. Empty Code Blocks (Java): catch blocks in test setup methods were left completely empty, which is considered a "code smell" as it silently swallows errors without explanation.
4. Accessibility (HTML/Angular): Interactive list items in the UI had mouse click handlers but lacked keyboard support (tabindex, keydown events, and AR)

1. Database Integration:
   Migrate from file-based JSON storage to a relational database (e.g., PostgreSQL or H2). This would improve data integrity, support concurrent transactions, and allow for more complex queries (e.g., filtering needs by multiple criteria efficiently).

2. Authentication & Security:
   Replace the simple username-based login with a robust security framework like Spring Security using JWT (JSON Web Tokens). This would provide secure password hashing, session management, and protection against common web vulnerabilities.

3. Enhanced Error Handling:
   Implement a global exception handler (`@ControllerAdvice`) to provide consistent and user-friendly error messages across the entire API. Currently, some errors might return generic 500 status codes; structured error responses would improve the frontend developer experience and user feedback.

4. Real-time Updates:
   Introduce WebSockets to push updates to clients in real-time. For example, if a Manager updates a need's quantity, all active Helpers viewing that need should see the new quantity immediately without refreshing the page.

## Testing


### Acceptance Testing


Sprint 2 — testing summary

Backend automated tests (JUnit) included in the repository exercise core functionality across tiers. Files and a short description:

- Model-tier
  - `NeedTest.java` — unit tests for the `Need` model (constructors/getters/setters).
- Persistence-tier
  - `BasketFileDAOTest.java` — tests loading and saving baskets, handling missing files, and creating parent directories.
- Service-tier
  - `NeedServiceTest.java` — tests create/get/search/update/delete behavior for needs.
Sprint 3 test additions (executed/verified in Sprint 4)

- Controller-tier:
  - `AuthControllerTest.java` — verifies role mapping in login, `me` header inference, and logout response semantics.
  - `BasketControllerTest.java` — enforces 403 for admin on basket endpoints; verifies helper flows delegate to service: get/add/remove (qty and whole-line)/checkout.
  - `NeedControllerIntegrationTest.java` — file-backed integration validating that create/update/delete mutate on-disk JSON and survive service recreation.
- Service-tier:
  - `BasketServiceTest.java` — caps add quantity to available stock; removes entire line when qty is null; checkout clears basket and reduces corresponding `Need` quantity.
  - `BasketServiceIntegrationTest.java` — persists baskets across service re-instantiation; ensures checkout persists an emptied basket.
  - `NeedServiceTest.java` — exercises create/get/search (case-insensitive), update, and delete against a test JSON file path.
- Persistence-tier:
  - `BasketFileDAOTest.java` — loads expected structure, handles missing file as empty, saves and reloads, and creates parent directories on save.
- App/bootstrap:
  - `WebConfigTest.java` — confirms CORS mapping `/**` and allowed HTTP methods; idempotent application.
  - `UfundApiApplicationTests.java` — Spring Boot context load and main bean presence.

  - `BasketServiceTest.java` — tests add (stock cap), remove, and checkout behavior.
  - `BasketServiceIntegrationTest.java` — integration tests that validate persistence across service recreation and checkout persistence.
- Controller-tier
  - `NeedControllerTest.java` — covers create/get/list/update/delete and admin vs non-admin authorization.
  - `BasketControllerTest.java` — tests admin forbidden paths and helper basket retrieval.
- App/bootstrap tests
  - `WebConfigTest.java`, `UfundApiApplicationTests.java` — verify web configuration and basic bootstrapping.

Approximate test count: ~31 JUnit tests across the backend (model, persistence, service, controller, and app-level tests).

Acceptance status (Sprint 2):
- Core user stories implemented in code: Login, List/Search Needs, Add/Remove to Basket, Checkout, Need CRUD for Manager.
- Unit and integration tests exercise these behaviors at the service and controller levels. A manual acceptance test plan exists at `etc/Acceptance Test Plan.xlsx` for higher-level verification.


Sprint 4 — testing summary

In Sprint 4, we focused on solidifying the application's stability and ensuring high code quality. We achieved a code coverage of over 90% across the backend, verifying that critical paths in the Controller, Service, and DAO layers are well-tested.

Key testing achievements include:
- **Integration Testing:** Verified the end-to-end flow of the "Checkout" process, ensuring that funding a need correctly updates the inventory file and clears the user's basket.
- **Edge Case Handling:** Added tests for boundary conditions, such as attempting to fund more items than are available, handling empty search queries, and managing concurrent updates to the basket.
- **Static Analysis Fixes:** Addressed issues identified by SonarQube, such as removing unused exceptions in test signatures and fixing variable shadowing in `BasketFileDAOTest`.
- **UI Testing:** While primarily manual, we verified the accessibility fixes in the frontend, ensuring that keyboard navigation works correctly for interactive elements.





## Ongoing Rationale


2025/10/22: Sprint 1 — design decisions and rationale

- Chosen persistence: file-based JSON via `NeedFileDAO` and `BasketFileDAO`. Rationale: simplicity and deterministic state for the course MVP; avoids the overhead of introducing and configuring a database for the semester project.
- Chosen authentication model: stateless username mapping where `admin` → manager and any other username → helper. Rationale: keeps the demo focused on role-dependent features (needs CRUD vs basket operations) without adding credential storage or session management complexity.
- Using `X-User` header as the simple identity carrier: this allows the Angular client to indicate the acting user without maintaining server sessions; combined with header checks in controllers this supports role-based access control sufficient for the MVP demo.

2025/10/22: Sprint 2 — design decisions and rationale

- Implemented core helper flows (search, add/remove to basket, checkout) and manager CRUD endpoints. Rationale: these flows are the minimum required to demonstrate end-to-end user interaction and role differentiation for the MVP.
- Kept stateless, minimal authentication using the `X-User` header. Rationale: avoids adding credential storage or session management complexity while still enabling role-based behavior for manager vs helper.
- Services (`NeedService`, `BasketService`) use synchronized methods for thread-safety in the MVP. Rationale: a simple, conservative approach to protect in-memory state and file-backed persistence without introducing complex concurrency logic.
- Continued use of file-based JSON persistence (snapshot-on-write). Rationale: simple, predictable persistence for the semester project and makes it easy to inspect and version test data; tradeoff is reduced scalability and concurrent write performance, which is acceptable for the MVP.
- Added unit and integration tests that exercise DAO persistence, service logic, and controller endpoints. Rationale: increasing confidence in correctness (especially persistence across restarts) and to provide automated verification of core user stories.
- Enabled CORS in `WebConfig` and use `AuthService.headersWithUser()` on the frontend to provide the acting username header. Rationale: smooth developer workflow for SPA ↔ API integration during development and demo.
- Future considerations (post-MVP): migrate persistence to a transactional database, implement proper authentication (tokens/sessions), and improve concurrency handling for higher throughput and robustness.


2025/11/13: Sprint 3 — design decisions and rationale

- Frontend navigation and UX: Introduced dedicated Need Detail and Need Search views (`ufund-ui/src/app/need-detail`, `ufund-ui/src/app/need-search`) to streamline browsing and discovery. Added role-based route guards (`guards/helper.guard.ts`, `guards/manager.guard.ts`) to prevent navigation to unauthorized views.
- User feedback: Surfaced operational messages via `MessageService` and the `messages` component to inform users about actions such as adds/removes and checkout.
- Authorization hardening: Preserved the stateless `X-User` approach while tightening controller checks (e.g., basket endpoints return 403 to `admin`), verified by controller tests.
- Persistence robustness: Ensured DAOs create parent directories on save; maintained snapshot-on-write strategy for deterministic behavior (see `BasketFileDAOTest.saveAll_createsParentDirectories`).
- Test coverage expansion: Added/expanded controller, service, and integration tests to validate search, basket add/remove, checkout stock deduction, and persistence across restarts. Total backend JUnit tests approximate ~31 across tiers.
- Non-goals in Sprint 3: No new API endpoints; focused on stabilization and user experience improvements using existing REST surfaces.

2025/11/20: Sprint 4 — design decisions and rationale

- **Code Quality Focus:** Prioritized static analysis fixes over new features. We addressed technical debt identified by SonarQube (e.g., variable shadowing, unused exceptions) to ensure a maintainable codebase for future developers.
- **Accessibility Improvements:** Enhanced the frontend (`needs.component.html`) to be more accessible. We added keyboard event listeners and ARIA roles to interactive elements, ensuring the application is usable by a wider audience.
- **Documentation:** Finalized the Design Document to accurately reflect the current state of the architecture, including the MVVM pattern and the file-based persistence strategy. This ensures that the project is well-documented for grading and future reference.
