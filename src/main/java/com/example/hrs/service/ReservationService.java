package com.example.hrs.service;

import com.example.hrs.model.Reservation;
import com.example.hrs.model.Room;
import com.example.hrs.model.Customer;
import com.example.hrs.repository.ReservationRepository;
import com.example.hrs.repository.RoomRepository;
import com.example.hrs.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository, RoomRepository roomRepository, CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Creates a reservation after validating that the room is available for the requested dates.
     */
    @Transactional
    public Reservation createReservation(Long roomId, Long customerId, LocalDate startDate, LocalDate endDate) {
        if (!startDate.isBefore(endDate) && !startDate.isEqual(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        // Verify room exists
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));
        // Verify customer exists
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        // Check overlapping reservations for the room
        List<Reservation> overlaps = reservationRepository
                .findByRoomIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(roomId, startDate, endDate);
        if (!overlaps.isEmpty()) {
            throw new IllegalArgumentException("Room is already booked for the selected dates");
        }
        // Build reservation
        Reservation reservation = new Reservation();
        reservation.setRoom(room);
        reservation.setCustomer(customer);
        reservation.setStartDate(startDate);
        reservation.setEndDate(endDate);
        // status defaults to BOOKED via entity field
        return reservationRepository.save(reservation);
    }

    public Optional<Reservation> getReservation(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Transactional
    public Reservation updateReservation(Long id, LocalDate newStart, LocalDate newEnd) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
        // Ensure new dates are valid and do not overlap other reservations for the same room
        if (!newStart.isBefore(newEnd) && !newStart.isEqual(newEnd)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        List<Reservation> overlaps = reservationRepository
                .findByRoomIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
                        reservation.getRoom().getId(), newStart, newEnd);
        // Remove self from overlap list
        overlaps.removeIf(r -> r.getId().equals(id));
        if (!overlaps.isEmpty()) {
            throw new IllegalArgumentException("New dates conflict with existing reservations");
        }
        reservation.setStartDate(newStart);
        reservation.setEndDate(newEnd);
        return reservationRepository.save(reservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
        reservation.setStatus(com.example.hrs.model.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
}
