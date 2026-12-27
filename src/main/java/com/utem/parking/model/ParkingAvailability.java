
package com.utem.parking.model;

public class ParkingAvailability {

    private int slotId;
    private String areaName;
    private String slotCode;
    private String slotType;
    private String slotStatus;

    public ParkingAvailability() {
    }

    public ParkingAvailability(
            int slotId,
            String areaName,
            String slotCode,
            String slotType,
            String slotStatus) {

        this.slotId = slotId;
        this.areaName = areaName;
        this.slotCode = slotCode;
        this.slotType = slotType;
        this.slotStatus = slotStatus;
    }

    public int getSlotId() {
        return slotId;
    }

    public String getAreaName() {
        return areaName;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public String getSlotType() {
        return slotType;
    }

    public String getSlotStatus() {
        return slotStatus;
    }
}
