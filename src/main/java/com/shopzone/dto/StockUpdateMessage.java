package com.shopzone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockUpdateMessage {
    private Long productId;
    private Integer stock;
    private String productName;
}
