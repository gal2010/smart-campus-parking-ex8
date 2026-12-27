# AI Workflow #2 - Maintenance & Quota Recovery Edge-Case Test (TODO 5)

**Tool:** Claude Code (AI coding assistant, run from the terminal inside IntelliJ IDEA)

## Prompt
> Write a @Test @Order(5) JUnit 5 method test05_maintenanceSpotAndQuotaReleaseRecovery() in ParkingDomainPatternsTest verifying that (1) reserving maintenance spot "A-03" returns Optional.empty() without mutating it, and (2) after "S-1001" releases "A-01", their active quota drops to 0 and they can reserve "EV-01" at version 1.
>
> Use the same decorator chain as test04 (QuotaValidationDecorator -> AuditLogReservationDecorator -> CoreReservationService over the FakeParkingSpotRepository, quota of 1). Do not add Spring or any other dependency, and do not touch braude-ocsf-plus or parking-client.

## What we checked / changed after the AI answer
- The test goes through the **full decorator chain** (not the repository directly), so it also proves that
  the State pattern blocks A-03 inside `CoreReservationService` even when the quota check passes.
- "Without mutating it" is checked by comparing the whole record before and after (records have value
  equality), not only the status field.
- We added an extra step that makes the recovery meaningful: while A-01 is held, a reservation of EV-01
  must be **blocked** by the quota. Only after the release does it succeed. Without this step the test
  would pass even if the quota decorator did nothing.
- "At version 1" means `expectedVersion = 1` (EV-01 was never touched); the returned DTO is version 2.

## Final test (in ParkingDomainPatternsTest.java)
```java
    @Test
    @Order(5)
    void test05_maintenanceSpotAndQuotaReleaseRecovery() throws Exception {
        CoreReservationService core = new CoreReservationService(fakeRepo);
        AuditLogReservationDecorator audit = new AuditLogReservationDecorator(core);
        ReservationService service = new QuotaValidationDecorator(audit, 1, fakeRepo::countActiveReservations);

        // (1) MAINTENANCE spot cannot be reserved and stays exactly as it was
        ParkingSpotDTO maintBefore = fakeRepo.findById("A-03").orElseThrow();
        assertTrue(service.reserveSpot("A-03", "S-1001", 1).isEmpty());
        assertEquals(maintBefore, fakeRepo.findById("A-03").orElseThrow());
        assertEquals("MAINTENANCE", fakeRepo.findById("A-03").orElseThrow().status());
        assertNull(fakeRepo.findById("A-03").orElseThrow().reservedBy());

        // (2) S-1001 fills the quota with A-01, so EV-01 is blocked...
        assertTrue(service.reserveSpot("A-01", "S-1001", 1).isPresent());
        assertEquals(1, fakeRepo.countActiveReservations("S-1001"));
        assertTrue(service.reserveSpot("EV-01", "S-1001", 1).isEmpty());
        assertEquals("AVAILABLE", fakeRepo.findById("EV-01").orElseThrow().status());

        // ...after releasing A-01 the quota recovers to 0 and EV-01 (still version 1) can be reserved
        Optional<ParkingSpotDTO> released = service.releaseSpot("A-01", "S-1001");
        assertTrue(released.isPresent());
        assertEquals("AVAILABLE", released.get().status());
        assertEquals(0, fakeRepo.countActiveReservations("S-1001"));

        Optional<ParkingSpotDTO> ev = service.reserveSpot("EV-01", "S-1001", 1);
        assertTrue(ev.isPresent());
        assertEquals("RESERVED", ev.get().status());
        assertEquals("S-1001", ev.get().reservedBy());
        assertEquals(2, ev.get().version());
        assertEquals(1, fakeRepo.countActiveReservations("S-1001"));
    }
```

## Result
`ParkingDomainPatternsTest` -> 6/6 GREEN in-memory (no MySQL).
