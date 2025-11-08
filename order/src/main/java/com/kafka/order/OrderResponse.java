package com.kafka.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private String message;
    private Long id;
    private String customerName;
    private double totalCost;
    private String address;
    private boolean shipped;
    private String status;
    
    

}