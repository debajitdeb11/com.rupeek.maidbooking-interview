package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
public class ServiceOfferingDto {
    @NotNull
    @Getter
    @Setter
    private ServiceType type;
    @NotNull
    @Positive
    @Getter
    @Setter
    private BigDecimal hourlyRate;
}
