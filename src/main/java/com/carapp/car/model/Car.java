package com.carapp.car.model;

import com.carapp.auth.model.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.checkerframework.common.aliasing.qual.Unique;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank
    @Column(unique = true)
    private String fin;

    @NotNull
    @ManyToOne
    private User owner;

    @NotBlank
    private String make;

    @NotBlank
    private String model;

    private int year;

    @NotBlank
    private String color;

    private double price;

    private int mileage;

    private LocalDateTime createdAt;
}
