package com.shopzone.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AssignDeliveryRequest {
    @NotBlank
    private String agentName;
    @NotBlank
    private String agentPhone;
    private LocalDate estimatedDeliveryDate;
}
