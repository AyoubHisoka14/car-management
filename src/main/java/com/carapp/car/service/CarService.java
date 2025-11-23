package com.carapp.car.service;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import com.carapp.company.model.Company;
import com.carapp.car.repository.CarRepository;
import com.carapp.company.repository.CompanyRepository;
import com.carapp.dto.CarDto;
import com.carapp.dto.CompanyDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CarService {

    private final CarRepository carRepository;
    private final CompanyRepository companyRepository;

    public CarService(CarRepository carRepository, CompanyRepository companyRepository) {
        this.carRepository = carRepository;
        this.companyRepository = companyRepository;
    }

    public List<CarDto> getAllCars() {
        return carRepository.findAll().stream()
                .map(CarDto::toDto)
                .collect(Collectors.toList());
    }

    public List<CarDto> getCarsByOwnerId(Long ownerId) {
        return carRepository.findByOwnerId(ownerId).stream()
                .map(CarDto::toDto)
                .collect(Collectors.toList());
    }

    public void saveCar(CarDto carDto, User owner) {
        Car car = CarDto.fromDto(carDto, owner);
        car.setCreatedAt(LocalDateTime.now());

        if (carDto.getCompanies() != null && !carDto.getCompanies().isEmpty()) {
            List<Company> companies = carDto.getCompanies().stream()
                    .map(companyDto -> companyRepository.findById(companyDto.getId())
                            .orElseThrow(() -> new RuntimeException("Company not found with id: " + companyDto.getId())))
                    .collect(Collectors.toList());
            car.setCompanies(companies);
        }

        carRepository.save(car);
    }

    public void updateCar(CarDto carDto) {
        Car existingCar = carRepository.findById(carDto.getId())
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + carDto.getId()));

        if (existingCar.getCompanies() != null) {
            existingCar.getCompanies().clear();
        }

        if (carDto.getCompanies() != null && !carDto.getCompanies().isEmpty()) {
            List<Company> companies = carDto.getCompanies().stream()
                    .map(companyDto -> companyRepository.findById(companyDto.getId())
                            .orElseThrow(() -> new RuntimeException("Company not found with id: " + companyDto.getId())))
                    .collect(Collectors.toList());
            existingCar.setCompanies(companies);
        }

        existingCar.setFin(carDto.getFin());
        existingCar.setMake(carDto.getMake());
        existingCar.setModel(carDto.getModel());
        existingCar.setYear(carDto.getYear());
        existingCar.setColor(carDto.getColor());
        existingCar.setPrice(carDto.getPrice());
        existingCar.setMileage(carDto.getMileage());

        carRepository.save(existingCar);
    }

    public void deleteCarById(long carId) {
        carRepository.deleteById(carId);
    }

    public boolean isOwner(CarDto carDto, User user) {
        return user != null && carDto.getOwnerUsername().equals(user.getUsername());
    }

    public String getValidationError(CarDto carDto) {

        if (carDto.getFin() == null || carDto.getFin().isBlank()) {
            return "FIN is required";
        }
        if (carRepository.existsByFinAndIdNot(carDto.getFin(), carDto.getId())) {
            return "A car with this FIN already exists";
        }
        if (carDto.getMake() == null || carDto.getMake().isBlank()) {
            return "Make is required";
        }
        if (carDto.getModel() == null || carDto.getModel().isBlank()) {
            return "Model is required";
        }
        if (carDto.getColor() == null || carDto.getColor().isBlank()) {
            return "Color is required";
        }
        return null;
    }
}