package com.explorelanka.backend.service;

import com.explorelanka.backend.entity.Vehicle;
import com.explorelanka.backend.dto.VehicleDTO;
import com.explorelanka.backend.repository.VehicleRepository;
import com.explorelanka.backend.pattern.factory.VehicleFactory;
import com.explorelanka.backend.pattern.factory.VehicleType;

import org.springframework.stereotype.Service;

@Service
public class VehicleService extends CrudService<Vehicle, VehicleDTO> {

    public VehicleService(VehicleRepository repository) {
        super(repository);
    }

    @Override
    protected Vehicle newEntity() {
        return new Vehicle();
    }

    @Override
    protected void apply(Vehicle e, VehicleDTO d) {

        // Factory Pattern
        VehicleType vehicleType =
                VehicleFactory.createVehicle(d.vehicleType());

        e.setVehicleNumber(d.vehicleNumber());
        e.setVehicleType(vehicleType.getType());
        e.setCapacity(d.capacity());
        e.setDriverName(d.driverName());
        e.setAvailability(d.availability());
    }
}