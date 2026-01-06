package org.bookingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.bookingservice.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import request.BookingRequest;
import response.BookingResponse;

@RestController
@RequestMapping("/booking-service")
public class BookingController {

    private final BookingService bookingService;




    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Endpoint to handle seat booking requests
    @PostMapping("/bookSeat")
    public ResponseEntity<?> bookSeat(@RequestBody BookingRequest request) {
        BookingResponse response = bookingService.bookSeats(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get a greeting message", description = "Returns a simple 'Hello World'")
    @GetMapping("/hello")
    public ResponseEntity<String> helloWorld() {
        return ResponseEntity.ok("Hello Springboot");
    }
}
