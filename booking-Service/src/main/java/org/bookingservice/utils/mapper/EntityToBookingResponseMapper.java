package org.bookingservice.utils.mapper;

import org.bookingservice.entity.Booking;
import response.BookingResponse;

public class EntityToBookingResponseMapper {


    public static BookingResponse map(Booking booking) {
        return new BookingResponse(booking.getBookingCode(),
                booking.getStatus());
    }
}
