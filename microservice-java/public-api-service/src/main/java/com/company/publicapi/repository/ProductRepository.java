package com.company.publicapi.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.company.publicapi.domain.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    List<Product> findAllByActiveTrue();

    Optional<Product> findByIdAndActiveTrue(UUID id);
}