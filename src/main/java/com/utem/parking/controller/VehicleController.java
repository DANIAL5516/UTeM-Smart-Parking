
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.VehicleDAO;
import com.utem.parking.model.Vehicle;

public class VehicleController {

    private final VehicleDAO vehicleDAO;

    public VehicleController() {
        vehicleDAO = new VehicleDAO();
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        return vehicleDAO.findAll();
    }

    public List<Vehicle> searchVehicles(String keyword)
            throws SQLException {
        return vehicleDAO.search(keyword);
    }

    public void addVehicle(Vehicle vehicle) throws SQLException {
        vehicleDAO.add(vehicle);
    }

    public void updateVehicle(Vehicle vehicle) throws SQLException {
        vehicleDAO.update(vehicle);
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        vehicleDAO.softDelete(vehicleId);
    }
}
