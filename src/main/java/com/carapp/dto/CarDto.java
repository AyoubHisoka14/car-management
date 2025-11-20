package com.carapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarDto {
    private long id;
    private String fin;
    private String ownerUsername;
    private String make;
    private String model;
    private int year;
    private String color;
    private double price;
    private int mileage;
    private LocalDateTime createdAt;
}
