package com.rupeek.maidbooking_interview.api;

import com.rupeek.maidbooking_interview.api.mapper.BookingMapper;
import com.rupeek.maidbooking_interview.application.BookingService;
import com.rupeek.maidbooking_interview.application.CancellationService;
import com.rupeek.maidbooking_interview.dto.request.CancelRequest;
import com.rupeek.maidbooking_interview.dto.request.CreateBookingRequest;
import com.rupeek.maidbooking_interview.dto.response.BookingResponse;
import com.rupeek.maidbooking_interview.dto.response.CancellationResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@AllArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    private final CancellationService cancellationService;
    private final BookingMapper bookingMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) {
        return bookingMapper.toResponse(bookingService.create(request.toCommand()));
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable String id) {
        return bookingMapper.toResponse(bookingService.get(id));
    }

    @PostMapping("/{id}/cancel")
    public CancellationResponse cancel(@PathVariable String id, @RequestBody(required = false) CancelRequest request) {
        return bookingMapper.toCancellationResponse(cancellationService.cancelBooking(id));
    }

    @PostMapping("/{id}/occurrences/{occId}/cancel")
    public CancellationResponse cancelOccurrence(@PathVariable String id, @PathVariable String occId,
                                                 @RequestBody(required = false) CancelRequest request) {
        return bookingMapper.toCancellationResponse(List.of(cancellationService.cancelOccurrence(id, occId)));
    }
}
