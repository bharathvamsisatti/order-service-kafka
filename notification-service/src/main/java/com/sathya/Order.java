package com.sathya;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Order {
    private Long id;
    private String customerName;
    private String email;
    private double totalCost;
    private String address;
    private boolean shipped;

    // Getters & setters
}