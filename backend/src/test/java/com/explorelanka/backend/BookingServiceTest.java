package com.explorelanka.backend;
import com.explorelanka.backend.dto.BookingRequest;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.service.*;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.access.AccessDeniedException;
import java.util.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    BookingRepository bookings;
    UserRepository users;
    PackageRepository packages;
    OfferRepository offers;
    NotificationService notifications;
    BookingService service;
    User user;
    TourPackage pack;
    UsernamePasswordAuthenticationToken tourist = new UsernamePasswordAuthenticationToken("a@example.com", null,
            List.of(new SimpleGrantedAuthority("TOURIST")));
    @BeforeEach
    void setup() {
        bookings = mock(BookingRepository.class);
        users = mock(UserRepository.class);
        packages = mock(PackageRepository.class);
        offers = mock(OfferRepository.class);
        notifications = mock(NotificationService.class);
        service = new BookingService(bookings, users, packages, offers, notifications);
        user = new User();
        user.setId(1L);
        user.setEmail("a@example.com");
        user.setRoles(new HashSet<>(Set.of(new Role("TOURIST"))));
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        Destination d = new Destination();
        d.setAvailability(true);
        pack = new TourPackage();
        pack.setPackageId(2L);
        pack.setDestination(d);
        pack.setAvailability(true);
        pack.setPrice(new BigDecimal("10000.00"));
        when(packages.findById(2L)).thenReturn(Optional.of(pack));
        when(offers.findAll()).thenReturn(List.of());
        when(bookings.save(any())).thenAnswer(i -> i.getArgument(0));
    }
    BookingRequest request(LocalDate date) {
        return new BookingRequest(999L, 2L, date, 2, "", null);
    }
    @Test
    void touristCannotSpoofOwner() {
        Booking b = service.create(request(LocalDate.now().plusDays(1)), tourist);
        assertEquals(user, b.getTourist());
        assertEquals("PENDING", b.getStatus());
        verify(users, never()).findById(any());
    }
    @Test
    void unavailablePackageIsRejected() {
        pack.setAvailability(false);
        assertThrows(IllegalArgumentException.class, () -> service.create(request(LocalDate.now()), tourist));
        verify(bookings, never()).save(any());
    }
    @Test
    void pastTravelDateIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(request(LocalDate.now().minusDays(1)), tourist));
    }
    @Test
    void largestActiveDiscountIsAppliedAndTotalIsRounded() {
        Offer o = new Offer();
        o.setTourPackage(pack);
        o.setStartDate(LocalDate.now());
        o.setEndDate(LocalDate.now().plusDays(2));
        o.setDiscountPercentage(15);
        when(offers.findAll()).thenReturn(List.of(o));
        Booking b = service.create(request(LocalDate.now()), tourist);
        assertEquals(new BigDecimal("17000.00"), b.getTotalPrice());
    }
    @Test
    void otherTouristCannotReadBooking() {
        Booking b = new Booking();
        User other = new User();
        other.setEmail("other@example.com");
        b.setTourist(other);
        when(bookings.findById(3L)).thenReturn(Optional.of(b));
        assertThrows(AccessDeniedException.class, () -> service.get(3L, tourist));
    }
    @Test
    void touristCannotApproveOwnBooking() {
        Booking b = new Booking();
        b.setTourist(user);
        b.setStatus("PENDING");
        when(bookings.findById(3L)).thenReturn(Optional.of(b));
        assertThrows(IllegalArgumentException.class, () -> service.status(3L, "APPROVED", tourist));
    }
    @Test
    void cancellationProducesNotification() {
        Booking b = new Booking();
        b.setTourist(user);
        b.setStatus("APPROVED");
        when(bookings.findById(3L)).thenReturn(Optional.of(b));
        assertEquals("CANCELLED", service.status(3L, "CANCELLED", tourist).getStatus());
        verify(notifications).send(eq(user), contains("cancelled"));
    }
}
