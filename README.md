# Smart Campus Parking - Exercise 8 Submission

## Team Details
* **Student 1:** Gal Florenthal | 212589469
* **Student 2:** Segev Morag | 212981906
* **Student 3:** Yaakov Fumm
* **GitHub Repository:** [https://github.com/gal2010/smart-campus-parking-ex8](https://github.com/gal2010/smart-campus-parking-ex8)
* **Course:** 61756 - Software Engineering Methods, Braude College of Engineering, Karmiel

## What We Did in Exercise 8
Refactored the business logic of `parking-server` (on top of the solved Exercise 7 Hibernate/JPA baseline) into
four GoF patterns under `parking-server/src/main/java/il/ac/braude/parking/server/domain/`:

| Pattern | Package | Implemented by us | Ready-made (reused) |
|---|---|---|---|
| **State** | `domain/state` | `AvailableState.reserve` (1a), `ReservedState.release` (1b) | `MaintenanceState`, `ParkingSpotStateFactory` |
| **Strategy + Factory** | `domain/strategy` | `StandardZoneStrategy.selectSpot` (2a), `PeakHoursPricingStrategy.calculateHourlyRate` (2b) | `EvChargingStrategy`, `StrategyFactory` |
| **Decorator** | `domain/decorator` | `AuditLogReservationDecorator.reserveSpot` (3), `QuotaValidationDecorator.reserveSpot` (4) | `CoreReservationService` |
| **Observer** | `domain/observer` | `SpotEventPublisher.publish` (6a), `AuditSpotObserver.onSpotEvent` (6b) | `SpotEvent`, `SpotEventListener` |

* **Decorator chain order:** `QuotaValidationDecorator` -> `AuditLogReservationDecorator` -> `CoreReservationService` -> `ParkingSpotRepository`.
  An over-quota request is short-circuited before it reaches the audit log or the database (verified in `test04`).
* **Constructor DI:** `CoreReservationService` receives `ParkingSpotRepository` through its constructor, so the tests inject
  the in-memory `FakeParkingSpotRepository` (`ConcurrentHashMap`) instead of the JPA repository - no MySQL, no network.
* **Pricing rule:** 5.0 ILS/hr, +3.0 ILS/hr for EV spots, x1.5 during peak hours `[08:00, 12:00)`.

## Build & Verify (No MySQL Needed for Domain Tests)
1. Open `ex8/pom.xml` in IntelliJ IDEA Ultimate (BellSoft Liberica Full JDK 25) and run **Sync All Maven Projects** (`Ctrl + Shift + O`).
2. Run `ParkingDomainPatternsTest` directly from IntelliJ (or `mvn test -pl parking-server -Dtest=ParkingDomainPatternsTest`) -> **6/6 GREEN** in-memory.
3. Verify existing suites remain GREEN (`OcsfPlusFrameworkTest`, `ParkingClientServiceTest`, `ParkingBoardControllerTest`).
4. *(Optional, requires MySQL 8 + `sql/schema.sql`)* `ParkingServerIntegrationTest` and `JpaParkingSpotRepositoryTest` from Exercise 7 also stay GREEN.

## Verification Checklist
- [x] `AvailableState` & `ReservedState` (`test01`) - PASSED
- [x] `StandardZoneStrategy` & `PeakHoursPricingStrategy` (`test02`) - PASSED
- [x] `AuditLogReservationDecorator` (`test03`) - PASSED
- [x] `QuotaValidationDecorator` (`test04`) - PASSED
- [x] AI-assisted `test05_maintenanceSpotAndQuotaReleaseRecovery` - PASSED
- [x] `SpotEventPublisher` & `AuditSpotObserver` (`test06`) - PASSED

**Regression (untouched layers):** `OcsfPlusFrameworkTest` 1/1, `ParkingClientServiceTest` 2/2, `ParkingBoardControllerTest` 5/5 - PASSED.
**Full build:** `mvn test` from `ex8/` -> **23/23 GREEN** (including the Exercise 7 JPA + integration suites against local MySQL).

## AI Workflow Record
* [`docs/ai-workflows/AI_Workflow_2_test05_MaintenanceQuotaRecovery.md`](docs/ai-workflows/AI_Workflow_2_test05_MaintenanceQuotaRecovery.md) - prompt, our review notes and the final `test05` (TODO 5).

## Notes
* No external dependencies were added (no Spring), and no Java file in `braude-ocsf-plus` or `parking-client` was modified.
* The Exercise 8 starter zip did not include `parking-client/src/main/resources/il/ac/braude/parking/client/ui/parking-board.fxml`,
  which `ParkingGuiApp` and `ParkingBoardControllerTest` load. We restored our Scene Builder layout from Exercise 6
  (all `fx:id`s and `onAction` handlers match the Exercise 8 controller unchanged), so `ParkingBoardControllerTest` runs 5/5 GREEN.

## Commit History (one commit per station)
1. Initial commit - Exercise 8 starter project
2. Restore missing `parking-board.fxml`
3. Station 1 - State (TODO 1a, 1b)
4. Station 2 - Strategy + Factory (TODO 2a, 2b)
5. Station 3 - Decorator chain + Constructor DI (TODO 3, 4)
6. Station 4 - AI-assisted `test05` (TODO 5)
7. Station 5 - Observer (TODO 6a, 6b)
8. Station 6 - README & submission
