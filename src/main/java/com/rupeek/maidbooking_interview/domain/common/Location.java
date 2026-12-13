package com.rupeek.maidbooking_interview.domain.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
public class Location {
    @Getter
    @Setter
    private String city;
    @Getter
    @Setter
    private String locality;
    @Getter
    @Setter
    private String pincode;
}
