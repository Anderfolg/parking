package org.anderfolg.parkinglot.domain.enums;

import java.util.Set;

public enum VehicleType {

    MOTORCYCLE(Set.of(SlotType.MOTORCYCLE, SlotType.COMPACT, SlotType.LARGE, SlotType.HANDICAPPED)),
    CAR(Set.of(SlotType.COMPACT, SlotType.LARGE, SlotType.HANDICAPPED)),
    TRUCK(Set.of(SlotType.LARGE));

    private final Set<SlotType> compatibleSlotTypes;

    VehicleType(Set<SlotType> compatibleSlotTypes) {
        this.compatibleSlotTypes = compatibleSlotTypes;
    }

    public Set<SlotType> getCompatibleSlotTypes() {
        return compatibleSlotTypes;
    }

    public boolean isCompatibleWith(SlotType slotType) {
        return compatibleSlotTypes.contains(slotType);
    }
}
