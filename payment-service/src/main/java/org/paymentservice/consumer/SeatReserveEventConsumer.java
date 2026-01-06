package org.paymentservice.consumer;

import events.SeatReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.paymentservice.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import static common.KafkaConfigProperties.PAYMENT_EVENT_GROUP;
import static common.KafkaConfigProperties.SEAT_RESERVED_TOPIC;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeatReserveEventConsumer {

    private final PaymentService paymentService;


    @KafkaListener(topics = SEAT_RESERVED_TOPIC, groupId = PAYMENT_EVENT_GROUP)
    public void consume(SeatReservedEvent event) {
        try {
            log.info("Consumed SeatReservedEvent for bookingId: {} and event {}", event.bookingId(), event);
            if(event.reserved()) {
                paymentService.processPayment(event);
            }else{
                log.info("skipping payment processing as seat reservation failed for bookingId: {}", event.bookingId());
            }
        } catch (Exception e) {
            log.error("Error processing SeatReservedEvent for bookingId {}: {}", event.bookingId(), e.getMessage());
        }
    }
}