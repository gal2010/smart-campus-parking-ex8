package il.ac.braude.parking.server.domain.state;

import il.ac.braude.parking.common.ParkingSpotDTO;

/**
 * State representing a RESERVED parking spot.
 */
public class ReservedState implements ParkingSpotState {

    @Override
    public String name() {
        return "RESERVED";
    }

    @Override
    public boolean canReserve() {
        return false;
    }

    @Override
    public ParkingSpotDTO reserve(ParkingSpotDTO current, String studentId) {
        throw new IllegalStateException("Spot " + current.spotId() + " is already RESERVED by " + current.reservedBy());
    }

    @Override
    public ParkingSpotDTO release(ParkingSpotDTO current, String studentId) {
        // TODO 1b: Verify studentId matches current.reservedBy(); if not throw IllegalStateException.
        // Otherwise return a new ParkingSpotDTO with status="AVAILABLE", reservedBy=null, and version+1.
        throw new UnsupportedOperationException("TODO 1b: ReservedState.release() is not implemented yet");
    }

    @Override
    public ParkingSpotDTO markMaintenance(ParkingSpotDTO current) {
        throw new IllegalStateException("Cannot place a RESERVED spot (" + current.spotId() + ") into MAINTENANCE");
    }

    @Override
    public ParkingSpotDTO restoreAvailable(ParkingSpotDTO current) {
        throw new IllegalStateException("Reserved spot " + current.spotId() + " must be released by its owner");
    }
}
