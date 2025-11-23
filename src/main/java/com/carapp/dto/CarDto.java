package com.carapp.dto;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import com.carapp.company.model.Company;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarDto {
    private Long id;
    private String fin;
    private String ownerUsername;
    private List<CompanyDto> companies;
    private String make;
    private String model;
    private int year;
    private String color;
    private double price;
    private int mileage;
    private LocalDateTime createdAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarDto car = (CarDto) o;
        return id != null && id.equals(car.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    public static CarDto toDto(Car car) {
        return toDto(car, true);
    }

    public static CarDto toDto(Car car, boolean includeCompanies) {
        CarDto dto = new CarDto();
        dto.setId(car.getId());
        dto.setFin(car.getFin());
        dto.setOwnerUsername(car.getOwner().getUsername());
        dto.setMake(car.getMake());
        dto.setModel(car.getModel());
        dto.setYear(car.getYear());
        dto.setColor(car.getColor());
        dto.setPrice(car.getPrice());
        dto.setMileage(car.getMileage());
        dto.setCreatedAt(car.getCreatedAt());
        if (includeCompanies && car.getCompanies() != null) {
            dto.setCompanies(car.getCompanies().stream()
                    .map(company -> CompanyDto.toDto(company, false))
                    .toList());
        } else {
            dto.setCompanies(new ArrayList<>());
        }
        return dto;
    }

    public static Car fromDto(CarDto carDto, User owner) {
        Car car = new Car();
        car.setId(carDto.getId());
        car.setFin(carDto.getFin());
        car.setOwner(owner);
        car.setMake(carDto.getMake());
        car.setModel(carDto.getModel());
        car.setYear(carDto.getYear());
        car.setColor(carDto.getColor());
        car.setPrice(carDto.getPrice());
        car.setMileage(carDto.getMileage());
        car.setCompanies(new ArrayList<>());
        return car;
    }
}
