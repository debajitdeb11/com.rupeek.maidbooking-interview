package com.rupeek.maidbooking_interview.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
public class CancelRequest {
    @Getter
    @Setter
    private String reason;
}
