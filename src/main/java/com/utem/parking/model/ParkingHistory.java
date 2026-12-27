
package com.utem.parking.model;

public class ParkingHistory {

    private int reservationId;
    private String plateNumber;
    private String areaName;
    private String slotCode;
    private String startTime;
    private String endTime;
    private String reservationStatus;
    private String checkInTime;
    private String checkOutTime;
    private String sessionStatus;

    public ParkingHistory() {
    }

    public ParkingHistory(
            int reservationId,
            String plateNumber,
            String areaName,
            String slotCode,
            String startTime,
            String endTime,
            String reservationStatus,
            String checkInTime,
            String checkOutTime,
            String sessionStatus) {

        this.reservationId = reservationId;
        this.plateNumber = plateNumber;
        this.areaName = areaName;
        this.slotCode = slotCode;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reservationStatus = reservationStatus;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.sessionStatus = sessionStatus;
    }

    public int getReservationId() {
        return reservationId;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getAreaName() {
        return areaName;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getReservationStatus() {
        return reservationStatus;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public String getSessionStatus() {
        return sessionStatus;
    }
}
