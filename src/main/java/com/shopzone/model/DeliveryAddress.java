package com.shopzone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAddress {

    @Column(name = "delivery_full_name")
    private String fullName;

    @Column(name = "delivery_phone")
    private String phone;

    @Column(name = "delivery_line1")
    private String line1;

    @Column(name = "delivery_city")
    private String city;

    @Column(name = "delivery_state")
    private String state;

    @Column(name = "delivery_pincode")
    private String pincode;
}
