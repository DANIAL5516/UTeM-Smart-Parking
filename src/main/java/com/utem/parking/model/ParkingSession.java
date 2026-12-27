
package com.utem.parking.model;

import java.time.LocalDateTime;

public class ParkingSession {

    private int sessionId;
    private int reservationId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String sessionStatus;

    public ParkingSession() {
    }

    public ParkingSession(int sessionId, int reservationId,
            LocalDateTime checkInTime,
            LocalDateTime checkOutTime,
            String sessionStatus) {

        this.sessionId = sessionId;
        this.reservationId = reservationId;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.sessionStatus = sessionStatus;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public String getSessionStatus() {
        return sessionStatus;
    }

    public void setSessionStatus(String sessionStatus) {
        this.sessionStatus = sessionStatus;
    }
}
