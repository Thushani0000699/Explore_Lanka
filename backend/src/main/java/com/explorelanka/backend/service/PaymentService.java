package com.explorelanka.backend.service;

import com.explorelanka.backend.dto.PaymentDTO;
import com.explorelanka.backend.entity.Booking;
import com.explorelanka.backend.entity.Payment;
import com.explorelanka.backend.repository.BookingRepository;
import com.explorelanka.backend.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    // Constructor
    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    // Create payment
    public Payment createPayment(PaymentDTO dto) {

        // Find booking
        Booking booking = bookingRepository
                .findById(dto.getBookingId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        // Validate amount
        if (dto.getAmount() == null ||
                dto.getAmount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than 0"
            );
        }

        // Validate payment method
        if (dto.getPaymentMethod() == null ||
                (!dto.getPaymentMethod().equalsIgnoreCase("CARD")
                        && !dto.getPaymentMethod().equalsIgnoreCase("CASH"))) {

            throw new IllegalArgumentException(
                    "Payment method must be CARD or CASH"
            );
        }

        // Create payment object
        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setAmount(dto.getAmount());

        payment.setPaymentMethod(
                dto.getPaymentMethod().toUpperCase()
        );

        // Demo payment is immediately marked as paid
        payment.setPaymentStatus("PAID");

        // Set current date and time
        payment.setPaymentDate(LocalDateTime.now());

        // Save payment
        return paymentRepository.save(payment);
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get payment by ID
    public Payment getPaymentById(Long id) {

        return paymentRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    // Get payments for one booking
    public List<Payment> getPaymentsByBooking(Long bookingId) {

        return paymentRepository
                .findByBookingBookingId(bookingId);
    }
}