package org.inventoryservice.consumer;

import events.BookingPaymentEvent;
import lombok.extern.slf4j.Slf4j;
import org.inventoryservice.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import static common.KafkaConfigProperties.PAYMENT_EVENTS_TOPIC;
import static common.KafkaConfigProperties.SEAT_EVENT_GROUP;

@Component
@Slf4j
public class PaymentEventConsumer {

    private InventoryService service;

    public PaymentEventConsumer(InventoryService service) {
        this.service = service;
    }

    @KafkaListener(topics = PAYMENT_EVENTS_TOPIC, groupId = SEAT_EVENT_GROUP)
    public void consumePaymentStatusEvents(BookingPaymentEvent event) {
        log.info("PaymentStatusListener:: Consuming Booking payment status event {}", event.bookingId());


        if(event.paymentCompleted()){
            log.info("Payment status succeeded for bookingId: {}", event.bookingId());
        }else{
            log.info("Payment failed for bookingId: {}, releasing seats.", event.bookingId());
            service.releaseSeatsOnPaymentFailure(event.bookingId());
        }

    }
}
