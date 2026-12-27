
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ParkingAreaDAO;
import com.utem.parking.model.ParkingArea;

public class ParkingAreaController {

    private final ParkingAreaDAO parkingAreaDAO;

    public ParkingAreaController() {
        parkingAreaDAO = new ParkingAreaDAO();
    }

    public List<ParkingArea> getAllAreas() throws SQLException {
        return parkingAreaDAO.findAll();
    }

    public List<ParkingArea> searchAreas(String keyword)
            throws SQLException {
        return parkingAreaDAO.search(keyword);
    }

    public void addArea(ParkingArea area) throws SQLException {
        parkingAreaDAO.add(area);
    }

    public void updateArea(ParkingArea area) throws SQLException {
        parkingAreaDAO.update(area);
    }

    public void deleteArea(int areaId) throws SQLException {
        parkingAreaDAO.softDelete(areaId);
    }
}
