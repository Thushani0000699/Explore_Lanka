package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.BookingRequest;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
@Service
@Transactional
public class BookingService {
    private final BookingRepository bookings;
    private final UserRepository users;
    private final PackageRepository packages;
    private final OfferRepository offers;
    private final NotificationService notifications;
    public BookingService(BookingRepository bookings, UserRepository users, PackageRepository packages,
            OfferRepository offers, NotificationService notifications) {
        this.bookings = bookings;
        this.users = users;
        this.packages = packages;
        this.offers = offers;
        this.notifications = notifications;
    }
    public boolean manager(Authentication a) {
        return a.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("BOOKING_MANAGER"));
    }
    public List<Booking> list(Authentication a) {
        return manager(a) ? bookings.findAll() : bookings.findByTouristEmail(a.getName());
    }
    public Booking get(Long id, Authentication a) {
        Booking b = bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!manager(a) && !b.getTourist().getEmail().equals(a.getName()))
            throw new AccessDeniedException("Not your booking");
        return b;
    }
    public Booking create(BookingRequest d, Authentication a) {
        Booking b = new Booking();
        User u = manager(a) && d.touristId() != null
                ? users.findById(d.touristId()).orElseThrow(() -> new ResourceNotFoundException("Tourist not found"))
                : users.findByEmail(a.getName()).orElseThrow();
        if (u.getRoles().stream().noneMatch(r -> r.getName().equals("TOURIST")))
            throw new IllegalArgumentException("Select a tourist account");
        b.setTourist(u);
        b.setStatus("PENDING");
        apply(b, d);
        bookings.save(b);
        notifications.send(u, "Booking #" + b.getBookingId() + " received. We will confirm your trip soon.");
        return b;
    }
    public Booking update(Long id, BookingRequest d, Authentication a) {
        Booking b = get(id, a);
        if (!b.getStatus().equals("PENDING"))
            throw new IllegalArgumentException("Only pending bookings can be customized");
        apply(b, d);
        return bookings.save(b);
    }
    private void apply(Booking b, BookingRequest d) {
        if (d.bookingDate() == null || d.bookingDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Choose today or a future travel date");
        if (d.numberOfPeople() < 1 || d.numberOfPeople() > 50)
            throw new IllegalArgumentException("Group size must be between 1 and 50");
        TourPackage p = packages.findById(d.packageId())
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));
        if (!p.isAvailability() || !p.getDestination().isAvailability())
            throw new IllegalArgumentException("This package is unavailable");
        b.setTourPackage(p);
        b.setBookingDate(d.bookingDate());
        b.setNumberOfPeople(d.numberOfPeople());
        b.setSpecialRequests(d.specialRequests());
        LocalDate today = LocalDate.now();
        int discount = offers.findAll().stream()
                .filter(o -> o.getTourPackage().getPackageId().equals(p.getPackageId())
                        && !o.getStartDate().isAfter(today) && !o.getEndDate().isBefore(today))
                .mapToInt(Offer::getDiscountPercentage).max().orElse(0);
        b.setDiscountPercentage(discount);
        b.setTotalPrice(p.getPrice().multiply(BigDecimal.valueOf(d.numberOfPeople()))
                .multiply(BigDecimal.valueOf(100 - discount)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        if (d.customization() != null) {
            BookingCustomization c = b.getCustomization() == null ? new BookingCustomization() : b.getCustomization();
            c.setHotelPreference(d.customization().hotelPreference());
            c.setTransportPreference(d.customization().transportPreference());
            c.setActivities(d.customization().activities());
            c.setMealPreference(d.customization().mealPreference());
            b.setCustomization(c);
        }
    }
    public Booking status(Long id, String status, Authentication a) {
        Booking b = get(id, a);
        String old = b.getStatus();
        boolean allowed = status.equals("CANCELLED") && (old.equals("PENDING") || old.equals("APPROVED"));
        if (manager(a))
            allowed = allowed || (old.equals("PENDING") && (status.equals("APPROVED") || status.equals("REJECTED")))
                    || (old.equals("APPROVED") && status.equals("COMPLETED")
                            && !b.getBookingDate().isAfter(LocalDate.now()));
        if (!allowed)
            throw new IllegalArgumentException("This booking status transition is not allowed");
        b.setStatus(status);
        notifications.send(b.getTourist(), "Booking #" + id + " is now " + status.toLowerCase() + ".");
        return bookings.save(b);
    }
    public void delete(Long id, Authentication a) {
        Booking b = get(id, a);
        if (!Set.of("REJECTED", "CANCELLED").contains(b.getStatus()))
            throw new IllegalArgumentException("Only cancelled or rejected bookings can be deleted");
        bookings.delete(b);
    }
}
