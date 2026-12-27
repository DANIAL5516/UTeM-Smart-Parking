
package com.utem.parking.model;

public class ParkingSlot {

    private int slotId;
    private int areaId;
    private String slotCode;
    private String slotType;
    private String slotStatus;
    private boolean deleted;

    public ParkingSlot() {
    }

    public ParkingSlot(int slotId, int areaId, String slotCode,
                       String slotType, String slotStatus,
                       boolean deleted) {

        this.slotId = slotId;
        this.areaId = areaId;
        this.slotCode = slotCode;
        this.slotType = slotType;
        this.slotStatus = slotStatus;
        this.deleted = deleted;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public void setSlotCode(String slotCode) {
        this.slotCode = slotCode;
    }

    public String getSlotType() {
        return slotType;
    }

    public void setSlotType(String slotType) {
        this.slotType = slotType;
    }

    public String getSlotStatus() {
        return slotStatus;
    }

    public void setSlotStatus(String slotStatus) {
        this.slotStatus = slotStatus;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "ParkingSlot{" +
                "slotId=" + slotId +
                ", slotCode='" + slotCode + '\'' +
                ", slotType='" + slotType + '\'' +
                ", slotStatus='" + slotStatus + '\'' +
                '}';
    }
}
