package com.carapp.company.model;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    @ManyToMany(mappedBy = "companies")
    private List<Car> cars;

}
