package com.carapp.dto;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import com.carapp.company.model.Company;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDto {
    private Long id;
    private String name;
    private String ownerUsername;
    private List<CarDto> cars;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompanyDto company = (CompanyDto) o;
        return id != null && id.equals(company.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    public static CompanyDto toDto(Company company) {
        return toDto(company, true);
    }

    public static CompanyDto toDto(Company company, boolean includeCars) {
        CompanyDto dto = new CompanyDto();
        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setOwnerUsername(company.getOwner().getUsername());
        if (includeCars && company.getCars() != null) {
            dto.setCars(company.getCars().stream()
                    .map(car -> CarDto.toDto(car, false))
                    .toList());
        } else {
            dto.setCars(new ArrayList<>());
        }
        return dto;
    }

    public static Company fromDto(CompanyDto companyDto, User owner) {
        Company company = new Company();
        company.setId(companyDto.getId());
        company.setName(companyDto.getName());
        company.setOwner(owner);
        return company;
    }
}