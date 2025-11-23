package com.carapp.car.model;

import com.carapp.auth.model.User;
import com.carapp.company.model.Company;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String fin;

    @NotNull
    @ManyToOne
    private User owner;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "company_cars",
            joinColumns = @JoinColumn(name = "car_id"),
            inverseJoinColumns = @JoinColumn(name = "company_id")
    )
    private List<Company> companies;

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
