package com.xcoder.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PessimisticSeatBookingTestService {
    private final MovieTicketBookingService movieTicketBookingService;

    public void testPessimisticLocking(Long seatId) throws InterruptedException {
        Thread thread1 = getThread(seatId);
        Thread thread2 = getThread(seatId);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();
    }

    private Thread getThread(Long seatId) {
        return new Thread(() -> {
            try {
                movieTicketBookingService.bookSeatWithPessimistic(seatId);
            } catch (RuntimeException e) {
                log.error("{} failed: {}", Thread.currentThread().getName(), e.getMessage());
            }
        });
    }
}
