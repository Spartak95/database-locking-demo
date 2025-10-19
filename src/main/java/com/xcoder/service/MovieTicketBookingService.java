package com.xcoder.service;

import com.xcoder.entity.Seat;
import com.xcoder.exception.SeatAlreadyBookedException;
import com.xcoder.repository.SeatRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieTicketBookingService {
    private final SeatRepository seatRepository;

    @Transactional
    public Seat bookSeat(Long seatId) {
        // fetch the existing seat by id
        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new EntityNotFoundException("Seat not found with id " + seatId));

        log.info("{} fetched seat with version {}", Thread.currentThread().getName(), seat.getVersion());

        if (seat.isBooked()) {
            throw new SeatAlreadyBookedException("Seat is already booked!");
        }

        // booking seat
        seat.setBooked(true);

        // version check will occur here
        return seatRepository.save(seat);
    }

    @Transactional
    public void bookSeatWithPessimistic(Long seatId) {
        log.info("{} is attempting to fetch the seat", Thread.currentThread().getName());

        // fetch the seat with Pessimistic lock
        Seat seat = seatRepository.findByIdAndLock(seatId);

        log.info("{} acquired the lock for seat id {}", Thread.currentThread().getName(), seatId);

        if (seat.isBooked()) {
            log.error("{} failed Seat Id {} is already booked", Thread.currentThread().getName(), seatId);
            throw new SeatAlreadyBookedException("Seat is already booked!");
        }

        // booking seat
        log.info("{} booking the seat {}", Thread.currentThread().getName(), seatId);
        seat.setBooked(true);

        seat.setBooked(true);

        // version check will occur here
        seatRepository.save(seat);

        log.info("{} successfully book the seat with ID {}", Thread.currentThread().getName(), seatId);
    }
}
