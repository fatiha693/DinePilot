package com.dinepilot.customerservice.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

    private String label;

    @NotBlank
    private String street;

    @NotBlank
    private String city;

    @NotBlank
    private String zip;
}
