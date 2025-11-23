package com.carapp.car.repository;

import com.carapp.auth.model.User;
import com.carapp.car.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    boolean existsByFinAndIdNot(String fin, Long id);

    List<Car> findByOwnerId(Long ownerId);
}
