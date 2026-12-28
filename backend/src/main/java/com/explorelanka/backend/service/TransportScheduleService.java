package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.TransportScheduleDTO;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
@Service
public class TransportScheduleService extends CrudService<TransportSchedule, TransportScheduleDTO> {
    private final VehicleRepository vehicleRepository;
    private final BookingRepository bookings;
    private final NotificationService notifications;
    public TransportScheduleService(TransportScheduleRepository repository, VehicleRepository vehicleRepository,
            BookingRepository bookings, NotificationService notifications) {
        super(repository);
        this.vehicleRepository = vehicleRepository;
        this.bookings = bookings;
        this.notifications = notifications;
    }
    @Override
    public TransportSchedule update(Long id, TransportScheduleDTO dto) {
        java.time.LocalDate oldDate = findById(id).getDate();
        TransportSchedule schedule = super.update(id, dto);
        bookings.findAll().stream()
                .filter(b -> b.getStatus().equals("APPROVED")
                        && (b.getBookingDate().equals(oldDate) || b.getBookingDate().equals(dto.date())))
                .map(Booking::getTourist).distinct()
                .forEach(u -> notifications.send(u,
                        "Transport schedule updated: " + schedule.getPickupLocation() + " to "
                                + schedule.getDropLocation() + " on " + schedule.getDate()
                                + ". Contact the team to confirm your transfer."));
        return schedule;
    }
    protected TransportSchedule newEntity() {
        return new TransportSchedule();
    }
    protected void apply(TransportSchedule e, TransportScheduleDTO d) {
        e.setVehicle(vehicleRepository.findById(d.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found")));
        e.setDate(d.date());
        e.setPickupLocation(d.pickupLocation());
        e.setDropLocation(d.dropLocation());
        if (!e.getVehicle().isAvailability())
            throw new IllegalArgumentException("Vehicle is unavailable");
        if (repository.findAll().stream().anyMatch(s -> !java.util.Objects.equals(s.getScheduleId(), e.getScheduleId())
                && s.getVehicle().getVehicleId().equals(d.vehicleId()) && s.getDate().equals(d.date())))
            throw new IllegalArgumentException("Vehicle already has a schedule on this date");
    }
}
