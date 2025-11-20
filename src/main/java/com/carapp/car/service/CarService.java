package com.carapp.car.service;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import com.carapp.car.repository.CarRepository;
import com.carapp.dto.CarDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public List<CarDto> getAllCars() {
        return carRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public void saveCar(CarDto carDto, User owner) {
        Car car = fromDto(carDto, owner);
        car.setCreatedAt(LocalDateTime.now());

        carRepository.save(car);
    }

    public void updateCar(CarDto carDto) {
        Car existingCar = carRepository.findById(carDto.getId())
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + carDto.getId()));

        // Update fields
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

    private Car fromDto(CarDto carDto, User owner) {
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
        return car;
    }

    private CarDto toDto(Car car) {
        return new CarDto(
                car.getId(),
                car.getFin(),
                car.getOwner().getUsername(),
                car.getMake(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                car.getPrice(),
                car.getMileage(),
                car.getCreatedAt()
        );
    }
}