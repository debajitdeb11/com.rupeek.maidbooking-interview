package com.rupeek.maidbooking_interview.api;

import com.rupeek.maidbooking_interview.api.mapper.PaymentMapper;
import com.rupeek.maidbooking_interview.application.PaymentService;
import com.rupeek.maidbooking_interview.dto.request.PaymentRequest;
import com.rupeek.maidbooking_interview.dto.response.PaymentResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final PaymentMapper paymentMapper;

    @PostMapping("/bookings/{bookingId}/occurrences/{occId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse pay(@PathVariable String bookingId, @PathVariable String occId,
                               @RequestHeader("Idempotency-Key") String idempotencyKey,
                               @Valid @RequestBody PaymentRequest request) {
        return paymentMapper.toResponse(
                paymentService.pay(bookingId, occId, request.getMethod(), request.getDetails(), idempotencyKey));
    }
}
