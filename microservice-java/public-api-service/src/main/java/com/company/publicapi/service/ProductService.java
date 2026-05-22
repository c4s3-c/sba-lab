package com.company.publicapi.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.publicapi.dto.response.ProductResponse;
import com.company.publicapi.exception.EntityNotFoundException;
import com.company.publicapi.mapper.ProductMapper;
import com.company.publicapi.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAllByActiveTrue()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(productMapper::toResponse)
                // OWASP: producto inactivo retorna 404 — no revelar que existe
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with id: " + id));
    }
}