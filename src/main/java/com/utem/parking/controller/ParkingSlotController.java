
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ParkingSlotDAO;
import com.utem.parking.model.ParkingSlot;

public class ParkingSlotController {

    private final ParkingSlotDAO parkingSlotDAO;

    public ParkingSlotController() {
        parkingSlotDAO = new ParkingSlotDAO();
    }

    public List<ParkingSlot> getAllSlots() throws SQLException {
        return parkingSlotDAO.findAll();
    }

    public List<ParkingSlot> searchSlots(String keyword)
            throws SQLException {
        return parkingSlotDAO.search(keyword);
    }

    public void addSlot(ParkingSlot slot) throws SQLException {
        parkingSlotDAO.add(slot);
    }

    public void updateSlot(ParkingSlot slot) throws SQLException {
        parkingSlotDAO.update(slot);
    }

    public void deleteSlot(int slotId) throws SQLException {
        parkingSlotDAO.softDelete(slotId);
    }
}
