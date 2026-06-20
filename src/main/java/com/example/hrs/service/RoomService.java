package com.example.hrs.service;

import com.example.hrs.model.Room;
import com.example.hrs.model.Reservation;
import com.example.hrs.repository.RoomRepository;
import com.example.hrs.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomService {
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Returns a list of rooms that are free for the entire given date range.
     */
    public List<Room> getAvailableRooms(LocalDate startDate, LocalDate endDate) {
        // Fetch all rooms
        List<Room> allRooms = roomRepository.findAll();
        // Filter out rooms that have any overlapping reservation
        return allRooms.stream()
                .filter(room -> reservationRepository
                        .findByRoomIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
                                room.getId(), startDate, endDate)
                        .isEmpty())
                .collect(Collectors.toList());
    }
}
