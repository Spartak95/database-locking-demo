package com.xcoder.service;

import com.xcoder.entity.Seat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OptimisticSeatBookingTestService {
    private final MovieTicketBookingService movieTicketBookingService;

    public void testOptimisticLocking(Long seatId) throws InterruptedException {
        // 2 threads
        Thread th1 = getThread(seatId);
        Thread th2 = getThread(seatId);

        th1.start();
        th2.start();
        th1.join();
        th1.join();
    }

    private Thread getThread(Long seatId) {
        return new Thread(() -> {
            try {
                log.info("{} is attempting to book seat", Thread.currentThread().getName());
                Seat seat = movieTicketBookingService.bookSeat(seatId);
                log.info("{} successfully booked the seat with version: {}", Thread.currentThread().getName(),
                         seat.getVersion());
            } catch (Exception e) {
                log.error("{} failed: {}", Thread.currentThread().getName(), e.getMessage());
            }
        });
    }
}
