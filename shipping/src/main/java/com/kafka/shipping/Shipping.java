package com.kafka.shipping;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "shipping")
public class Shipping {
    @Id
    private Long id;
    private String customerName;
    private double totalCost;
    private String address;
    private boolean shipped;
    private String email;
    private String status;

}
