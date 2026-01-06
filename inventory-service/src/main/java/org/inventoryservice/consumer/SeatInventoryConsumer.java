package org.inventoryservice.consumer;

import events.BookingCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.inventoryservice.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import static common.KafkaConfigProperties.MOVIE_BOOKING_EVENTS_TOPIC;
import static common.KafkaConfigProperties.SEAT_EVENT_GROUP;

@Slf4j
@Component
public class SeatInventoryConsumer {

    private final InventoryService seatInventoryService;

    public SeatInventoryConsumer(InventoryService seatInventoryService) {
        this.seatInventoryService = seatInventoryService;
    }

    @KafkaListener(topics = MOVIE_BOOKING_EVENTS_TOPIC, groupId = SEAT_EVENT_GROUP)
    public void consumeBookingEvents(BookingCreatedEvent event) {
        // Logic to update seat inventory based on booking event
        log.info("SeatInventoryListener:: Consuming bookingCreated event for bookingId {}", event.bookingId());
        seatInventoryService.handleBooking(event);
    }
}
