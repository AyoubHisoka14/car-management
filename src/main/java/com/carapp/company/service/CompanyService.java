package com.carapp.company.service;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import com.carapp.car.repository.CarRepository;
import com.carapp.car.service.CarService;
import com.carapp.company.model.Company;
import com.carapp.company.repository.CompanyRepository;
import com.carapp.dto.CarDto;
import com.carapp.dto.CompanyDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CarRepository carRepository;

    public CompanyService(CompanyRepository companyRepository, CarRepository carRepository) {
        this.companyRepository = companyRepository;
        this.carRepository = carRepository;
    }

    public List<CompanyDto> getAllCompanies() {
        List<Company> companies = companyRepository.findAll();
        if (companies.isEmpty()) {
            return new ArrayList<>();
        }
        return companies.stream()
                .map(CompanyDto::toDto)
                .collect(Collectors.toList());
    }

    public List<CompanyDto> getCompaniesByOwner(User owner) {
        return companyRepository.findAll().stream()
                .filter(company -> company.getOwner().getId().equals(owner.getId()))
                .map(CompanyDto::toDto)
                .collect(Collectors.toList());
    }

    public void saveCompany(CompanyDto companyDto, User owner) {
        Company company = CompanyDto.fromDto(companyDto, owner);

        if (companyDto.getCars() != null && !companyDto.getCars().isEmpty()) {
            List<Long> carIds = companyDto.getCars().stream()
                    .map(CarDto::getId)
                    .collect(Collectors.toList());
            List<Car> cars = carRepository.findAllById(carIds);
            company.setCars(cars);

            cars.forEach(car -> {
                if (!car.getCompanies().contains(company)) {
                    car.getCompanies().add(company);
                }
            });
        }

        companyRepository.save(company);
    }

    public void updateCompany(CompanyDto companyDto) {
        Company company = companyRepository.findById(companyDto.getId())
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + companyDto.getId()));

        company.setName(companyDto.getName());

        if (company.getCars() != null) {
            company.getCars().forEach(car -> car.getCompanies().remove(company));
            company.getCars().clear();
        }

        if (companyDto.getCars() != null && !companyDto.getCars().isEmpty()) {
            List<Long> carIds = companyDto.getCars().stream()
                    .map(CarDto::getId)
                    .collect(Collectors.toList());
            List<Car> newCars = carRepository.findAllById(carIds);
            company.setCars(newCars);

            newCars.forEach(car -> {
                if (car.getCompanies() == null) {
                    car.setCompanies(new ArrayList<>());
                }
                if (!car.getCompanies().contains(company)) {
                    car.getCompanies().add(company);
                }
            });
        }

        companyRepository.save(company);
    }

    public void deleteCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (company.getCars() != null) {
            company.getCars().forEach(car -> car.getCompanies().remove(company));
        }

        companyRepository.deleteById(id);
    }

    public void removeCarFromCompany(Long companyId, Long carId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new RuntimeException("Car not found"));

        company.getCars().remove(car);
        car.getCompanies().remove(company);

        companyRepository.save(company);
    }

    public String getValidationError(CompanyDto companyDto) {
        if (companyDto.getName() == null || companyDto.getName().isBlank()) {
            return "Company name is required";
        }
        if (companyRepository.existsByNameAndIdNot(companyDto.getName(), companyDto.getId())) {
            return "A company with this name already exists";
        }
        return null;
    }
}