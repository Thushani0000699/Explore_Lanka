package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;

@Service
public class DashboardService {
    private final EventRegistrationRepository registrations;
    private final BookingRepository bookings;
    private final DestinationRepository destinations;
    private final PackageRepository packages;
    private final OfferRepository offers;
    private final VehicleRepository vehicles;
    private final TransportScheduleRepository schedules;
    private final EventRepository events;
    private final ActivityRepository activities;
    public DashboardService(BookingRepository b, DestinationRepository d, PackageRepository p, OfferRepository o,
            VehicleRepository v, TransportScheduleRepository s, EventRepository e, ActivityRepository a,
            EventRegistrationRepository registrations) {
        this.registrations = registrations;
        bookings = b;
        destinations = d;
        packages = p;
        offers = o;
        vehicles = v;
        schedules = s;
        events = e;
        activities = a;
    }
    public Map<String, Object> summary(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        List<Booking> all = role.equals("TOURIST") ? bookings.findByTouristEmail(auth.getName()) : bookings.findAll();
        LocalDate today = LocalDate.now();
        Map<String, Object> cards = new LinkedHashMap<>();
        switch (role) {
            case "TOURISM_OPERATION_MANAGER" -> {
                cards.put("Total destinations", destinations.count());
                cards.put("Total packages", packages.count());
                cards.put("Available tours", packages.findAll().stream().filter(TourPackage::isAvailability).count());
            }
            case "MARKETING_MANAGER" -> {
                cards.put("Active offers", offers.findAll().stream()
                        .filter(o -> !o.getStartDate().isAfter(today) && !o.getEndDate().isBefore(today)).count());
                cards.put("Expired offers",
                        offers.findAll().stream().filter(o -> o.getEndDate().isBefore(today)).count());
                cards.put("Bookings with offers", all.stream().filter(
                        b -> b.getDiscountPercentage() > 0 && !Set.of("REJECTED", "CANCELLED").contains(b.getStatus()))
                        .count());
            }
            case "TRANSPORT_MANAGER" -> {
                cards.put("Vehicles", vehicles.count());
                cards.put("Schedules", schedules.count());
                cards.put("Available vehicles", vehicles.findAll().stream().filter(Vehicle::isAvailability).count());
            }
            case "EVENT_MANAGER" -> {
                cards.put("Events", events.count());
                cards.put("Activities", activities.count());
                cards.put("Participants", registrations.count());
            }
            default -> {
                cards.put("Total bookings", all.size());
                cards.put("Pending requests", all.stream().filter(b -> b.getStatus().equals("PENDING")).count());
                cards.put("Completed trips", all.stream().filter(b -> b.getStatus().equals("COMPLETED")).count());
            }
        }
        boolean analytics = Set.of("TOURIST", "BOOKING_MANAGER", "TOURISM_OPERATION_MANAGER", "MARKETING_MANAGER")
                .contains(role);
        List<Map<String, Object>> months = new ArrayList<>();
        if (analytics)
            for (int i = 5; i >= 0; i--) {
                YearMonth m = YearMonth.now().minusMonths(i);
                List<Booking> subset = all.stream().filter(b -> YearMonth.from(b.getBookingDate()).equals(m)).toList();
                BigDecimal revenue = subset.stream()
                        .filter(b -> Set.of("APPROVED", "COMPLETED").contains(b.getStatus()))
                        .map(Booking::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                months.add(Map.of("month", m.toString(), "bookings", subset.size(), "revenue", revenue));
            }
        List<Map<String, Object>> popular = new ArrayList<>();
        if (analytics)
            for (Destination d : destinations.findAll()) {
                long count = all.stream()
                        .filter(b -> b.getTourPackage().getDestination().getDestinationId().equals(d.getDestinationId())
                                && !Set.of("CANCELLED", "REJECTED").contains(b.getStatus()))
                        .count();
                popular.add(Map.of("name", d.getName(), "bookings", count));
            }
        return Map.of("cards", cards, "months", months, "popular", popular);
    }
}
