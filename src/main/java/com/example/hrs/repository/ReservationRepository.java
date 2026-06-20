package com.example.hrs.repository;

import com.example.hrs.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Find reservations for a room that overlap a given date range
    List<Reservation> findByRoomIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(Long roomId, LocalDate start, LocalDate end);

    // Find reservations that overlap any date range (used for availability check)
    List<Reservation> findByEndDateGreaterThanEqualAndStartDateLessThanEqual(LocalDate start, LocalDate end);
}
