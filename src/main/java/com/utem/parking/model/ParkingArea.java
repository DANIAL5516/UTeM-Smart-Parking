
package com.utem.parking.model;

public class ParkingArea {

    private int areaId;
    private String areaName;
    private String locationDescription;
    private String userCategory;
    private boolean deleted;

    public ParkingArea() {
    }

    public ParkingArea(int areaId, String areaName,
            String locationDescription, String userCategory) {
        this.areaId = areaId;
        this.areaName = areaName;
        this.locationDescription = locationDescription;
        this.userCategory = userCategory;
    }

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(String locationDescription) {
        this.locationDescription = locationDescription;
    }

    public String getUserCategory() {
        return userCategory;
    }

    public void setUserCategory(String userCategory) {
        this.userCategory = userCategory;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return areaName;
    }
}
