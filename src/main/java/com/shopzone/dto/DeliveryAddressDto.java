package com.shopzone.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeliveryAddressDto {
    @NotBlank
    private String fullName;
    @NotBlank
    private String phone;
    @NotBlank
    private String line1;
    @NotBlank
    private String city;
    @NotBlank
    private String state;
    @NotBlank
    private String pincode;
}
