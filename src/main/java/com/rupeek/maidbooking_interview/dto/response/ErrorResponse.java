package com.rupeek.maidbooking_interview.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@AllArgsConstructor
public class ErrorResponse {
    @Getter
    @Setter
    private int status;
    @Getter
    @Setter
    private String error;
    @Getter
    @Setter
    private String message;
    @Getter
    @Setter
    private Instant timestamp;
    @Getter
    @Setter
    private List<String> details;
}
