package org.bookingservice.service;

import events.BookingCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.bookingservice.entity.Booking;
import org.bookingservice.messaging.BookingEventProducer;
import org.bookingservice.repository.BookingRepository;
import org.bookingservice.utils.mapper.BookingRequestToEntityMapper;
import org.bookingservice.utils.mapper.EntityToBookingResponseMapper;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import request.BookingRequest;
import response.BookingResponse;

@Service
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;

    private final BookingEventProducer bookingEventProducer;

    private final io.micrometer.tracing.Tracer tracer;


    public BookingService(BookingRepository bookingRepository, BookingEventProducer bookingEventProducer, io.micrometer.tracing.Tracer tracer) {
        this.bookingEventProducer = bookingEventProducer;
        this.bookingRepository = bookingRepository;
        this.tracer = tracer;
    }


    public BookingResponse bookSeats(BookingRequest request) {
        log.info("Booking seats for user {} for show {}", request.userId(), request.showId());
        // Map request -> entity
        var reservationEntity = BookingRequestToEntityMapper.map(request);

        // Persist and map to response
        var savedReservation = bookingRepository.save(reservationEntity);


        tracer.createBaggage("bookingId").set(savedReservation.getBookingCode());
        MDC.put("bookingId",savedReservation.getBookingCode());

        // Publish booking created event
        var bookingCreatedEvent = buildBookingCreateEvents(savedReservation);

        bookingEventProducer.publishBookingEvents(bookingCreatedEvent);

        var response = EntityToBookingResponseMapper.map(savedReservation);

        log.info("Seats confirmed with reservation id {}", response.reservationId());

        MDC.remove("orderId");

        return response;
    }

    private BookingCreatedEvent buildBookingCreateEvents(Booking savedReservation) {
        return new BookingCreatedEvent(savedReservation.getBookingCode(), savedReservation.getUserId(), savedReservation.getShowId(), savedReservation.getSeatIds(), savedReservation.getAmount());
    }

    public void handleBookingOnSeatReservationFailure(String bookingId) {
        log.info("BookingService:: Handling booking failure for bookingId {}", bookingId);
        var bookingDetails=bookingRepository.findByBookingCode(bookingId);
        if(bookingDetails!=null){
            bookingDetails.setStatus("FAILED");
            bookingRepository.save(bookingDetails);
            log.info("BookingService:: Booking marked as FAILED for bookingId {}", bookingId);
        }else{
            log.warn("BookingService:: No booking found with bookingId {}", bookingId);
        }

    }
}
