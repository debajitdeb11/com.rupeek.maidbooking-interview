package com.rupeek.maidbooking_interview.api.mapper;

import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.OccurrenceStatus;
import com.rupeek.maidbooking_interview.domain.cancellation.CancellationResult;
import com.rupeek.maidbooking_interview.dto.response.BookingResponse;
import com.rupeek.maidbooking_interview.dto.response.CancellationResponse;
import com.rupeek.maidbooking_interview.dto.response.CancelledOccurrenceDto;
import com.rupeek.maidbooking_interview.dto.response.OccurrenceResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.type(),
                booking.getStatus(),
                booking.getMaidId(),
                booking.getCustomerId(),
                booking.getServiceType(),
                booking.getOccurrences().stream().map(this::toOccurrenceResponse).toList(),
                totalPrice(booking));
    }

    public OccurrenceResponse toOccurrenceResponse(BookingOccurrence occurrence) {
        return new OccurrenceResponse(
                occurrence.getId(),
                occurrence.getSlot().getStartTime(),
                occurrence.getSlot().getEndTime(),
                occurrence.getStatus(),
                occurrence.getPrice().getAmount(),
                occurrence.getPaymentId());
    }

    public CancellationResponse toCancellationResponse(List<CancellationResult> results) {
        List<CancelledOccurrenceDto> cancelled = results.stream().map(this::toCancelledOccurrenceDto).toList();
        BigDecimal totalRefund = cancelled.stream()
                .map(CancelledOccurrenceDto::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CancellationResponse(cancelled, totalRefund);
    }

    public CancelledOccurrenceDto toCancelledOccurrenceDto(CancellationResult result) {
        return new CancelledOccurrenceDto(result.getOccurrenceId(), result.getRefundAmount().getAmount());
    }

    private BigDecimal totalPrice(Booking booking) {
        return booking.getOccurrences().stream()
                .filter(occurrence -> occurrence.getStatus() != OccurrenceStatus.CANCELLED)
                .map(occurrence -> occurrence.getPrice().getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
